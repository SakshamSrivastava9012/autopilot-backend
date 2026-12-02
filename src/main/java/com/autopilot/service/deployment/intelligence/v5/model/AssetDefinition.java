package com.autopilot.service.deployment.intelligence.v5.model;

/**
 * Describes a discovered static asset directory.
 * The engine never rewrites or patches assets.
 *
 * @since V5
 */
public class AssetDefinition {
    private String path;             // Relative path, e.g. "public/", "static/", "dist/"
    private String type;             // PUBLIC, STATIC, BUILD_OUTPUT, NEXT_STATIC, RESOURCES
    private String serviceId;        // Which service this belongs to (null for root-level)
    private long estimatedSizeBytes;

    public AssetDefinition() {}

    public AssetDefinition(String path, String type, String serviceId, long estimatedSizeBytes) {
        this.path = path;
        this.type = type;
        this.serviceId = serviceId;
        this.estimatedSizeBytes = estimatedSizeBytes;
    }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public long getEstimatedSizeBytes() { return estimatedSizeBytes; }
    public void setEstimatedSizeBytes(long estimatedSizeBytes) { this.estimatedSizeBytes = estimatedSizeBytes; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String path;
        private String type;
        private String serviceId;
        private long estimatedSizeBytes;

        public Builder path(String path) { this.path = path; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder estimatedSizeBytes(long estimatedSizeBytes) { this.estimatedSizeBytes = estimatedSizeBytes; return this; }

        public AssetDefinition build() {
            return new AssetDefinition(path, type, serviceId, estimatedSizeBytes);
        }
    }
}
