package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable snapshot of a Docker container's OCI inspection results.
 * Produced by ContainerSelfVerificationEngine from `docker inspect` output.
 *
 * @since V5.10 — Universal Runtime Contract Verification
 */
public class ContainerInspectionResult {

    private final String imageName;
    private final List<String> entrypoint;
    private final List<String> cmd;
    private final String workingDir;
    private final Map<String, String> exposedPorts;
    private final List<String> env;
    private final long imageSize;
    private final String architecture;
    private final String os;

    public ContainerInspectionResult(String imageName, List<String> entrypoint, List<String> cmd,
                                      String workingDir, Map<String, String> exposedPorts,
                                      List<String> env, long imageSize,
                                      String architecture, String os) {
        this.imageName = imageName;
        this.entrypoint = entrypoint != null ? List.copyOf(entrypoint) : List.of();
        this.cmd = cmd != null ? List.copyOf(cmd) : List.of();
        this.workingDir = workingDir != null ? workingDir : "/";
        this.exposedPorts = exposedPorts != null ? Map.copyOf(exposedPorts) : Map.of();
        this.env = env != null ? List.copyOf(env) : List.of();
        this.imageSize = imageSize;
        this.architecture = architecture != null ? architecture : "unknown";
        this.os = os != null ? os : "linux";
    }

    public String getImageName() { return imageName; }
    public List<String> getEntrypoint() { return entrypoint; }
    public List<String> getCmd() { return cmd; }
    public String getWorkingDir() { return workingDir; }
    public Map<String, String> getExposedPorts() { return exposedPorts; }
    public List<String> getEnv() { return env; }
    public long getImageSize() { return imageSize; }
    public String getArchitecture() { return architecture; }
    public String getOs() { return os; }

    /**
     * Returns true if the image has a non-empty Entrypoint or Cmd.
     */
    public boolean hasStartupCommand() {
        return !entrypoint.isEmpty() || !cmd.isEmpty();
    }

    /**
     * Returns the effective executable — first element of Entrypoint, or first element of Cmd.
     */
    public String effectiveExecutable() {
        if (!entrypoint.isEmpty()) return entrypoint.get(0);
        if (!cmd.isEmpty()) return cmd.get(0);
        return null;
    }

    @Override
    public String toString() {
        return "ContainerInspectionResult{" +
                "image='" + imageName + '\'' +
                ", entrypoint=" + entrypoint +
                ", cmd=" + cmd +
                ", workingDir='" + workingDir + '\'' +
                ", exposedPorts=" + exposedPorts +
                ", imageSize=" + imageSize +
                ", arch='" + architecture + '\'' +
                '}';
    }
}
