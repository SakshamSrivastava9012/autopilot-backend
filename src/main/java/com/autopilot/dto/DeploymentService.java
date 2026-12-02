package com.autopilot.dto;

import com.autopilot.analyzer.runtime.RuntimeContract;
import java.util.List;

public class DeploymentService {
    private String deploymentId;
    private String serviceId;
    private String name;
    private String framework;
    private String language;
    private String serviceRoot;
    private String dockerContext;
    private String dockerfileLocation;
    private String buildCommand;
    private String startCommand;
    private int port; // container port
    private int hostPort;
    private String basePath;
    private String imageUri;
    private String role;
    private String runtimeVersion;
    private String containerName;

    private String healthPath;
    private String protocol;
    private List<Integer> expectedStatusCodes;
    private int startupTimeout;
    private int retryPolicy;

    private RuntimeContract runtimeContract;

    public DeploymentService() {}

    public DeploymentService(String deploymentId, String serviceId, String name, String framework, String language,
                             String serviceRoot, String dockerContext, String dockerfileLocation, String buildCommand,
                             String startCommand, int port, int hostPort, String basePath, String imageUri,
                             String role, String runtimeVersion, String containerName, String healthPath,
                             String protocol, List<Integer> expectedStatusCodes, int startupTimeout, int retryPolicy,
                             RuntimeContract runtimeContract) {
        this.deploymentId = deploymentId;
        this.serviceId = serviceId;
        this.name = name;
        this.framework = framework;
        this.language = language;
        this.serviceRoot = serviceRoot;
        this.dockerContext = dockerContext;
        this.dockerfileLocation = dockerfileLocation;
        this.buildCommand = buildCommand;
        this.startCommand = startCommand;
        this.port = port;
        this.hostPort = hostPort;
        this.basePath = basePath;
        this.imageUri = imageUri;
        this.role = role;
        this.runtimeVersion = runtimeVersion;
        this.containerName = containerName;
        this.healthPath = healthPath;
        this.protocol = protocol;
        this.expectedStatusCodes = expectedStatusCodes;
        this.startupTimeout = startupTimeout;
        this.retryPolicy = retryPolicy;
        this.runtimeContract = runtimeContract;
    }

    public String getDeploymentId() { return deploymentId; }
    public void setDeploymentId(String deploymentId) { this.deploymentId = deploymentId; }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getServiceRoot() { return serviceRoot; }
    public void setServiceRoot(String serviceRoot) { this.serviceRoot = serviceRoot; }

    public String getDockerContext() { return dockerContext; }
    public void setDockerContext(String dockerContext) { this.dockerContext = dockerContext; }

    public String getDockerfileLocation() { return dockerfileLocation; }
    public void setDockerfileLocation(String dockerfileLocation) { this.dockerfileLocation = dockerfileLocation; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }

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

    public RuntimeContract getRuntimeContract() { return runtimeContract; }
    public void setRuntimeContract(RuntimeContract runtimeContract) { this.runtimeContract = runtimeContract; }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .deploymentId(this.deploymentId)
                .serviceId(this.serviceId)
                .name(this.name)
                .framework(this.framework)
                .language(this.language)
                .serviceRoot(this.serviceRoot)
                .dockerContext(this.dockerContext)
                .dockerfileLocation(this.dockerfileLocation)
                .buildCommand(this.buildCommand)
                .startCommand(this.startCommand)
                .port(this.port)
                .hostPort(this.hostPort)
                .basePath(this.basePath)
                .imageUri(this.imageUri)
                .role(this.role)
                .runtimeVersion(this.runtimeVersion)
                .containerName(this.containerName)
                .healthPath(this.healthPath)
                .protocol(this.protocol)
                .expectedStatusCodes(this.expectedStatusCodes)
                .startupTimeout(this.startupTimeout)
                .retryPolicy(this.retryPolicy)
                .runtimeContract(this.runtimeContract);
    }

    public static class Builder {
        private String deploymentId;
        private String serviceId;
        private String name;
        private String framework;
        private String language;
        private String serviceRoot;
        private String dockerContext;
        private String dockerfileLocation;
        private String buildCommand;
        private String startCommand;
        private int port;
        private int hostPort;
        private String basePath;
        private String imageUri;
        private String role;
        private String runtimeVersion;
        private String containerName;
        private String healthPath;
        private String protocol;
        private List<Integer> expectedStatusCodes;
        private int startupTimeout;
        private int retryPolicy;
        private RuntimeContract runtimeContract;

        public Builder deploymentId(String deploymentId) { this.deploymentId = deploymentId; return this; }
        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder serviceRoot(String serviceRoot) { this.serviceRoot = serviceRoot; return this; }
        public Builder dockerContext(String dockerContext) { this.dockerContext = dockerContext; return this; }
        public Builder dockerfileLocation(String dockerfileLocation) { this.dockerfileLocation = dockerfileLocation; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder startCommand(String startCommand) { this.startCommand = startCommand; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder hostPort(int hostPort) { this.hostPort = hostPort; return this; }
        public Builder basePath(String basePath) { this.basePath = basePath; return this; }
        public Builder imageUri(String imageUri) { this.imageUri = imageUri; return this; }
        public Builder role(String role) { this.role = role; return this; }
        public Builder runtimeVersion(String runtimeVersion) { this.runtimeVersion = runtimeVersion; return this; }
        public Builder containerName(String containerName) { this.containerName = containerName; return this; }
        public Builder healthPath(String healthPath) { this.healthPath = healthPath; return this; }
        public Builder protocol(String protocol) { this.protocol = protocol; return this; }
        public Builder expectedStatusCodes(List<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; return this; }
        public Builder startupTimeout(int startupTimeout) { this.startupTimeout = startupTimeout; return this; }
        public Builder retryPolicy(int retryPolicy) { this.retryPolicy = retryPolicy; return this; }
        public Builder runtimeContract(RuntimeContract runtimeContract) { this.runtimeContract = runtimeContract; return this; }

        public DeploymentService build() {
            return new DeploymentService(deploymentId, serviceId, name, framework, language, serviceRoot,
                    dockerContext, dockerfileLocation, buildCommand, startCommand, port, hostPort, basePath,
                    imageUri, role, runtimeVersion, containerName, healthPath, protocol, expectedStatusCodes,
                    startupTimeout, retryPolicy, runtimeContract);
        }
    }
}
