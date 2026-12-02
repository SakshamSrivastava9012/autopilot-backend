package com.autopilot.graph;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a service node in the repository graph.
 * serviceId is the single canonical identifier for every node.
 */
public class RepositoryNode {
    private final String serviceId;
    private final String displayName;
    private final String framework;
    private final String language;
    private final String role;
    private final String repositoryRoot;
    private final String dockerContext;
    private final String runtime;
    private final String buildCommand;
    private final String startCommand;
    private final String healthEndpoint;
    private final Integer containerPort;
    private final String routePrefix;
    private final Integer startupOrder;
    private final List<String> dependencies;
    private final List<String> dependents;
    private final Map<String, String> metadata;

    public RepositoryNode(String serviceId, String displayName, String framework, String language,
                          String role, String repositoryRoot, String dockerContext, String runtime,
                          String buildCommand, String startCommand, String healthEndpoint,
                          Integer containerPort, String routePrefix, Integer startupOrder,
                          List<String> dependencies, List<String> dependents, Map<String, String> metadata) {
        this.serviceId = serviceId;
        this.displayName = displayName;
        this.framework = framework;
        this.language = language;
        this.role = role;
        this.repositoryRoot = repositoryRoot;
        this.dockerContext = dockerContext;
        this.runtime = runtime;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.healthEndpoint = healthEndpoint;
        this.containerPort = containerPort;
        this.routePrefix = routePrefix;
        this.startupOrder = startupOrder;
        this.dependencies = dependencies;
        this.dependents = dependents;
        this.metadata = metadata;
    }

    public String getServiceId() { return serviceId; }
    public String getDisplayName() { return displayName; }
    public String getFramework() { return framework; }
    public String getLanguage() { return language; }
    public String getRole() { return role; }
    public String getRepositoryRoot() { return repositoryRoot; }
    public String getDockerContext() { return dockerContext; }
    public String getRuntime() { return runtime; }
    public String getBuildCommand() { return buildCommand; }
    public String getStartCommand() { return startCommand; }
    public String getHealthEndpoint() { return healthEndpoint; }
    public Integer getContainerPort() { return containerPort; }
    public String getRoutePrefix() { return routePrefix; }
    public Integer getStartupOrder() { return startupOrder; }

    public List<String> getDependencies() {
        return dependencies != null ? Collections.unmodifiableList(dependencies) : Collections.emptyList();
    }

    public List<String> getDependents() {
        return dependents != null ? Collections.unmodifiableList(dependents) : Collections.emptyList();
    }

    public Map<String, String> getMetadata() {
        return metadata != null ? Collections.unmodifiableMap(metadata) : Collections.emptyMap();
    }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .serviceId(this.serviceId)
                .displayName(this.displayName)
                .framework(this.framework)
                .language(this.language)
                .role(this.role)
                .repositoryRoot(this.repositoryRoot)
                .dockerContext(this.dockerContext)
                .runtime(this.runtime)
                .buildCommand(this.buildCommand)
                .startCommand(this.startCommand)
                .healthEndpoint(this.healthEndpoint)
                .containerPort(this.containerPort)
                .routePrefix(this.routePrefix)
                .startupOrder(this.startupOrder)
                .dependencies(this.dependencies)
                .dependents(this.dependents)
                .metadata(this.metadata);
    }

    public static class Builder {
        private String serviceId;
        private String displayName;
        private String framework;
        private String language;
        private String role;
        private String repositoryRoot;
        private String dockerContext;
        private String runtime;
        private String buildCommand;
        private String startCommand;
        private String healthEndpoint;
        private Integer containerPort;
        private String routePrefix;
        private Integer startupOrder;
        private List<String> dependencies;
        private List<String> dependents;
        private Map<String, String> metadata;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder role(String role) { this.role = role; return this; }
        public Builder repositoryRoot(String repositoryRoot) { this.repositoryRoot = repositoryRoot; return this; }
        public Builder dockerContext(String dockerContext) { this.dockerContext = dockerContext; return this; }
        public Builder runtime(String runtime) { this.runtime = runtime; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder startCommand(String startCommand) { this.startCommand = startCommand; return this; }
        public Builder healthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; return this; }
        public Builder containerPort(Integer containerPort) { this.containerPort = containerPort; return this; }
        public Builder routePrefix(String routePrefix) { this.routePrefix = routePrefix; return this; }
        public Builder startupOrder(Integer startupOrder) { this.startupOrder = startupOrder; return this; }
        public Builder dependencies(List<String> dependencies) { this.dependencies = dependencies; return this; }
        public Builder dependents(List<String> dependents) { this.dependents = dependents; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        public RepositoryNode build() {
            return new RepositoryNode(serviceId, displayName, framework, language, role, repositoryRoot,
                    dockerContext, runtime, buildCommand, startCommand, healthEndpoint, containerPort,
                    routePrefix, startupOrder, dependencies, dependents, metadata);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RepositoryNode that = (RepositoryNode) o;
        return Objects.equals(serviceId, that.serviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceId);
    }
}
