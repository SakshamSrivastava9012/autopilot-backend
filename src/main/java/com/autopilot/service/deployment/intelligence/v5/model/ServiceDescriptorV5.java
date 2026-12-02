package com.autopilot.service.deployment.intelligence.v5.model;

import java.util.List;
import java.util.Set;

/**
 * Describes a single independently deployable service discovered within a repository.
 * Examples: frontend/, backend/, api/, worker/, apps/web, packages/api
 *
 * @since V5
 */
public class ServiceDescriptorV5 {
    private String serviceId;
    private String name;
    private String root;             // Relative path from repository root (e.g. "backend/")
    private String language;
    private String framework;        // Informational only
    private String role;             // e.g. FRONTEND, BACKEND, WORKER, GATEWAY, ADMIN
    private String packageManager;
    private String buildSystem;
    private String entrypoint;       // e.g. "src/main/java/App.java", "index.js"
    private boolean dockerfileExists;
    private String dockerfilePath;
    private Set<String> capabilities;
    private List<String> runtimeHints;

    public ServiceDescriptorV5() {}

    public ServiceDescriptorV5(String serviceId, String name, String root, String language, String framework,
                               String role, String packageManager, String buildSystem, String entrypoint,
                               boolean dockerfileExists, String dockerfilePath, Set<String> capabilities,
                               List<String> runtimeHints) {
        this.serviceId = serviceId;
        this.name = name;
        this.root = root;
        this.language = language;
        this.framework = framework;
        this.role = role;
        this.packageManager = packageManager;
        this.buildSystem = buildSystem;
        this.entrypoint = entrypoint;
        this.dockerfileExists = dockerfileExists;
        this.dockerfilePath = dockerfilePath;
        this.capabilities = capabilities;
        this.runtimeHints = runtimeHints;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRoot() { return root; }
    public void setRoot(String root) { this.root = root; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPackageManager() { return packageManager; }
    public void setPackageManager(String packageManager) { this.packageManager = packageManager; }

    public String getBuildSystem() { return buildSystem; }
    public void setBuildSystem(String buildSystem) { this.buildSystem = buildSystem; }

    public String getEntrypoint() { return entrypoint; }
    public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }

    public boolean isDockerfileExists() { return dockerfileExists; }
    public void setDockerfileExists(boolean dockerfileExists) { this.dockerfileExists = dockerfileExists; }

    public String getDockerfilePath() { return dockerfilePath; }
    public void setDockerfilePath(String dockerfilePath) { this.dockerfilePath = dockerfilePath; }

    public Set<String> getCapabilities() { return capabilities; }
    public void setCapabilities(Set<String> capabilities) { this.capabilities = capabilities; }

    public List<String> getRuntimeHints() { return runtimeHints; }
    public void setRuntimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private String name;
        private String root;
        private String language;
        private String framework;
        private String role;
        private String packageManager;
        private String buildSystem;
        private String entrypoint;
        private boolean dockerfileExists;
        private String dockerfilePath;
        private Set<String> capabilities;
        private List<String> runtimeHints;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder root(String root) { this.root = root; return this; }
        public Builder language(String language) { this.language = language; return this; }
        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder role(String role) { this.role = role; return this; }
        public Builder packageManager(String packageManager) { this.packageManager = packageManager; return this; }
        public Builder buildSystem(String buildSystem) { this.buildSystem = buildSystem; return this; }
        public Builder entrypoint(String entrypoint) { this.entrypoint = entrypoint; return this; }
        public Builder dockerfileExists(boolean dockerfileExists) { this.dockerfileExists = dockerfileExists; return this; }
        public Builder dockerfilePath(String dockerfilePath) { this.dockerfilePath = dockerfilePath; return this; }
        public Builder capabilities(Set<String> capabilities) { this.capabilities = capabilities; return this; }
        public Builder runtimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; return this; }

        public ServiceDescriptorV5 build() {
            return new ServiceDescriptorV5(serviceId, name, root, language, framework, role, packageManager,
                    buildSystem, entrypoint, dockerfileExists, dockerfilePath, capabilities, runtimeHints);
        }
    }
}
