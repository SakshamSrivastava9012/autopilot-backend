package com.autopilot.service.deployment.intelligence.v5.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The single, immutable source of truth about a repository.
 * Produced exactly once by the RepositoryIntelligenceEngineV5.
 *
 * @since V5 — ADR-004
 */
public class RepositoryModelV5 {

    // ─── Versioning & Provenance ───────────────────────────
    private String schemaVersion;
    private String engineVersion;
    private long generatedAt;
    private String repositoryHash;
    private String commitHash;
    private String branch;
    private String repositoryUrl;

    // ─── Workspace ─────────────────────────────────────────
    private String workspace; // Absolute path to the root of the cloned repository

    // ─── Language & Build ──────────────────────────────────
    private Set<String> languages;
    private Set<String> frameworks; // Informational only — never drives deployment logic
    private Set<String> packageManagers;
    private Set<String> buildSystems;

    // ─── Services ──────────────────────────────────────────
    private List<ServiceDescriptorV5> services;

    // ─── Capabilities (drive deployment decisions) ─────────
    private Set<String> capabilities;

    // ─── Dependencies (detected, never provisioned here) ──
    private List<DependencyDefinition> dependencies;

    // ─── Configuration ─────────────────────────────────────
    private List<EnvironmentDefinition> environmentDefinitions;

    // ─── Assets ────────────────────────────────────────────
    private List<AssetDefinition> assets;

    // ─── Routes ────────────────────────────────────────────
    private List<RouteDefinition> routes;

    // ─── Secrets ───────────────────────────────────────────
    private List<SecretDefinition> secrets;

    // ─── Metadata & Warnings ───────────────────────────────
    private Map<String, String> metadata;
    private List<String> warnings;

    // ─── Discovery Timeline ────────────────────────────────
    private DiscoveryTimeline discoveryTimeline;

    public RepositoryModelV5() {}

