package com.autopilot.analyzer.model;

import java.util.Map;

public class FrameworkMetadata {
    private String name;
    private FrameworkType frameworkType;
    private RuntimeType runtimeType;
    private PackageManager packageManager;
    private String buildCommand;
    private String startCommand;
    private String outputDirectory;
    private int port;
    private String healthCheckPath;
    private String language;
    private String defaultRuntimeVersion;
    private boolean dockerfileExists;
    private Map<String, String> environmentVariables;
    private String basePath;

    public FrameworkMetadata() {}

    public FrameworkMetadata(String name, FrameworkType frameworkType, RuntimeType runtimeType,
                             PackageManager packageManager, String buildCommand, String startCommand,
                             String outputDirectory, int port, String healthCheckPath, String language,
                             String defaultRuntimeVersion, boolean dockerfileExists,
                             Map<String, String> environmentVariables, String basePath) {
        this.name = name;
        this.frameworkType = frameworkType;
        this.runtimeType = runtimeType;
        this.packageManager = packageManager;
        this.buildCommand = buildCommand;

        // Clean startCommand and extract env vars
        java.util.Map<String, String> mutableEnv = new java.util.HashMap<>();
        if (environmentVariables != null) {
            mutableEnv.putAll(environmentVariables);
        }

        String cleanedStartCmd = startCommand;
        if (startCommand != null && !startCommand.trim().isEmpty()) {
            String[] parts = startCommand.trim().split("\\s+");
            int idx = 0;
            while (idx < parts.length && parts[idx].contains("=")) {
                String[] envPart = parts[idx].split("=", 2);
                if (envPart.length == 2) {
                    mutableEnv.put(envPart[0], envPart[1]);
                }
                idx++;
            }
            if (idx < parts.length) {
                StringBuilder sb = new StringBuilder();
                for (int i = idx; i < parts.length; i++) {
                    sb.append(parts[i]);
                    if (i < parts.length - 1) {
                        sb.append(" ");
                    }
                }
                cleanedStartCmd = sb.toString();
            } else {
                cleanedStartCmd = "";
            }
        }

        this.startCommand = cleanedStartCmd;
        this.outputDirectory = outputDirectory;
        this.port = port;
        this.healthCheckPath = healthCheckPath;
        this.language = language;
        this.defaultRuntimeVersion = defaultRuntimeVersion;
        this.dockerfileExists = dockerfileExists;
        this.environmentVariables = mutableEnv;
        this.basePath = basePath;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public FrameworkType getFrameworkType() { return frameworkType; }
    public void setFrameworkType(FrameworkType frameworkType) { this.frameworkType = frameworkType; }
    public RuntimeType getRuntimeType() { return runtimeType; }
    public void setRuntimeType(RuntimeType runtimeType) { this.runtimeType = runtimeType; }
    public PackageManager getPackageManager() { return packageManager; }
    public void setPackageManager(PackageManager packageManager) { this.packageManager = packageManager; }
    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }
    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }
    public String getOutputDirectory() { return outputDirectory; }
    public void setOutputDirectory(String outputDirectory) { this.outputDirectory = outputDirectory; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public String getHealthCheckPath() { return healthCheckPath; }
    public void setHealthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getDefaultRuntimeVersion() { return defaultRuntimeVersion; }
    public void setDefaultRuntimeVersion(String defaultRuntimeVersion) { this.defaultRuntimeVersion = defaultRuntimeVersion; }
    public boolean isDockerfileExists() { return dockerfileExists; }
    public void setDockerfileExists(boolean dockerfileExists) { this.dockerfileExists = dockerfileExists; }
    public Map<String, String> getEnvironmentVariables() { return environmentVariables; }
    public void setEnvironmentVariables(Map<String, String> environmentVariables) { this.environmentVariables = environmentVariables; }
    public String getBasePath() { return basePath; }
    public void setBasePath(String basePath) { this.basePath = basePath; }

    public void validate() {
        java.util.Objects.requireNonNull(name, "FrameworkMetadata name cannot be null");
        java.util.Objects.requireNonNull(frameworkType, "FrameworkMetadata frameworkType cannot be null");
        java.util.Objects.requireNonNull(runtimeType, "FrameworkMetadata runtimeType cannot be null");
        java.util.Objects.requireNonNull(packageManager, "FrameworkMetadata packageManager cannot be null");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private FrameworkType frameworkType;
        private RuntimeType runtimeType;
        private PackageManager packageManager;
        private String buildCommand;
        private String startCommand;
        private String outputDirectory;
        private int port;
        private String healthCheckPath;
        private String language;
        private String defaultRuntimeVersion;
        private boolean dockerfileExists;
        private Map<String, String> environmentVariables;
        private String basePath;

        public Builder name(String name) { this.name = name; return this; }
        public Builder frameworkType(FrameworkType frameworkType) { this.frameworkType = frameworkType; return this; }
        public Builder runtimeType(RuntimeType runtimeType) { this.runtimeType = runtimeType; return this; }
        public Builder packageManager(PackageManager packageManager) { this.packageManager = packageManager; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder startCommand(String startCommand) { this.startCommand = startCommand; return this; }
        public Builder outputDirectory(String outputDirectory) { this.outputDirectory = outputDirectory; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder healthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder defaultRuntimeVersion(String defaultRuntimeVersion) { this.defaultRuntimeVersion = defaultRuntimeVersion; return this; }
        public Builder dockerfileExists(boolean dockerfileExists) { this.dockerfileExists = dockerfileExists; return this; }
        public Builder environmentVariables(Map<String, String> environmentVariables) { this.environmentVariables = environmentVariables; return this; }
        public Builder basePath(String basePath) { this.basePath = basePath; return this; }

        public FrameworkMetadata build() {
            return new FrameworkMetadata(name, frameworkType, runtimeType, packageManager,
                    buildCommand, startCommand, outputDirectory, port, healthCheckPath,
                    language, defaultRuntimeVersion, dockerfileExists, environmentVariables, basePath);
        }
    }
}
