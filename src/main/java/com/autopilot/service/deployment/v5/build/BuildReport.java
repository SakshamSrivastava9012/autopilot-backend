package com.autopilot.service.deployment.v5.build;

import java.util.List;

/**
 * Immutable report of a build execution.
 *
 * @since V5.3
 */
public class BuildReport {
    private String serviceId;
    private String strategy;
    private boolean success;
    private long durationMs;
    private long imageSizeBytes;
    private List<String> warnings;
    private List<String> errors;

    public BuildReport() {}

    public BuildReport(String serviceId, String strategy, boolean success, long durationMs,
                       long imageSizeBytes, List<String> warnings, List<String> errors) {
        this.serviceId = serviceId;
        this.strategy = strategy;
        this.success = success;
        this.durationMs = durationMs;
        this.imageSizeBytes = imageSizeBytes;
        this.warnings = warnings;
        this.errors = errors;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public long getImageSizeBytes() { return imageSizeBytes; }
    public void setImageSizeBytes(long imageSizeBytes) { this.imageSizeBytes = imageSizeBytes; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private String strategy;
        private boolean success;
        private long durationMs;
        private long imageSizeBytes;
        private List<String> warnings;
        private List<String> errors;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder strategy(String strategy) { this.strategy = strategy; return this; }
        public Builder success(boolean success) { this.success = success; return this; }
        public Builder durationMs(long durationMs) { this.durationMs = durationMs; return this; }
        public Builder imageSizeBytes(long imageSizeBytes) { this.imageSizeBytes = imageSizeBytes; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder errors(List<String> errors) { this.errors = errors; return this; }

        public BuildReport build() {
            return new BuildReport(serviceId, strategy, success, durationMs, imageSizeBytes, warnings, errors);
        }
    }
}
