package com.autopilot.dto;

import java.util.List;

public class DeployedService {
    private String serviceId;
    private String displayName;
    private String name;
    private String framework;
    private String language;
    private String path;
    private int port;
    private int hostPort;
    private String basePath;
    private String imageUri;
    private String role; // "frontend", "backend", "worker"
    private String buildCommand;
    private String startCommand;
    private String runtimeVersion;
    private String containerName;

    private String healthPath;
    private String protocol;
    private List<Integer> expectedStatusCodes;
    private int startupTimeout;
    private int retryPolicy;

    // Universal Routing and Asset contracts
    private com.autopilot.analyzer.runtime.RoutingContract routingContract;
    private com.autopilot.analyzer.runtime.AssetContract assetContract;
    private com.autopilot.analyzer.runtime.HealthContract healthContract;
    private com.autopilot.analyzer.runtime.OAuthContract oauthContract;
    private com.autopilot.analyzer.runtime.RuntimeContract runtimeContract;
    private com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract;

    public DeployedService() {}

    public DeployedService(String name, String framework, String language, String path, int port, int hostPort, String basePath, String imageUri, String role, String buildCommand, String startCommand, String runtimeVersion) {
        this.name = name;
        this.displayName = name;
        this.serviceId = name;
        this.framework = framework;
        this.language = language;
        this.path = path;
        this.port = port;
        this.hostPort = hostPort;
        this.basePath = basePath;
        this.imageUri = imageUri;
        this.role = role;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.runtimeVersion = runtimeVersion;
        this.healthPath = "/";
        this.protocol = "HTTP";
        this.expectedStatusCodes = List.of(200, 204, 301, 302, 404);
        this.startupTimeout = 60;
        this.retryPolicy = 20;
    }

    public DeployedService(String name, String framework, String language, String path, int port, int hostPort, String basePath, String imageUri, String role, String buildCommand, String startCommand, String runtimeVersion, String healthPath, String protocol, List<Integer> expectedStatusCodes, int startupTimeout, int retryPolicy) {
        this.name = name;
        this.displayName = name;
        this.serviceId = name;
        this.framework = framework;
        this.language = language;
        this.path = path;
        this.port = port;
        this.hostPort = hostPort;
        this.basePath = basePath;
        this.imageUri = imageUri;
        this.role = role;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.runtimeVersion = runtimeVersion;
        this.healthPath = healthPath;
        this.protocol = protocol;
        this.expectedStatusCodes = expectedStatusCodes;
        this.startupTimeout = startupTimeout;
        this.retryPolicy = retryPolicy;
    }

    public String getServiceId() {
        return serviceId != null ? serviceId : name;
    }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getDisplayName() {
        return displayName != null ? displayName : name;
    }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public int getHostPort() { return hostPort; }
    public void setHostPort(int hostPort) { this.hostPort = hostPort; }

    public String getBasePath() { return basePath; }
    public void setBasePath(String basePath) { this.basePath = basePath; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }

    public String getRuntimeVersion() { return runtimeVersion; }
    public void setRuntimeVersion(String runtimeVersion) { this.runtimeVersion = runtimeVersion; }

    public String getContainerName() { return containerName; }
    public void setContainerName(String containerName) { this.containerName = containerName; }

    public String getHealthPath() { return healthPath; }
    public void setHealthPath(String healthPath) { this.healthPath = healthPath; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public List<Integer> getExpectedStatusCodes() { return expectedStatusCodes; }
    public void setExpectedStatusCodes(List<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; }

    public int getStartupTimeout() { return startupTimeout; }
    public void setStartupTimeout(int startupTimeout) { this.startupTimeout = startupTimeout; }

    public int getRetryPolicy() { return retryPolicy; }
    public void setRetryPolicy(int retryPolicy) { this.retryPolicy = retryPolicy; }

    public com.autopilot.analyzer.runtime.RoutingContract getRoutingContract() { return routingContract; }
    public void setRoutingContract(com.autopilot.analyzer.runtime.RoutingContract routingContract) { this.routingContract = routingContract; }

    public com.autopilot.analyzer.runtime.AssetContract getAssetContract() { return assetContract; }
    public void setAssetContract(com.autopilot.analyzer.runtime.AssetContract assetContract) { this.assetContract = assetContract; }

    public com.autopilot.analyzer.runtime.HealthContract getHealthContract() { return healthContract; }
    public void setHealthContract(com.autopilot.analyzer.runtime.HealthContract healthContract) { this.healthContract = healthContract; }

    public com.autopilot.analyzer.runtime.OAuthContract getOauthContract() { return oauthContract; }
    public void setOauthContract(com.autopilot.analyzer.runtime.OAuthContract oauthContract) { this.oauthContract = oauthContract; }

    public com.autopilot.analyzer.runtime.RuntimeContract getRuntimeContract() { return runtimeContract; }
    public void setRuntimeContract(com.autopilot.analyzer.runtime.RuntimeContract runtimeContract) { this.runtimeContract = runtimeContract; }

    public com.autopilot.service.deployment.v7.uce.model.BackendContract getBackendContract() { return backendContract; }
    public void setBackendContract(com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract) { this.backendContract = backendContract; }
}
