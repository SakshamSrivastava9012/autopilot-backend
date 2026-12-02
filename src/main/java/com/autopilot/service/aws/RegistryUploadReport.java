package com.autopilot.service.aws;

import java.util.List;

public class RegistryUploadReport {
    private String sessionId;
    private String imageName;
    private String registry;
    private int totalLayers;
    private int alreadyExistedLayers;
    private int uploadedLayers;
    private long totalDurationMs;
    private boolean success;
    private String errorMessage;
    private List<RegistryLayerMetrics> layerMetrics;

    public RegistryUploadReport() {}

    public RegistryUploadReport(String sessionId, String imageName, String registry, int totalLayers,
                                int alreadyExistedLayers, int uploadedLayers, long totalDurationMs,
                                boolean success, String errorMessage, List<RegistryLayerMetrics> layerMetrics) {
        this.sessionId = sessionId;
        this.imageName = imageName;
        this.registry = registry;
        this.totalLayers = totalLayers;
        this.alreadyExistedLayers = alreadyExistedLayers;
        this.uploadedLayers = uploadedLayers;
        this.totalDurationMs = totalDurationMs;
        this.success = success;
        this.errorMessage = errorMessage;
        this.layerMetrics = layerMetrics;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public String getRegistry() { return registry; }
    public void setRegistry(String registry) { this.registry = registry; }

    public int getTotalLayers() { return totalLayers; }
    public void setTotalLayers(int totalLayers) { this.totalLayers = totalLayers; }

    public int getAlreadyExistedLayers() { return alreadyExistedLayers; }
    public void setAlreadyExistedLayers(int alreadyExistedLayers) { this.alreadyExistedLayers = alreadyExistedLayers; }

    public int getUploadedLayers() { return uploadedLayers; }
    public void setUploadedLayers(int uploadedLayers) { this.uploadedLayers = uploadedLayers; }

    public long getTotalDurationMs() { return totalDurationMs; }
    public void setTotalDurationMs(long totalDurationMs) { this.totalDurationMs = totalDurationMs; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public List<RegistryLayerMetrics> getLayerMetrics() { return layerMetrics; }
    public void setLayerMetrics(List<RegistryLayerMetrics> layerMetrics) { this.layerMetrics = layerMetrics; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String sessionId;
        private String imageName;
        private String registry;
        private int totalLayers;
        private int alreadyExistedLayers;
        private int uploadedLayers;
        private long totalDurationMs;
        private boolean success;
        private String errorMessage;
        private List<RegistryLayerMetrics> layerMetrics;

        public Builder sessionId(String sessionId) { this.sessionId = sessionId; return this; }
        public Builder imageName(String imageName) { this.imageName = imageName; return this; }
        public Builder registry(String registry) { this.registry = registry; return this; }
        public Builder totalLayers(int totalLayers) { this.totalLayers = totalLayers; return this; }
        public Builder alreadyExistedLayers(int alreadyExistedLayers) { this.alreadyExistedLayers = alreadyExistedLayers; return this; }
        public Builder uploadedLayers(int uploadedLayers) { this.uploadedLayers = uploadedLayers; return this; }
        public Builder totalDurationMs(long totalDurationMs) { this.totalDurationMs = totalDurationMs; return this; }
        public Builder success(boolean success) { this.success = success; return this; }
        public Builder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public Builder layerMetrics(List<RegistryLayerMetrics> layerMetrics) { this.layerMetrics = layerMetrics; return this; }

        public RegistryUploadReport build() {
            return new RegistryUploadReport(sessionId, imageName, registry, totalLayers, alreadyExistedLayers,
                    uploadedLayers, totalDurationMs, success, errorMessage, layerMetrics);
        }
    }
}
