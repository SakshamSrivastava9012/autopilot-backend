package com.autopilot.service.infrastructure.ec2.wait;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Immutable snapshot of a Docker container's state, sourced exclusively from
 * {@code docker inspect} JSON output. No grep, no awk, no regex parsing.
 *
 * @since V5.1 — Universal Runtime Wait Engine
 */
public record ContainerStateSnapshot(
        String containerId,
        boolean running,
        boolean restarting,
        boolean dead,
        int exitCode,
        boolean oomKilled,
        String startedAt,
        String finishedAt,
        int pid,
        int restartCount,
        String healthStatus,
        String workingDir,
        List<String> entrypoint,
        List<String> cmd,
        String imageId,
        String networkMode,
        Map<String, String> ports,
        List<String> env
) {
    public ContainerStateSnapshot {
        entrypoint = entrypoint != null ? List.copyOf(entrypoint) : List.of();
        cmd = cmd != null ? List.copyOf(cmd) : List.of();
        ports = ports != null ? Map.copyOf(ports) : Map.of();
        env = env != null ? List.copyOf(env) : List.of();
    }

    /** True if the container has a Docker HEALTHCHECK configured. */
    public boolean hasHealthCheck() {
        return healthStatus != null && !"none".equalsIgnoreCase(healthStatus);
    }

    /** True if Docker HEALTHCHECK reports healthy. */
    public boolean isHealthy() {
        return "healthy".equalsIgnoreCase(healthStatus);
    }

    /** True if the container exited with a non-zero code and is not running. */
    public boolean hasCrashed() {
        return !running && !restarting && exitCode != 0 && pid == 0;
    }

    /** True if the container is in a crash loop (3+ restarts). */
    public boolean isCrashLooping() {
        return restartCount >= 3 && !running;
    }

    /**
     * Parse a structured output line from the EC2 wait script.
     * Format: running;restarting;dead;exitCode;startedAt;finishedAt;oomKilled;healthStatus;pid;restartCount
     */
    public static ContainerStateSnapshot fromDelimitedLine(String line) {
        if (line == null || line.isBlank()) return null;
        String[] p = line.split(";", -1);
        if (p.length < 10) return null;
        try {
            return new ContainerStateSnapshot(
                    "",
                    "true".equalsIgnoreCase(p[0].trim()),
                    "true".equalsIgnoreCase(p[1].trim()),
                    "true".equalsIgnoreCase(p[2].trim()),
                    safeInt(p[3]),
                    "true".equalsIgnoreCase(p[6].trim()),
                    p[4].trim(),
                    p[5].trim(),
                    safeInt(p[8]),
                    safeInt(p[9]),
                    p[7].trim(),
                    "", List.of(), List.of(), "", "",
                    Map.of(), List.of()
            );
        } catch (Exception e) {
            return null;
        }
    }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
