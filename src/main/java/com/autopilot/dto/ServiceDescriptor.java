package com.autopilot.dto;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import java.util.List;
import java.util.Map;

public class ServiceDescriptor {
    private String serviceId;
    private String displayName;
    private String repositoryRoot;

    private String id;
    private String name;
    private String language;
    private String type;
    private ServiceRole role;
    private String dockerfile;
    private String buildCommand;
    private String healthEndpoint;
    private String routePrefix;
    private List<String> dependencies;
    private int startupOrder;
    private Map<String, String> environment;
    private String serviceRoot;
    private String dockerContext;
    private RuntimeExecutionContract runtimeExecutionContract;
    private com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract;

    public ServiceDescriptor() {}

    public ServiceDescriptor(String serviceId, String displayName, String repositoryRoot,
                             String id, String name, String language, String type,
                             ServiceRole role, String dockerfile, String buildCommand,
                             String healthEndpoint, String routePrefix,
                             List<String> dependencies, int startupOrder, Map<String, String> environment,
                             String serviceRoot, String dockerContext, RuntimeExecutionContract runtimeExecutionContract,
                             com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract) {
        this.serviceId = serviceId;
        this.displayName = displayName;
        this.repositoryRoot = repositoryRoot;
        this.id = id;
        this.name = name;
        this.language = language;
        this.type = type;
        this.role = role;
        this.dockerfile = dockerfile;
        this.buildCommand = buildCommand;
        this.healthEndpoint = healthEndpoint;
        this.routePrefix = routePrefix;
        this.dependencies = dependencies;
        this.startupOrder = startupOrder;
        this.environment = environment;
        this.serviceRoot = serviceRoot;
        this.dockerContext = dockerContext;
        this.runtimeExecutionContract = runtimeExecutionContract;
        this.backendContract = backendContract;
    }

    public String getServiceId() {
        return serviceId != null ? serviceId : id;
    }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getDisplayName() {
        return displayName != null ? displayName : name;
    }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getRepositoryRoot() { return repositoryRoot; }
    public void setRepositoryRoot(String repositoryRoot) { this.repositoryRoot = repositoryRoot; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public ServiceRole getRole() { return role; }
    public void setRole(ServiceRole role) { this.role = role; }

    public String getDockerfile() { return dockerfile; }
    public void setDockerfile(String dockerfile) { this.dockerfile = dockerfile; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getHealthEndpoint() { return healthEndpoint; }
    public void setHealthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; }

    public String getRoutePrefix() { return routePrefix; }
    public void setRoutePrefix(String routePrefix) { this.routePrefix = routePrefix; }

    public List<String> getDependencies() { return dependencies; }
    public void setDependencies(List<String> dependencies) { this.dependencies = dependencies; }

    public int getStartupOrder() { return startupOrder; }
    public void setStartupOrder(int startupOrder) { this.startupOrder = startupOrder; }

    public Map<String, String> getEnvironment() { return environment; }
    public void setEnvironment(Map<String, String> environment) { this.environment = environment; }

    public String getServiceRoot() { return serviceRoot; }
    public void setServiceRoot(String serviceRoot) { this.serviceRoot = serviceRoot; }

    public String getDockerContext() { return dockerContext; }
    public void setDockerContext(String dockerContext) { this.dockerContext = dockerContext; }

    public RuntimeExecutionContract getRuntimeExecutionContract() { return runtimeExecutionContract; }
    public void setRuntimeExecutionContract(RuntimeExecutionContract runtimeExecutionContract) { this.runtimeExecutionContract = runtimeExecutionContract; }

    public com.autopilot.service.deployment.v7.uce.model.BackendContract getBackendContract() { return backendContract; }
    public void setBackendContract(com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract) { this.backendContract = backendContract; }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .serviceId(this.serviceId)
                .displayName(this.displayName)
                .repositoryRoot(this.repositoryRoot)
                .id(this.id)
                .name(this.name)
                .language(this.language)
                .type(this.type)
                .role(this.role)
                .dockerfile(this.dockerfile)
                .buildCommand(this.buildCommand)
                .healthEndpoint(this.healthEndpoint)
                .routePrefix(this.routePrefix)
                .dependencies(this.dependencies)
                .startupOrder(this.startupOrder)
                .environment(this.environment)
                .serviceRoot(this.serviceRoot)
                .dockerContext(this.dockerContext)
                .runtimeExecutionContract(this.runtimeExecutionContract)
                .backendContract(this.backendContract);
    }

    public static class Builder {
        private String serviceId;
        private String displayName;
        private String repositoryRoot;
        private String id;
        private String name;
        private String language;
        private String type;
        private ServiceRole role;
        private String dockerfile;
        private String buildCommand;
        private String healthEndpoint;
        private String routePrefix;
        private List<String> dependencies;
        private int startupOrder;
        private Map<String, String> environment;
        private String serviceRoot;
        private String dockerContext;
        private RuntimeExecutionContract runtimeExecutionContract;
        private com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder repositoryRoot(String repositoryRoot) { this.repositoryRoot = repositoryRoot; return this; }
        public Builder id(String id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder role(ServiceRole role) { this.role = role; return this; }
        public Builder dockerfile(String dockerfile) { this.dockerfile = dockerfile; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder healthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; return this; }
        public Builder routePrefix(String routePrefix) { this.routePrefix = routePrefix; return this; }
        public Builder dependencies(List<String> dependencies) { this.dependencies = dependencies; return this; }
        public Builder startupOrder(int startupOrder) { this.startupOrder = startupOrder; return this; }
        public Builder environment(Map<String, String> environment) { this.environment = environment; return this; }
        public Builder serviceRoot(String serviceRoot) { this.serviceRoot = serviceRoot; return this; }
        public Builder dockerContext(String dockerContext) { this.dockerContext = dockerContext; return this; }
        public Builder runtimeExecutionContract(RuntimeExecutionContract runtimeExecutionContract) { this.runtimeExecutionContract = runtimeExecutionContract; return this; }
        public Builder backendContract(com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract) { this.backendContract = backendContract; return this; }

        public ServiceDescriptor build() {
            if (serviceId == null || serviceId.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("ServiceDescriptor", "serviceId", "serviceId is required");
            }
            if (displayName == null || displayName.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("ServiceDescriptor", "displayName", "displayName is required");
            }
            if (repositoryRoot == null) {
                repositoryRoot = "";
            }
            if (id == null || id.isBlank()) {
                id = serviceId;
            }
            if (name == null || name.isBlank()) {
                name = displayName;
            }
            if (language == null) {
                language = "unknown";
            }
            if (type == null) {
                type = "unknown";
            }
            if (role == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("ServiceDescriptor", "role", "role is required");
            }
            if (dependencies == null) {
                dependencies = new java.util.ArrayList<>();
            }
            if (environment == null) {
                environment = new java.util.HashMap<>();
            }
            if (serviceRoot == null) {
                serviceRoot = "";
            }
            return new ServiceDescriptor(serviceId, displayName, repositoryRoot, id, name, language,
                    type, role, dockerfile, buildCommand, healthEndpoint, routePrefix,
                    dependencies, startupOrder, environment, serviceRoot, dockerContext, runtimeExecutionContract, backendContract);
        }
    }
}
