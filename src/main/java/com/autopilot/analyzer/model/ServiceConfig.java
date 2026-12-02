package com.autopilot.analyzer.model;

import com.autopilot.analyzer.runtime.AssetContract;
import com.autopilot.analyzer.runtime.HealthContract;
import com.autopilot.analyzer.runtime.RoutingContract;
import com.autopilot.service.deployment.v5.runtime.python.PythonRuntimeContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthority;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthorityViolationException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceConfig {

    private String name; // Keeps human-readable display name for backward compatibility
    private String displayName; // Explicit human-readable label (e.g. folder name)
    private String serviceId; // Canonical Service Identity (e.g. svc_a91f3d)

    private String serviceRoot; // absolute path
    private String repositoryRoot;
    private String dockerContext;
    private String dockerfileLocation;

    private String framework;
    private String originalFramework; // Immutable once set — never loses detected identity
    private String frameworkDetected; // Immutable detected framework
    private String currentStrategy;   // Mutable build/deployment strategy
    private String path; // absolute path, equal to serviceRoot
    private String buildContext;
    private List<String> expectedManifestFiles;
    private String dockerStrategy;
    private String validatorStrategy;

    private String buildCommand;
    private String startCommand;
    private String entrypoint; // Start command / entrypoint
    private Integer port;
    private boolean dockerfileExists;

    // CSIS Dependency & Order tracking
    private List<String> dependencies = new ArrayList<>(); // Dependent serviceIds
    private Integer startupOrder;

    // Runtime Contracts
    private HealthContract healthContract;
    private RoutingContract routingContract;
    private AssetContract assetContract;
    private PythonRuntimeContext pythonRuntimeContext;

    // Database detection
    private String requiresDatabase; // e.g., "POSTGRES", "MYSQL", "MONGO"
    private String databaseEnvVarName; // e.g., "DATABASE_URL" or "SPRING_DATASOURCE_URL"

    // Universal Backend Contract
    private com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract;

    // Failsafe Metadata
    private String strategyUsed;   // DOCKERFILE, TEMPLATE, AI_GENERATED, FALLBACK
    private String language;       // java, javascript, python, go, rust
    private String runtimeVersion; // e.g. "21", "20", "3.10"
    private String runtime;
    private String packageManager;
    private String artifactLocation;

    // Confidence scoring (0-100)
    private Integer confidence;

    // Detected environment variables
    private List<String> envVariables;
    private java.util.Map<String, String> envVars = new java.util.HashMap<>();

    public java.util.Map<String, String> getEnvVars() {
        if (envVars == null) envVars = new java.util.HashMap<>();
        return envVars;
    }
    public void setEnvVars(java.util.Map<String, String> envVars) {
        this.envVars = envVars != null ? envVars : new java.util.HashMap<>();
    }

    // Build steps for multi-step builds
    private List<String> buildSteps;

    // Generated deployment manifest
    private DeploymentManifest deploymentManifest;

    private String basePath;
    private String role; // e.g. frontend, backend, worker, api, etc.

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDisplayName() {
        if (displayName != null && !displayName.isBlank()) {
            return displayName;
        }
        return name != null ? name : serviceId;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
        if (this.name == null) {
            this.name = displayName;
        }
    }

    public String getServiceId() {
        return serviceId != null ? serviceId : name;
    }

    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
        if (this.name == null) {
            this.name = serviceId;
        }
    }

    public String getServiceRoot() {
        return serviceRoot != null ? serviceRoot : path;
    }

    public void setServiceRoot(String serviceRoot) {
        this.serviceRoot = serviceRoot;
        this.path = serviceRoot;
        this.dockerContext = serviceRoot;
    }

    public String getRepositoryRoot() { return repositoryRoot; }
    public void setRepositoryRoot(String repositoryRoot) { this.repositoryRoot = repositoryRoot; }

    public String getDockerContext() { return dockerContext; }
    public void setDockerContext(String dockerContext) { this.dockerContext = dockerContext; }

    public String getDockerfileLocation() { return dockerfileLocation; }
    public void setDockerfileLocation(String dockerfileLocation) { this.dockerfileLocation = dockerfileLocation; }

    public String getFramework() { return framework; }
    public void setFramework(String framework) {
        this.framework = framework;
        // Record the original framework identity the first time it is set.
        // This value is immutable: downstream fallback logic may change
        // `framework` to "generic" during self-healing, but
        // `originalFramework` preserves the real detected identity.
        if (this.originalFramework == null && framework != null && !framework.isBlank()) {
            this.originalFramework = framework;
        }
        if (this.frameworkDetected == null && framework != null && !framework.isBlank()) {
            this.frameworkDetected = framework;
        }
    }

    public String getFrameworkDetected() {
        return frameworkDetected != null ? frameworkDetected : getOriginalFramework();
    }

    public void setFrameworkDetected(String frameworkDetected) {
        if (this.frameworkDetected == null && frameworkDetected != null && !frameworkDetected.isBlank()) {
            this.frameworkDetected = frameworkDetected;
        }
        if (this.originalFramework == null && frameworkDetected != null && !frameworkDetected.isBlank()) {
            this.originalFramework = frameworkDetected;
        }
    }

    public String getCurrentStrategy() {
        return currentStrategy != null ? currentStrategy : strategyUsed;
    }

    public void setCurrentStrategy(String currentStrategy) {
        this.currentStrategy = currentStrategy;
        this.strategyUsed = currentStrategy;
    }

    /**
     * Returns the originally detected framework identity.
     * This value is set once during analysis and is immutable.
     * Downstream components (Docker generation, health checks, startup negotiation)
     * should use this instead of getFramework() when they need the true framework.
     */
    public String getOriginalFramework() {
        if (frameworkDetected != null) {
            return frameworkDetected;
        }
        return originalFramework != null ? originalFramework : framework;
    }

    public String getPath() { return path != null ? path : serviceRoot; }
    public void setPath(String path) {
        this.path = path;
        if (this.serviceRoot == null) {
            this.serviceRoot = path;
        }
    }

    public String getBuildContext() { return buildContext; }
    public void setBuildContext(String buildContext) { this.buildContext = buildContext; }

    public List<String> getExpectedManifestFiles() { return expectedManifestFiles; }
    public void setExpectedManifestFiles(List<String> expectedManifestFiles) { this.expectedManifestFiles = expectedManifestFiles; }

    public String getDockerStrategy() { return dockerStrategy; }
    public void setDockerStrategy(String dockerStrategy) { this.dockerStrategy = dockerStrategy; }

    public String getValidatorStrategy() { return validatorStrategy; }
    public void setValidatorStrategy(String validatorStrategy) { this.validatorStrategy = validatorStrategy; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getStartCommand() {
        String key = this.serviceId != null ? this.serviceId : this.name;
        if (RuntimeAuthority.isBuildCompleted(key)) {
            throw new RuntimeAuthorityViolationException("Accessing ServiceConfig.startCommand after build completion is forbidden.");
        }
        return startCommand;
    }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }

    public String getEntrypoint() {
        return entrypoint != null ? entrypoint : startCommand;
    }
    public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }

    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }

    public boolean isDockerfileExists() { return dockerfileExists; }
    public void setDockerfileExists(boolean dockerfileExists) { this.dockerfileExists = dockerfileExists; }

    public List<String> getDependencies() { return dependencies; }
    public void setDependencies(List<String> dependencies) { this.dependencies = dependencies; }

    public Integer getStartupOrder() { return startupOrder; }
    public void setStartupOrder(Integer startupOrder) { this.startupOrder = startupOrder; }

    public HealthContract getHealthContract() { return healthContract; }
    public void setHealthContract(HealthContract healthContract) { this.healthContract = healthContract; }

    public RoutingContract getRoutingContract() { return routingContract; }
    public void setRoutingContract(RoutingContract routingContract) { this.routingContract = routingContract; }

    public AssetContract getAssetContract() { return assetContract; }
    public void setAssetContract(AssetContract assetContract) { this.assetContract = assetContract; }

    public PythonRuntimeContext getPythonRuntimeContext() { return pythonRuntimeContext; }
    public void setPythonRuntimeContext(PythonRuntimeContext pythonRuntimeContext) { this.pythonRuntimeContext = pythonRuntimeContext; }

    public String getRequiresDatabase() { return requiresDatabase; }
    public void setRequiresDatabase(String requiresDatabase) { this.requiresDatabase = requiresDatabase; }

    public String getDatabaseEnvVarName() { return databaseEnvVarName; }
    public void setDatabaseEnvVarName(String databaseEnvVarName) { this.databaseEnvVarName = databaseEnvVarName; }

    public String getStrategyUsed() { return strategyUsed; }
    public void setStrategyUsed(String strategyUsed) { this.strategyUsed = strategyUsed; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getRuntimeVersion() { return runtimeVersion; }
    public void setRuntimeVersion(String runtimeVersion) { this.runtimeVersion = runtimeVersion; }

    public String getRuntime() { return runtime; }
    public void setRuntime(String runtime) { this.runtime = runtime; }

    public String getPackageManager() { return packageManager; }
    public void setPackageManager(String packageManager) { this.packageManager = packageManager; }

    public String getArtifactLocation() { return artifactLocation; }
    public void setArtifactLocation(String artifactLocation) { this.artifactLocation = artifactLocation; }

    public Integer getConfidence() { return confidence; }
    public void setConfidence(Integer confidence) { this.confidence = confidence; }

    public List<String> getEnvVariables() { return envVariables; }
    public void setEnvVariables(List<String> envVariables) { this.envVariables = envVariables; }

    public List<String> getBuildSteps() { return buildSteps; }
    public void setBuildSteps(List<String> buildSteps) { this.buildSteps = buildSteps; }

    public DeploymentManifest getDeploymentManifest() { return deploymentManifest; }
    public void setDeploymentManifest(DeploymentManifest deploymentManifest) { this.deploymentManifest = deploymentManifest; }

    public String getBasePath() { return basePath; }
    public void setBasePath(String basePath) { this.basePath = basePath; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public com.autopilot.service.deployment.v7.uce.model.BackendContract getBackendContract() { return backendContract; }
    public void setBackendContract(com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract) { this.backendContract = backendContract; }

    public void validate() {
        Objects.requireNonNull(getDisplayName(), "displayName/name cannot be null");
        Objects.requireNonNull(serviceId, "serviceId cannot be null");
        Objects.requireNonNull(getPath(), "path cannot be null");
        Objects.requireNonNull(framework, "framework cannot be null");
        if (getDisplayName().isBlank()) throw new IllegalStateException("Service displayName cannot be blank");
        if (serviceId.isBlank()) throw new IllegalStateException("Service ID cannot be blank");
        if (getPath().isBlank()) throw new IllegalStateException("Service path cannot be blank");
        if (framework.isBlank()) throw new IllegalStateException("Service framework cannot be blank");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ServiceConfig that = (ServiceConfig) o;
        return Objects.equals(serviceId, that.serviceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceId);
    }
}
