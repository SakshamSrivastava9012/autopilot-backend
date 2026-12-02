package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.List;
import java.util.Map;

public final class RuntimeInspection {
    private final String imageName;
    private final List<String> entrypoint;
    private final List<String> cmd;
    private final String workingDir;
    private final Map<String, String> exposedPorts;
    private final List<String> env;

    public RuntimeInspection(ContainerInspectionResult result) {
        if (result != null) {
            this.imageName = result.getImageName();
            this.entrypoint = result.getEntrypoint();
            this.cmd = result.getCmd();
            this.workingDir = result.getWorkingDir();
            this.exposedPorts = result.getExposedPorts();
            this.env = result.getEnv();
        } else {
            this.imageName = "";
            this.entrypoint = List.of();
            this.cmd = List.of();
            this.workingDir = "/";
            this.exposedPorts = Map.of();
            this.env = List.of();
        }
    }

    public String getImageName() { return imageName; }
    public List<String> getEntrypoint() { return entrypoint; }
    public List<String> getCmd() { return cmd; }
    public String getWorkingDir() { return workingDir; }
    public Map<String, String> getExposedPorts() { return exposedPorts; }
    public List<String> getEnv() { return env; }

    @Override
    public String toString() {
        return "RuntimeInspection{" +
                "imageName='" + imageName + '\'' +
                ", entrypoint=" + entrypoint +
                ", cmd=" + cmd +
                ", workingDir='" + workingDir + '\'' +
                ", exposedPorts=" + exposedPorts +
                '}';
    }
}
