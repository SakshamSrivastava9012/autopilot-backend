package com.autopilot.service.deployment.intelligence;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An representation of a repository's structure and capabilities.
 * Produced by the RepositoryIntelligenceEngine.
 * No components should scan the filesystem after this model is built.
 */
public class RepositoryModel {
    // Versioning and Caching Primitives
    private String schemaVersion;
    private long generatedAt;
    private String engineVersion;
    private Map<String, String> detectorVersions;
    private String repositoryHash;

    private String repositoryPath;

    // Core capabilities (e.g. SPA, JAVA_SERVER, REST_API)
    private Set<String> capabilities;

    // Informational metadata
    private String primaryLanguage;
    private String detectedFramework; // Informational only! Not for deployment logic.
    private String packageManager;
    private String buildTool;

    // Discovered structural elements
    private boolean hasDocker;
    private boolean hasCompose;
    private boolean hasHelm;
    private boolean hasTerraform;

    // Deep structural discoveries
    private List<String> staticAssetDirectories;
    private List<String> databaseDependencies;
    private List<String> healthEndpoints;
    private List<String> oauthEndpoints;
    private List<Integer> exposedPorts;
    private List<String> runtimeHints;

    public RepositoryModel() {}

    public RepositoryModel(String schemaVersion, long generatedAt, String engineVersion, Map<String, String> detectorVersions,
                           String repositoryHash, String repositoryPath, Set<String> capabilities, String primaryLanguage,
                           String detectedFramework, String packageManager, String buildTool, boolean hasDocker,
                           boolean hasCompose, boolean hasHelm, boolean hasTerraform, List<String> staticAssetDirectories,
                           List<String> databaseDependencies, List<String> healthEndpoints, List<String> oauthEndpoints,
                           List<Integer> exposedPorts, List<String> runtimeHints) {
        this.schemaVersion = schemaVersion;
        this.generatedAt = generatedAt;
        this.engineVersion = engineVersion;
        this.detectorVersions = detectorVersions;
        this.repositoryHash = repositoryHash;
        this.repositoryPath = repositoryPath;
        this.capabilities = capabilities;
        this.primaryLanguage = primaryLanguage;
        this.detectedFramework = detectedFramework;
        this.packageManager = packageManager;
        this.buildTool = buildTool;
        this.hasDocker = hasDocker;
        this.hasCompose = hasCompose;
        this.hasHelm = hasHelm;
        this.hasTerraform = hasTerraform;
        this.staticAssetDirectories = staticAssetDirectories;
        this.databaseDependencies = databaseDependencies;
        this.healthEndpoints = healthEndpoints;
        this.oauthEndpoints = oauthEndpoints;
        this.exposedPorts = exposedPorts;
        this.runtimeHints = runtimeHints;
    }

    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }

    public long getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(long generatedAt) { this.generatedAt = generatedAt; }

    public String getEngineVersion() { return engineVersion; }
    public void setEngineVersion(String engineVersion) { this.engineVersion = engineVersion; }

    public Map<String, String> getDetectorVersions() { return detectorVersions; }
    public void setDetectorVersions(Map<String, String> detectorVersions) { this.detectorVersions = detectorVersions; }

    public String getRepositoryHash() { return repositoryHash; }
    public void setRepositoryHash(String repositoryHash) { this.repositoryHash = repositoryHash; }

    public String getRepositoryPath() { return repositoryPath; }
    public void setRepositoryPath(String repositoryPath) { this.repositoryPath = repositoryPath; }

    public Set<String> getCapabilities() { return capabilities; }
    public void setCapabilities(Set<String> capabilities) { this.capabilities = capabilities; }

    public String getPrimaryLanguage() { return primaryLanguage; }
    public void setPrimaryLanguage(String primaryLanguage) { this.primaryLanguage = primaryLanguage; }

    public String getDetectedFramework() { return detectedFramework; }
    public void setDetectedFramework(String detectedFramework) { this.detectedFramework = detectedFramework; }

    public String getPackageManager() { return packageManager; }
    public void setPackageManager(String packageManager) { this.packageManager = packageManager; }

    public String getBuildTool() { return buildTool; }
    public void setBuildTool(String buildTool) { this.buildTool = buildTool; }

    public boolean isHasDocker() { return hasDocker; }
    public void setHasDocker(boolean hasDocker) { this.hasDocker = hasDocker; }

    public boolean isHasCompose() { return hasCompose; }
    public void setHasCompose(boolean hasCompose) { this.hasCompose = hasCompose; }

    public boolean isHasHelm() { return hasHelm; }
    public void setHasHelm(boolean hasHelm) { this.hasHelm = hasHelm; }

    public boolean isHasTerraform() { return hasTerraform; }
    public void setHasTerraform(boolean hasTerraform) { this.hasTerraform = hasTerraform; }

    public List<String> getStaticAssetDirectories() { return staticAssetDirectories; }
    public void setStaticAssetDirectories(List<String> staticAssetDirectories) { this.staticAssetDirectories = staticAssetDirectories; }

    public List<String> getDatabaseDependencies() { return databaseDependencies; }
    public void setDatabaseDependencies(List<String> databaseDependencies) { this.databaseDependencies = databaseDependencies; }

    public List<String> getHealthEndpoints() { return healthEndpoints; }
    public void setHealthEndpoints(List<String> healthEndpoints) { this.healthEndpoints = healthEndpoints; }

    public List<String> getOauthEndpoints() { return oauthEndpoints; }
    public void setOauthEndpoints(List<String> oauthEndpoints) { this.oauthEndpoints = oauthEndpoints; }

    public List<Integer> getExposedPorts() { return exposedPorts; }
    public void setExposedPorts(List<Integer> exposedPorts) { this.exposedPorts = exposedPorts; }

    public List<String> getRuntimeHints() { return runtimeHints; }
    public void setRuntimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String schemaVersion;
        private long generatedAt;
        private String engineVersion;
        private Map<String, String> detectorVersions;
        private String repositoryHash;
        private String repositoryPath;
        private Set<String> capabilities;
        private String primaryLanguage;
        private String detectedFramework;
        private String packageManager;
        private String buildTool;
        private boolean hasDocker;
        private boolean hasCompose;
        private boolean hasHelm;
        private boolean hasTerraform;
        private List<String> staticAssetDirectories;
        private List<String> databaseDependencies;
        private List<String> healthEndpoints;
        private List<String> oauthEndpoints;
        private List<Integer> exposedPorts;
        private List<String> runtimeHints;

        public Builder schemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; return this; }
        public Builder generatedAt(long generatedAt) { this.generatedAt = generatedAt; return this; }
        public Builder engineVersion(String engineVersion) { this.engineVersion = engineVersion; return this; }
        public Builder detectorVersions(Map<String, String> detectorVersions) { this.detectorVersions = detectorVersions; return this; }
        public Builder repositoryHash(String repositoryHash) { this.repositoryHash = repositoryHash; return this; }
        public Builder repositoryPath(String repositoryPath) { this.repositoryPath = repositoryPath; return this; }
        public Builder capabilities(Set<String> capabilities) { this.capabilities = capabilities; return this; }
        public Builder primaryLanguage(String primaryLanguage) { this.primaryLanguage = primaryLanguage; return this; }
        public Builder detectedFramework(String detectedFramework) { this.detectedFramework = detectedFramework; return this; }
        public Builder packageManager(String packageManager) { this.packageManager = packageManager; return this; }
        public Builder buildTool(String buildTool) { this.buildTool = buildTool; return this; }
        public Builder hasDocker(boolean hasDocker) { this.hasDocker = hasDocker; return this; }
        public Builder hasCompose(boolean hasCompose) { this.hasCompose = hasCompose; return this; }
        public Builder hasHelm(boolean hasHelm) { this.hasHelm = hasHelm; return this; }
        public Builder hasTerraform(boolean hasTerraform) { this.hasTerraform = hasTerraform; return this; }
        public Builder staticAssetDirectories(List<String> staticAssetDirectories) { this.staticAssetDirectories = staticAssetDirectories; return this; }
        public Builder databaseDependencies(List<String> databaseDependencies) { this.databaseDependencies = databaseDependencies; return this; }
        public Builder healthEndpoints(List<String> healthEndpoints) { this.healthEndpoints = healthEndpoints; return this; }
        public Builder oauthEndpoints(List<String> oauthEndpoints) { this.oauthEndpoints = oauthEndpoints; return this; }
        public Builder exposedPorts(List<Integer> exposedPorts) { this.exposedPorts = exposedPorts; return this; }
        public Builder runtimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; return this; }

        public RepositoryModel build() {
            return new RepositoryModel(schemaVersion, generatedAt, engineVersion, detectorVersions, repositoryHash,
                    repositoryPath, capabilities, primaryLanguage, detectedFramework, packageManager, buildTool,
                    hasDocker, hasCompose, hasHelm, hasTerraform, staticAssetDirectories, databaseDependencies,
                    healthEndpoints, oauthEndpoints, exposedPorts, runtimeHints);
        }
    }
}
