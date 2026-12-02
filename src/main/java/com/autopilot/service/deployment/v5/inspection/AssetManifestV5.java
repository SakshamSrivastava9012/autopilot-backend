package com.autopilot.service.deployment.v5.inspection;

/**
 * Asset manifest entry discovered during runtime inspection.
 * Describes assets as they exist inside the built container — never rewrites them.
 *
 * @since V5.3 — ADR-006
 */
public class AssetManifestV5 {
    private String logicalPath;           // e.g. "static/js/main.abc123.js"
    private String containerPath;         // e.g. "/app/build/static/js/main.abc123.js"
    private String mimeType;              // e.g. "application/javascript"
    private boolean cacheable;
    private boolean requiresBasePath;     // Does this asset reference relative paths that need prefix?
    private boolean generated;            // Was this asset produced by the build (vs checked in)?
    private boolean runtimeAccessible;    // Can the container serve this at runtime?

    public AssetManifestV5() {}

    public AssetManifestV5(String logicalPath, String containerPath, String mimeType, boolean cacheable,
                           boolean requiresBasePath, boolean generated, boolean runtimeAccessible) {
        this.logicalPath = logicalPath;
        this.containerPath = containerPath;
        this.mimeType = mimeType;
        this.cacheable = cacheable;
        this.requiresBasePath = requiresBasePath;
        this.generated = generated;
        this.runtimeAccessible = runtimeAccessible;
    }

    public String getLogicalPath() { return logicalPath; }
    public void setLogicalPath(String logicalPath) { this.logicalPath = logicalPath; }

    public String getContainerPath() { return containerPath; }
    public void setContainerPath(String containerPath) { this.containerPath = containerPath; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public boolean isCacheable() { return cacheable; }
    public void setCacheable(boolean cacheable) { this.cacheable = cacheable; }

    public boolean isRequiresBasePath() { return requiresBasePath; }
    public void setRequiresBasePath(boolean requiresBasePath) { this.requiresBasePath = requiresBasePath; }

    public boolean isGenerated() { return generated; }
    public void setGenerated(boolean generated) { this.generated = generated; }

    public boolean isRuntimeAccessible() { return runtimeAccessible; }
    public void setRuntimeAccessible(boolean runtimeAccessible) { this.runtimeAccessible = runtimeAccessible; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String logicalPath;
        private String containerPath;
        private String mimeType;
        private boolean cacheable;
        private boolean requiresBasePath;
        private boolean generated;
        private boolean runtimeAccessible;

        public Builder logicalPath(String logicalPath) { this.logicalPath = logicalPath; return this; }
        public Builder containerPath(String containerPath) { this.containerPath = containerPath; return this; }
        public Builder mimeType(String mimeType) { this.mimeType = mimeType; return this; }
        public Builder cacheable(boolean cacheable) { this.cacheable = cacheable; return this; }
        public Builder requiresBasePath(boolean requiresBasePath) { this.requiresBasePath = requiresBasePath; return this; }
        public Builder generated(boolean generated) { this.generated = generated; return this; }
        public Builder runtimeAccessible(boolean runtimeAccessible) { this.runtimeAccessible = runtimeAccessible; return this; }

        public AssetManifestV5 build() {
            return new AssetManifestV5(logicalPath, containerPath, mimeType, cacheable, requiresBasePath, generated, runtimeAccessible);
        }
    }
}
