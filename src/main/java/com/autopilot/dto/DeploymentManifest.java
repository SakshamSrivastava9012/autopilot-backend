package com.autopilot.dto;

import java.util.List;
import java.util.Map;

public class DeploymentManifest {
    private String deploymentId;
    private String application;
    private List<ServiceDescriptor> services;
    private List<RouteDescriptor> routes;
    private List<String> volumes;
    private List<String> networks;
    private List<AssetManifestEntry> assets;
    private List<String> capabilities;
    private EnvironmentContract environmentContract;
    private DatabaseDescriptor database;
    private Map<String, Object> runtimeReports;

    // SQLite/V5 volume fields
    private String databaseType;         // e.g. "SQLITE"
    private String persistenceStrategy;  // e.g. "LOCAL_VOLUME"
    private String volumeName;
    private String mountPath;
    private String storageDriver;

    public DeploymentManifest() {}

    public DeploymentManifest(String deploymentId, String application, List<ServiceDescriptor> services,
                              List<RouteDescriptor> routes, List<String> volumes, List<String> networks,
                              List<AssetManifestEntry> assets, List<String> capabilities,
                              EnvironmentContract environmentContract, DatabaseDescriptor database,
                              Map<String, Object> runtimeReports, String databaseType,
                              String persistenceStrategy, String volumeName, String mountPath, String storageDriver) {
        if (deploymentId == null || deploymentId.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "deploymentId", "deploymentId must not be null or blank");
        }
        if (application == null || application.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "application", "application must not be null or blank");
        }
        if (services == null || services.isEmpty()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "services", "services must not be null or empty");
        }
        for (ServiceDescriptor sd : services) {
            if (sd == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "services element", "services element cannot be null");
            }
        }
        if (routes == null) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "routes", "routes must not be null");
        }
        for (RouteDescriptor rd : routes) {
            if (rd == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "routes element", "routes element cannot be null");
            }
        }
        if (assets == null) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "assets", "assets must not be null");
        }
        if (networks == null) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "networks", "networks must not be null");
        }
        if (volumes == null) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "volumes", "volumes must not be null");
        }

        this.deploymentId = deploymentId;
        this.application = application;
        this.services = services;
        this.routes = routes;
        this.volumes = volumes;
        this.networks = networks;
        this.assets = assets;
        this.capabilities = capabilities;
        this.environmentContract = environmentContract;
        this.database = database;
        this.runtimeReports = runtimeReports;
        this.databaseType = databaseType;
        this.persistenceStrategy = persistenceStrategy;
        this.volumeName = volumeName;
        this.mountPath = mountPath;
        this.storageDriver = storageDriver;
    }

    public String getDeploymentId() { return deploymentId; }
    public void setDeploymentId(String deploymentId) { this.deploymentId = deploymentId; }

    public String getApplication() { return application; }
    public void setApplication(String application) { this.application = application; }

    public List<ServiceDescriptor> getServices() { return services; }
    public void setServices(List<ServiceDescriptor> services) { this.services = services; }

    public List<RouteDescriptor> getRoutes() { return routes; }
    public void setRoutes(List<RouteDescriptor> routes) { this.routes = routes; }

    public List<String> getVolumes() { return volumes; }
    public void setVolumes(List<String> volumes) { this.volumes = volumes; }

    public List<String> getNetworks() { return networks; }
    public void setNetworks(List<String> networks) { this.networks = networks; }

    public List<AssetManifestEntry> getAssets() { return assets; }
    public void setAssets(List<AssetManifestEntry> assets) { this.assets = assets; }

    public List<String> getCapabilities() { return capabilities; }
    public void setCapabilities(List<String> capabilities) { this.capabilities = capabilities; }

    public EnvironmentContract getEnvironmentContract() { return environmentContract; }
    public void setEnvironmentContract(EnvironmentContract environmentContract) { this.environmentContract = environmentContract; }

    public DatabaseDescriptor getDatabase() { return database; }
    public void setDatabase(DatabaseDescriptor database) { this.database = database; }

    public Map<String, Object> getRuntimeReports() { return runtimeReports; }
    public void setRuntimeReports(Map<String, Object> runtimeReports) { this.runtimeReports = runtimeReports; }

    public String getDatabaseType() { return databaseType; }
    public void setDatabaseType(String databaseType) { this.databaseType = databaseType; }

    public String getPersistenceStrategy() { return persistenceStrategy; }
    public void setPersistenceStrategy(String persistenceStrategy) { this.persistenceStrategy = persistenceStrategy; }

    public String getVolumeName() { return volumeName; }
    public void setVolumeName(String volumeName) { this.volumeName = volumeName; }

    public String getMountPath() { return mountPath; }
    public void setMountPath(String mountPath) { this.mountPath = mountPath; }

    public String getStorageDriver() { return storageDriver; }
    public void setStorageDriver(String storageDriver) { this.storageDriver = storageDriver; }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .deploymentId(this.deploymentId)
                .application(this.application)
                .services(this.services)
                .routes(this.routes)
                .volumes(this.volumes)
                .networks(this.networks)
                .assets(this.assets)
                .capabilities(this.capabilities)
                .environmentContract(this.environmentContract)
                .database(this.database)
                .runtimeReports(this.runtimeReports)
                .databaseType(this.databaseType)
                .persistenceStrategy(this.persistenceStrategy)
                .volumeName(this.volumeName)
                .mountPath(this.mountPath)
                .storageDriver(this.storageDriver);
    }

    public static class Builder {
        private String deploymentId;
        private String application;
        private List<ServiceDescriptor> services;
        private List<RouteDescriptor> routes;
        private List<String> volumes;
        private List<String> networks;
        private List<AssetManifestEntry> assets;
        private List<String> capabilities;
        private EnvironmentContract environmentContract;
        private DatabaseDescriptor database;
        private Map<String, Object> runtimeReports;
        private String databaseType;
        private String persistenceStrategy;
        private String volumeName;
        private String mountPath;
        private String storageDriver;

        public Builder deploymentId(String deploymentId) { this.deploymentId = deploymentId; return this; }
        public Builder application(String application) { this.application = application; return this; }
        public Builder services(List<ServiceDescriptor> services) { this.services = services; return this; }
        public Builder routes(List<RouteDescriptor> routes) { this.routes = routes; return this; }
        public Builder volumes(List<String> volumes) { this.volumes = volumes; return this; }
        public Builder networks(List<String> networks) { this.networks = networks; return this; }
        public Builder assets(List<AssetManifestEntry> assets) { this.assets = assets; return this; }
        public Builder capabilities(List<String> capabilities) { this.capabilities = capabilities; return this; }
        public Builder environmentContract(EnvironmentContract environmentContract) { this.environmentContract = environmentContract; return this; }
        public Builder database(DatabaseDescriptor database) { this.database = database; return this; }
        public Builder runtimeReports(Map<String, Object> runtimeReports) { this.runtimeReports = runtimeReports; return this; }
        public Builder databaseType(String databaseType) { this.databaseType = databaseType; return this; }
        public Builder persistenceStrategy(String persistenceStrategy) { this.persistenceStrategy = persistenceStrategy; return this; }
        public Builder volumeName(String volumeName) { this.volumeName = volumeName; return this; }
        public Builder mountPath(String mountPath) { this.mountPath = mountPath; return this; }
        public Builder storageDriver(String storageDriver) { this.storageDriver = storageDriver; return this; }

        public DeploymentManifest buildValidated() {
            if (deploymentId == null || deploymentId.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "deploymentId", "deploymentId is required and must not be null or blank");
            }
            if (application == null || application.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "application", "application is required and must not be null or blank");
            }
            if (services == null || services.isEmpty()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "services", "services is required and must not be null or empty");
            }
            for (ServiceDescriptor sd : services) {
                if (sd == null) {
                    throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "services element", "services element cannot be null");
                }
            }
            if (routes == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "routes", "routes is required and must not be null");
            }
            for (RouteDescriptor rd : routes) {
                if (rd == null) {
                    throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "routes element", "routes element cannot be null");
                }
            }
            if (assets == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "assets", "assets is required and must not be null");
            }
            if (networks == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "networks", "networks is required and must not be null");
            }
            if (volumes == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("DeploymentManifest", "volumes", "volumes is required and must not be null");
            }
            return new DeploymentManifest(deploymentId, application, services, routes, volumes, networks, assets, capabilities,
                    environmentContract, database, runtimeReports, databaseType, persistenceStrategy, volumeName, mountPath, storageDriver);
        }
    }
}