    public RepositoryModelV5(String schemaVersion, String engineVersion, long generatedAt, String repositoryHash,
                             String commitHash, String branch, String repositoryUrl, String workspace,
                             Set<String> languages, Set<String> frameworks, Set<String> packageManagers,
                             Set<String> buildSystems, List<ServiceDescriptorV5> services, Set<String> capabilities,
                             List<DependencyDefinition> dependencies, List<EnvironmentDefinition> environmentDefinitions,
                             List<AssetDefinition> assets, List<RouteDefinition> routes, List<SecretDefinition> secrets,
                             Map<String, String> metadata, List<String> warnings, DiscoveryTimeline discoveryTimeline) {
        this.schemaVersion = schemaVersion;
        this.engineVersion = engineVersion;
        this.generatedAt = generatedAt;
        this.repositoryHash = repositoryHash;
        this.commitHash = commitHash;
        this.branch = branch;
        this.repositoryUrl = repositoryUrl;
        this.workspace = workspace;
        this.languages = languages;
        this.frameworks = frameworks;
        this.packageManagers = packageManagers;
        this.buildSystems = buildSystems;
        this.services = services;
        this.capabilities = capabilities;
        this.dependencies = dependencies;
        this.environmentDefinitions = environmentDefinitions;
        this.assets = assets;
        this.routes = routes;
        this.secrets = secrets;
        this.metadata = metadata;
        this.warnings = warnings;
        this.discoveryTimeline = discoveryTimeline;
    }

    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }

    public String getEngineVersion() { return engineVersion; }
    public void setEngineVersion(String engineVersion) { this.engineVersion = engineVersion; }

    public long getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(long generatedAt) { this.generatedAt = generatedAt; }

    public String getRepositoryHash() { return repositoryHash; }
    public void setRepositoryHash(String repositoryHash) { this.repositoryHash = repositoryHash; }

    public String getCommitHash() { return commitHash; }
    public void setCommitHash(String commitHash) { this.commitHash = commitHash; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }

    public String getWorkspace() { return workspace; }
    public void setWorkspace(String workspace) { this.workspace = workspace; }

    public Set<String> getLanguages() { return languages; }
    public void setLanguages(Set<String> languages) { this.languages = languages; }

    public Set<String> getFrameworks() { return frameworks; }
    public void setFrameworks(Set<String> frameworks) { this.frameworks = frameworks; }

    public Set<String> getPackageManagers() { return packageManagers; }
    public void setPackageManagers(Set<String> packageManagers) { this.packageManagers = packageManagers; }

    public Set<String> getBuildSystems() { return buildSystems; }
    public void setBuildSystems(Set<String> buildSystems) { this.buildSystems = buildSystems; }

    public List<ServiceDescriptorV5> getServices() { return services; }
    public void setServices(List<ServiceDescriptorV5> services) { this.services = services; }

    public Set<String> getCapabilities() { return capabilities; }
    public void setCapabilities(Set<String> capabilities) { this.capabilities = capabilities; }

    public List<DependencyDefinition> getDependencies() { return dependencies; }
    public void setDependencies(List<DependencyDefinition> dependencies) { this.dependencies = dependencies; }

    public List<EnvironmentDefinition> getEnvironmentDefinitions() { return environmentDefinitions; }
    public void setEnvironmentDefinitions(List<EnvironmentDefinition> environmentDefinitions) { this.environmentDefinitions = environmentDefinitions; }

    public List<AssetDefinition> getAssets() { return assets; }
    public void setAssets(List<AssetDefinition> assets) { this.assets = assets; }

    public List<RouteDefinition> getRoutes() { return routes; }
    public void setRoutes(List<RouteDefinition> routes) { this.routes = routes; }

    public List<SecretDefinition> getSecrets() { return secrets; }
    public void setSecrets(List<SecretDefinition> secrets) { this.secrets = secrets; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public DiscoveryTimeline getDiscoveryTimeline() { return discoveryTimeline; }
    public void setDiscoveryTimeline(DiscoveryTimeline discoveryTimeline) { this.discoveryTimeline = discoveryTimeline; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String schemaVersion;
        private String engineVersion;
        private long generatedAt;
        private String repositoryHash;
        private String commitHash;
        private String branch;
        private String repositoryUrl;
        private String workspace;
        private Set<String> languages;
        private Set<String> frameworks;
        private Set<String> packageManagers;
        private Set<String> buildSystems;
        private List<ServiceDescriptorV5> services;
        private Set<String> capabilities;
        private List<DependencyDefinition> dependencies;
        private List<EnvironmentDefinition> environmentDefinitions;
        private List<AssetDefinition> assets;
        private List<RouteDefinition> routes;
        private List<SecretDefinition> secrets;
        private Map<String, String> metadata;
        private List<String> warnings;
        private DiscoveryTimeline discoveryTimeline;

        public Builder schemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; return this; }
        public Builder engineVersion(String engineVersion) { this.engineVersion = engineVersion; return this; }
        public Builder generatedAt(long generatedAt) { this.generatedAt = generatedAt; return this; }
        public Builder repositoryHash(String repositoryHash) { this.repositoryHash = repositoryHash; return this; }
        public Builder commitHash(String commitHash) { this.commitHash = commitHash; return this; }
        public Builder branch(String branch) { this.branch = branch; return this; }
        public Builder repositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; return this; }
        public Builder workspace(String workspace) { this.workspace = workspace; return this; }
        public Builder languages(Set<String> languages) { this.languages = languages; return this; }
        public Builder frameworks(Set<String> frameworks) { this.frameworks = frameworks; return this; }
        public Builder packageManagers(Set<String> packageManagers) { this.packageManagers = packageManagers; return this; }
        public Builder buildSystems(Set<String> buildSystems) { this.buildSystems = buildSystems; return this; }
        public Builder services(List<ServiceDescriptorV5> services) { this.services = services; return this; }
        public Builder capabilities(Set<String> capabilities) { this.capabilities = capabilities; return this; }
        public Builder dependencies(List<DependencyDefinition> dependencies) { this.dependencies = dependencies; return this; }
        public Builder environmentDefinitions(List<EnvironmentDefinition> environmentDefinitions) { this.environmentDefinitions = environmentDefinitions; return this; }
        public Builder assets(List<AssetDefinition> assets) { this.assets = assets; return this; }
        public Builder routes(List<RouteDefinition> routes) { this.routes = routes; return this; }
        public Builder secrets(List<SecretDefinition> secrets) { this.secrets = secrets; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder discoveryTimeline(DiscoveryTimeline discoveryTimeline) { this.discoveryTimeline = discoveryTimeline; return this; }

        public RepositoryModelV5 build() {
            return new RepositoryModelV5(schemaVersion, engineVersion, generatedAt, repositoryHash, commitHash, branch,
                    repositoryUrl, workspace, languages, frameworks, packageManagers, buildSystems, services,
                    capabilities, dependencies, environmentDefinitions, assets, routes, secrets, metadata,
                    warnings, discoveryTimeline);
        }
    }
}
