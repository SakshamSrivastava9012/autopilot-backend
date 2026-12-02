package com.autopilot.service.deployment.diagnostics;

import java.util.List;
import java.util.Map;

public class DeploymentDiagnostics {
    private String containerName;
    private String inspectOutput;
    private String lastLogs;
    private List<String> validationErrors;
    private Map<String, Object> environmentVars;
    private String cpuMemoryStats;

    public DeploymentDiagnostics() {}

    public DeploymentDiagnostics(String containerName, String inspectOutput, String lastLogs,
                                 List<String> validationErrors, Map<String, Object> environmentVars,
                                 String cpuMemoryStats) {
        this.containerName = containerName;
        this.inspectOutput = inspectOutput;
        this.lastLogs = lastLogs;
        this.validationErrors = validationErrors;
        this.environmentVars = environmentVars;
        this.cpuMemoryStats = cpuMemoryStats;
    }

    public String getContainerName() { return containerName; }
    public void setContainerName(String containerName) { this.containerName = containerName; }

    public String getInspectOutput() { return inspectOutput; }
    public void setInspectOutput(String inspectOutput) { this.inspectOutput = inspectOutput; }

    public String getLastLogs() { return lastLogs; }
    public void setLastLogs(String lastLogs) { this.lastLogs = lastLogs; }

    public List<String> getValidationErrors() { return validationErrors; }
    public void setValidationErrors(List<String> validationErrors) { this.validationErrors = validationErrors; }

    public Map<String, Object> getEnvironmentVars() { return environmentVars; }
    public void setEnvironmentVars(Map<String, Object> environmentVars) { this.environmentVars = environmentVars; }

    public String getCpuMemoryStats() { return cpuMemoryStats; }
    public void setCpuMemoryStats(String cpuMemoryStats) { this.cpuMemoryStats = cpuMemoryStats; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String containerName;
        private String inspectOutput;
        private String lastLogs;
        private List<String> validationErrors;
        private Map<String, Object> environmentVars;
        private String cpuMemoryStats;

        public Builder containerName(String containerName) { this.containerName = containerName; return this; }
        public Builder inspectOutput(String inspectOutput) { this.inspectOutput = inspectOutput; return this; }
        public Builder lastLogs(String lastLogs) { this.lastLogs = lastLogs; return this; }
        public Builder validationErrors(List<String> validationErrors) { this.validationErrors = validationErrors; return this; }
        public Builder environmentVars(Map<String, Object> environmentVars) { this.environmentVars = environmentVars; return this; }
        public Builder cpuMemoryStats(String cpuMemoryStats) { this.cpuMemoryStats = cpuMemoryStats; return this; }

        public DeploymentDiagnostics build() {
            return new DeploymentDiagnostics(containerName, inspectOutput, lastLogs, validationErrors, environmentVars, cpuMemoryStats);
        }
    }
}
