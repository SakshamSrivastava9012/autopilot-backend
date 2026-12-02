package com.autopilot.service.deployment.runtime.dependency;

import java.util.List;
import java.util.Map;

public class RuntimeDependencyContract {
    // Tracks state: PROVISIONED, HEALTHY, READY, WAITING, RETRYING, FAILED, DEGRADED
    private String dependencyState;
    private List<DependencyDescriptor> dependencies;
    private long startupTimeoutMs;

    // V4.4 Additions
    private Map<String, String> negotiatedEnvVars;
    private List<String> preDeployCommands;
    private DependencyReports.CredentialValidationReport validationReport;

    public RuntimeDependencyContract() {}

    public RuntimeDependencyContract(String dependencyState, List<DependencyDescriptor> dependencies,
                                      long startupTimeoutMs, Map<String, String> negotiatedEnvVars,
                                      List<String> preDeployCommands,
                                      DependencyReports.CredentialValidationReport validationReport) {
        this.dependencyState = dependencyState;
        this.dependencies = dependencies;
        this.startupTimeoutMs = startupTimeoutMs;
        this.negotiatedEnvVars = negotiatedEnvVars;
        this.preDeployCommands = preDeployCommands;
        this.validationReport = validationReport;
    }

    public String getDependencyState() { return dependencyState; }
    public void setDependencyState(String dependencyState) { this.dependencyState = dependencyState; }

    public List<DependencyDescriptor> getDependencies() { return dependencies; }
    public void setDependencies(List<DependencyDescriptor> dependencies) { this.dependencies = dependencies; }

    public long getStartupTimeoutMs() { return startupTimeoutMs; }
    public void setStartupTimeoutMs(long startupTimeoutMs) { this.startupTimeoutMs = startupTimeoutMs; }

    public Map<String, String> getNegotiatedEnvVars() { return negotiatedEnvVars; }
    public void setNegotiatedEnvVars(Map<String, String> negotiatedEnvVars) { this.negotiatedEnvVars = negotiatedEnvVars; }

    public List<String> getPreDeployCommands() { return preDeployCommands; }
    public void setPreDeployCommands(List<String> preDeployCommands) { this.preDeployCommands = preDeployCommands; }

    public DependencyReports.CredentialValidationReport getValidationReport() { return validationReport; }
    public void setValidationReport(DependencyReports.CredentialValidationReport validationReport) { this.validationReport = validationReport; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String dependencyState;
        private List<DependencyDescriptor> dependencies;
        private long startupTimeoutMs;
        private Map<String, String> negotiatedEnvVars;
        private List<String> preDeployCommands;
        private DependencyReports.CredentialValidationReport validationReport;

        public Builder dependencyState(String dependencyState) { this.dependencyState = dependencyState; return this; }
        public Builder dependencies(List<DependencyDescriptor> dependencies) { this.dependencies = dependencies; return this; }
        public Builder startupTimeoutMs(long startupTimeoutMs) { this.startupTimeoutMs = startupTimeoutMs; return this; }
        public Builder negotiatedEnvVars(Map<String, String> negotiatedEnvVars) { this.negotiatedEnvVars = negotiatedEnvVars; return this; }
        public Builder preDeployCommands(List<String> preDeployCommands) { this.preDeployCommands = preDeployCommands; return this; }
        public Builder validationReport(DependencyReports.CredentialValidationReport validationReport) { this.validationReport = validationReport; return this; }

        public RuntimeDependencyContract build() {
            return new RuntimeDependencyContract(dependencyState, dependencies, startupTimeoutMs, negotiatedEnvVars, preDeployCommands, validationReport);
        }
    }
}
