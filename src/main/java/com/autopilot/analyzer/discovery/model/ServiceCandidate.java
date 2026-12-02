package com.autopilot.analyzer.discovery.model;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a discovered deployable service candidate in the repository.
 * Identity is governed strictly by serviceId and serviceRoot path, completely decoupled from folder naming.
 */
public class ServiceCandidate {
    private final String serviceId;
    private final String displayName;
    private final Path serviceRoot;
    private final Path repositoryRoot;
    private final String framework;
    private final String language;
    private final String runtime;
    private final String role;
    private final int confidence;
    private final String buildCommand;
    private final String startCommand;
    private final Integer containerPort;
    private final String healthCheckPath;
    private final Map<String, String> metadata;

    public ServiceCandidate(String serviceId, String displayName, Path serviceRoot, Path repositoryRoot,
                            String framework, String language, String runtime, String role,
                            int confidence, String buildCommand, String startCommand,
                            Integer containerPort, String healthCheckPath, Map<String, String> metadata) {
        this.serviceId = serviceId;
        this.displayName = displayName;
        this.serviceRoot = serviceRoot;
        this.repositoryRoot = repositoryRoot;
        this.framework = framework;
        this.language = language;
        this.runtime = runtime;
        this.role = role;
        this.confidence = confidence;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.containerPort = containerPort;
        this.healthCheckPath = healthCheckPath;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Collections.emptyMap();
    }

    public String getServiceId() { return serviceId; }
    public String getDisplayName() { return displayName; }
    public Path getServiceRoot() { return serviceRoot; }
    public Path getRepositoryRoot() { return repositoryRoot; }
    public String getFramework() { return framework; }
    public String getLanguage() { return language; }
    public String getRuntime() { return runtime; }
    public String getRole() { return role; }
    public int getConfidence() { return confidence; }
    public String getBuildCommand() { return buildCommand; }
    public String getStartCommand() { return startCommand; }
    public Integer getContainerPort() { return containerPort; }
    public String getHealthCheckPath() { return healthCheckPath; }
    public Map<String, String> getMetadata() { return metadata; }

    public Builder toBuilder() {
        return builder()
                .serviceId(serviceId)
                .displayName(displayName)
                .serviceRoot(serviceRoot)
                .repositoryRoot(repositoryRoot)
                .framework(framework)
                .language(language)
                .runtime(runtime)
                .role(role)
                .confidence(confidence)
                .buildCommand(buildCommand)
                .startCommand(startCommand)
                .containerPort(containerPort)
                .healthCheckPath(healthCheckPath)
                .metadata(metadata);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String serviceId;
        private String displayName;
        private Path serviceRoot;
        private Path repositoryRoot;
        private String framework;
        private String language;
        private String runtime;
        private String role;
        private int confidence;
        private String buildCommand;
        private String startCommand;
        private Integer containerPort;
        private String healthCheckPath;
        private Map<String, String> metadata = new HashMap<>();

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder serviceRoot(Path serviceRoot) { this.serviceRoot = serviceRoot; return this; }
        public Builder repositoryRoot(Path repositoryRoot) { this.repositoryRoot = repositoryRoot; return this; }
        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder runtime(String runtime) { this.runtime = runtime; return this; }
        public Builder role(String role) { this.role = role; return this; }
        public Builder confidence(int confidence) { this.confidence = confidence; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder startCommand(String startCommand) { this.startCommand = startCommand; return this; }
        public Builder containerPort(Integer containerPort) { this.containerPort = containerPort; return this; }
        public Builder healthCheckPath(String healthCheckPath) { this.healthCheckPath = healthCheckPath; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata != null ? metadata : new HashMap<>(); return this; }

        public ServiceCandidate build() {
            return new ServiceCandidate(serviceId, displayName, serviceRoot, repositoryRoot,
                    framework, language, runtime, role, confidence, buildCommand,
                    startCommand, containerPort, healthCheckPath, metadata);
        }
    }
}
