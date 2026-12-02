package com.autopilot.service.deployment.v7.uce.model;

import java.util.List;
import java.util.Map;

/**
 * Immutable connectivity graph describing the complete request path for a deployed service.
 * This is the SINGLE SOURCE OF TRUTH after deployment for verifying end-to-end connectivity.
 *
 * Every service produces exactly one ConnectivityGraph.
 * Every edge in the graph must be verified before deployment can be declared successful.
 */
public class ConnectivityGraph {
    private final String serviceId;
    private final String serviceName;
    private final String role; // "frontend", "backend", "worker"
    private final String publicUrl;
    private final String reverseProxyPath;
    private final int hostPort;
    private final int containerPort;
    private final String containerName;
    private final String runtimeExecutable;
    private final String framework;
    private final String protocol;
    private final String healthEndpoint;
    private final String apiPrefix;
    private final String contextPath;
    private final String staticPrefix;
    private final boolean websocketSupport;
    private final boolean spaFallback;
    private final String path;
    private final List<String> expectedEnvVars;
    private final Map<String, String> expectedConfig;
    private final List<DependencyEdge> dependencyEdges;
    private final List<ConnectivityNode> nodes;
    private final List<ConnectivityEdge> edges;
    private final BackendContract backendContract;

    public ConnectivityGraph(Builder builder) {
        this.serviceId = builder.serviceId;
        this.serviceName = builder.serviceName;
        this.role = builder.role;
        this.publicUrl = builder.publicUrl;
        this.reverseProxyPath = builder.reverseProxyPath;
        this.hostPort = builder.hostPort;
        this.containerPort = builder.containerPort;
        this.containerName = builder.containerName;
        this.runtimeExecutable = builder.runtimeExecutable;
        this.framework = builder.framework;
        this.protocol = builder.protocol;
        this.healthEndpoint = builder.healthEndpoint;
        this.apiPrefix = builder.apiPrefix;
        this.contextPath = builder.contextPath;
        this.staticPrefix = builder.staticPrefix;
        this.websocketSupport = builder.websocketSupport;
        this.spaFallback = builder.spaFallback;
        this.path = builder.path;
        this.expectedEnvVars = builder.expectedEnvVars != null ? List.copyOf(builder.expectedEnvVars) : List.of();
        this.expectedConfig = builder.expectedConfig != null ? Map.copyOf(builder.expectedConfig) : Map.of();
        this.dependencyEdges = builder.dependencyEdges != null ? List.copyOf(builder.dependencyEdges) : List.of();
        this.nodes = builder.nodes != null ? List.copyOf(builder.nodes) : List.of();
        this.edges = builder.edges != null ? List.copyOf(builder.edges) : List.of();
        this.backendContract = builder.backendContract;
    }

    public String getServiceId() { return serviceId; }
    public String getServiceName() { return serviceName; }
    public String getRole() { return role; }
    public String getPublicUrl() { return publicUrl; }
    public String getReverseProxyPath() { return reverseProxyPath; }
    public int getHostPort() { return hostPort; }
    public int getContainerPort() { return containerPort; }
    public String getContainerName() { return containerName; }
    public String getRuntimeExecutable() { return runtimeExecutable; }
    public String getFramework() { return framework; }
    public String getProtocol() { return protocol; }
    public String getHealthEndpoint() { return healthEndpoint; }
    public String getApiPrefix() { return apiPrefix; }
    public String getContextPath() { return contextPath; }
    public String getStaticPrefix() { return staticPrefix; }
    public boolean isWebsocketSupport() { return websocketSupport; }
    public boolean isSpaFallback() { return spaFallback; }
    public String getPath() { return path; }
    public List<String> getExpectedEnvVars() { return expectedEnvVars; }
    public Map<String, String> getExpectedConfig() { return expectedConfig; }
    public List<DependencyEdge> getDependencyEdges() { return dependencyEdges; }
    public List<ConnectivityNode> getNodes() { return nodes; }
    public List<ConnectivityEdge> getEdges() { return edges; }
    public BackendContract getBackendContract() { return backendContract; }

    public boolean isFrontend() {
        return "frontend".equalsIgnoreCase(role) || "spa".equalsIgnoreCase(role);
    }

    public boolean isBackend() {
        return "backend".equalsIgnoreCase(role) || "api".equalsIgnoreCase(role);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private String serviceName;
        private String role;
        private String publicUrl;
        private String reverseProxyPath;
        private int hostPort;
        private int containerPort;
        private String containerName;
        private String runtimeExecutable;
        private String framework;
        private String protocol;
        private String healthEndpoint;
        private String apiPrefix;
        private String contextPath;
        private String staticPrefix;
        private boolean websocketSupport;
        private boolean spaFallback;
        private String path;
        private List<String> expectedEnvVars;
        private Map<String, String> expectedConfig;
        private List<DependencyEdge> dependencyEdges;
        private List<ConnectivityNode> nodes;
        private List<ConnectivityEdge> edges;
        private BackendContract backendContract;

        public Builder serviceId(String v) { this.serviceId = v; return this; }
        public Builder serviceName(String v) { this.serviceName = v; return this; }
        public Builder role(String v) { this.role = v; return this; }
        public Builder publicUrl(String v) { this.publicUrl = v; return this; }
        public Builder reverseProxyPath(String v) { this.reverseProxyPath = v; return this; }
        public Builder hostPort(int v) { this.hostPort = v; return this; }
        public Builder containerPort(int v) { this.containerPort = v; return this; }
        public Builder containerName(String v) { this.containerName = v; return this; }
        public Builder runtimeExecutable(String v) { this.runtimeExecutable = v; return this; }
        public Builder framework(String v) { this.framework = v; return this; }
        public Builder protocol(String v) { this.protocol = v; return this; }
        public Builder healthEndpoint(String v) { this.healthEndpoint = v; return this; }
        public Builder apiPrefix(String v) { this.apiPrefix = v; return this; }
        public Builder contextPath(String v) { this.contextPath = v; return this; }
        public Builder staticPrefix(String v) { this.staticPrefix = v; return this; }
        public Builder websocketSupport(boolean v) { this.websocketSupport = v; return this; }
        public Builder spaFallback(boolean v) { this.spaFallback = v; return this; }
        public Builder path(String v) { this.path = v; return this; }
        public Builder expectedEnvVars(List<String> v) { this.expectedEnvVars = v; return this; }
        public Builder expectedConfig(Map<String, String> v) { this.expectedConfig = v; return this; }
        public Builder dependencyEdges(List<DependencyEdge> v) { this.dependencyEdges = v; return this; }
        public Builder nodes(List<ConnectivityNode> v) { this.nodes = v; return this; }
        public Builder edges(List<ConnectivityEdge> v) { this.edges = v; return this; }
        public Builder backendContract(BackendContract v) { this.backendContract = v; return this; }
        public ConnectivityGraph build() { return new ConnectivityGraph(this); }
    }

    /**
     * Represents a dependency edge: Backend -> MySQL, Backend -> Redis, etc.
     */
    public static class DependencyEdge {
        private final String dependencyName;
        private final String dependencyType; // "mysql", "redis", "postgres", "mongo", "rabbitmq", "kafka"
        private final String containerName;
        private final int port;

        public DependencyEdge(String dependencyName, String dependencyType, String containerName, int port) {
            this.dependencyName = dependencyName;
            this.dependencyType = dependencyType;
            this.containerName = containerName;
            this.port = port;
        }

        public String getDependencyName() { return dependencyName; }
        public String getDependencyType() { return dependencyType; }
        public String getContainerName() { return containerName; }
        public int getPort() { return port; }
    }
}
