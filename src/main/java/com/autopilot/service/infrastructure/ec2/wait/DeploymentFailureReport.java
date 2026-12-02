package com.autopilot.service.infrastructure.ec2.wait;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Structured deployment failure report.
 * Automatically collects docker logs, inspect, ps, events, port, and image data.
 * No additional SSH required — all data is collected in the wait script.
 *
 * @since V5.1
 */
public class DeploymentFailureReport {

    private final String containerName;
    private final ContainerFailureClassification classification;
    private final ContainerStateSnapshot lastSnapshot;
    private final List<String> dockerLogs;
    private final String dockerInspect;
    private final String dockerPs;
    private final String dockerEvents;
    private final String dockerPort;
    private final String dockerImageInspect;
    private final long elapsedSeconds;

    public DeploymentFailureReport(String containerName,
                                    ContainerFailureClassification classification,
                                    ContainerStateSnapshot lastSnapshot,
                                    List<String> dockerLogs,
                                    String dockerInspect,
                                    String dockerPs,
                                    String dockerEvents,
                                    String dockerPort,
                                    String dockerImageInspect,
                                    long elapsedSeconds) {
        this.containerName = containerName;
        this.classification = classification;
        this.lastSnapshot = lastSnapshot;
        this.dockerLogs = dockerLogs != null ? Collections.unmodifiableList(new ArrayList<>(dockerLogs)) : List.of();
        this.dockerInspect = dockerInspect;
        this.dockerPs = dockerPs;
        this.dockerEvents = dockerEvents;
        this.dockerPort = dockerPort;
        this.dockerImageInspect = dockerImageInspect;
        this.elapsedSeconds = elapsedSeconds;
    }

    public String getContainerName() { return containerName; }
    public ContainerFailureClassification getClassification() { return classification; }
    public ContainerStateSnapshot getLastSnapshot() { return lastSnapshot; }
    public List<String> getDockerLogs() { return dockerLogs; }
    public String getDockerInspect() { return dockerInspect; }
    public String getDockerPs() { return dockerPs; }
    public String getDockerEvents() { return dockerEvents; }
    public String getDockerPort() { return dockerPort; }
    public String getDockerImageInspect() { return dockerImageInspect; }
    public long getElapsedSeconds() { return elapsedSeconds; }

    public String toSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("📋 Deployment Failure Report\n");
        sb.append("   Container: ").append(containerName).append("\n");
        sb.append("   Classification: ").append(classification.name()).append(" — ").append(classification.description()).append("\n");
        sb.append("   Elapsed: ").append(elapsedSeconds).append("s\n");
        if (lastSnapshot != null) {
            sb.append("   Exit Code: ").append(lastSnapshot.exitCode()).append("\n");
            sb.append("   OOM Killed: ").append(lastSnapshot.oomKilled()).append("\n");
            sb.append("   Restart Count: ").append(lastSnapshot.restartCount()).append("\n");
            sb.append("   PID: ").append(lastSnapshot.pid()).append("\n");
        }
        if (!dockerLogs.isEmpty()) {
            sb.append("   Last ").append(Math.min(5, dockerLogs.size())).append(" log lines:\n");
            int start = Math.max(0, dockerLogs.size() - 5);
            for (int i = start; i < dockerLogs.size(); i++) {
                sb.append("     ").append(dockerLogs.get(i)).append("\n");
            }
        }
        return sb.toString();
    }
}
