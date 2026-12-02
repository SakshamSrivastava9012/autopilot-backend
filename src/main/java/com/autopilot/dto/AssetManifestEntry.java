package com.autopilot.dto;

public class AssetManifestEntry {
    private String logicalPath;
    private String containerPath;
    private String publicUrl;
    private boolean requiresPrefix;
    private boolean cacheable;

    public AssetManifestEntry() {}

    public AssetManifestEntry(String logicalPath, String containerPath, String publicUrl, boolean requiresPrefix, boolean cacheable) {
        this.logicalPath = logicalPath;
        this.containerPath = containerPath;
        this.publicUrl = publicUrl;
        this.requiresPrefix = requiresPrefix;
        this.cacheable = cacheable;
    }

    public String getLogicalPath() { return logicalPath; }
    public void setLogicalPath(String logicalPath) { this.logicalPath = logicalPath; }

    public String getContainerPath() { return containerPath; }
    public void setContainerPath(String containerPath) { this.containerPath = containerPath; }

    public String getPublicUrl() { return publicUrl; }
    public void setPublicUrl(String publicUrl) { this.publicUrl = publicUrl; }

    public boolean isRequiresPrefix() { return requiresPrefix; }
    public void setRequiresPrefix(boolean requiresPrefix) { this.requiresPrefix = requiresPrefix; }

    public boolean isCacheable() { return cacheable; }
    public void setCacheable(boolean cacheable) { this.cacheable = cacheable; }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .logicalPath(this.logicalPath)
                .containerPath(this.containerPath)
                .publicUrl(this.publicUrl)
                .requiresPrefix(this.requiresPrefix)
                .cacheable(this.cacheable);
    }

    public static class Builder {
        private String logicalPath;
        private String containerPath;
        private String publicUrl;
        private boolean requiresPrefix;
        private boolean cacheable;

        public Builder logicalPath(String logicalPath) { this.logicalPath = logicalPath; return this; }
        public Builder containerPath(String containerPath) { this.containerPath = containerPath; return this; }
        public Builder publicUrl(String publicUrl) { this.publicUrl = publicUrl; return this; }
        public Builder requiresPrefix(boolean requiresPrefix) { this.requiresPrefix = requiresPrefix; return this; }
        public Builder cacheable(boolean cacheable) { this.cacheable = cacheable; return this; }

        public AssetManifestEntry build() {
            if (logicalPath == null || logicalPath.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("AssetManifestEntry", "logicalPath", "logicalPath is required");
            }
            if (containerPath == null || containerPath.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("AssetManifestEntry", "containerPath", "containerPath is required");
            }
            if (publicUrl == null || publicUrl.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("AssetManifestEntry", "publicUrl", "publicUrl is required");
            }
            return new AssetManifestEntry(logicalPath, containerPath, publicUrl, requiresPrefix, cacheable);
        }
    }
}
