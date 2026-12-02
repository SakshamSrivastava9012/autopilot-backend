package com.autopilot.analyzer.model;

import java.util.Map;

public class DeploymentManifest {
    private String framework;
    private String runtime;
    private String packageManager;
    private String installCommand;
    private String buildCommand;
    private String startCommand;
    private String outputDirectory;
    private String healthCheckPath;
    private int port;
    private Map<String, String> environmentVariables;

    public DeploymentManifest() {}

    public DeploymentManifest(String framework, String runtime, String packageManager, String installCommand,
                              String buildCommand, String startCommand, String outputDirectory,
                              String healthCheckPath, int port, Map<String, String> environmentVariables) {
        this.framework = framework;
        this.runtime = runtime;
        this.packageManager = packageManager;
        this.installCommand = installCommand;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.outputDirectory = outputDirectory;
        this.healthCheckPath = healthCheckPath;
        this.port = port;
        this.environmentVariables = environmentVariables;
    }

    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
    public String getRuntime() { return runtime; }
    public void setRuntime(String runtime) { this.runtime = runtime; }
    public String getPackageManager() { return packageManager; }
    public void setPackageManager(String packageManager) { this.packageManager = packageManager; }
    public String getInstallCommand() { return installCommand; }
    public void setInstallCommand(String installCommand) { this.installCommand = installCommand; }
    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }
    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }
    public String getOutputDirectory() { return outputDirectory; }
    public void setOutputDirectory(String outputDirectory) { this.outputDirectory = outputDirectory; }
    public String getHealthCheckPath() { return healthCheckPath; }
    public void setHealthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public Map<String, String> getEnvironmentVariables() { return environmentVariables; }
    public void setEnvironmentVariables(Map<String, String> environmentVariables) { this.environmentVariables = environmentVariables; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String framework;
        private String runtime;
        private String packageManager;
        private String installCommand;
        private String buildCommand;
        private String startCommand;
        private String outputDirectory;
        private String healthCheckPath;
        private int port;
        private Map<String, String> environmentVariables;

        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder runtime(String runtime) { this.runtime = runtime; return this; }
        public Builder packageManager(String packageManager) { this.packageManager = packageManager; return this; }
        public Builder installCommand(String installCommand) { this.installCommand = installCommand; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder startCommand(String startCommand) { this.startCommand = startCommand; return this; }
        public Builder outputDirectory(String outputDirectory) { this.outputDirectory = outputDirectory; return this; }
        public Builder healthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder environmentVariables(Map<String, String> environmentVariables) { this.environmentVariables = environmentVariables; return this; }

        public DeploymentManifest build() {
            return new DeploymentManifest(framework, runtime, packageManager, installCommand,
                    buildCommand, startCommand, outputDirectory, healthCheckPath, port, environmentVariables);
        }
    }
}
