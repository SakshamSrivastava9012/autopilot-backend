package com.autopilot.service.aws;

import java.util.*;

public class RegistryUploadSession {
    private final String sessionId;
    private final String imageName;
    private final String registry;
    private final long startTime;

    private int totalLayers;
    private Set<String> completedLayers = new HashSet<>();
    private Map<String, RegistryLayerMetrics> layerMetrics = new HashMap<>();
    private int totalRetries;
    private long endTime;

    public RegistryUploadSession(String imageName, String registry) {
        this.sessionId = UUID.randomUUID().toString();
        this.imageName = imageName;
        this.registry = registry;
        this.startTime = System.currentTimeMillis();
    }

    public String getSessionId() { return sessionId; }
    public String getImageName() { return imageName; }
    public String getRegistry() { return registry; }
    public long getStartTime() { return startTime; }

    public int getTotalLayers() { return totalLayers; }
    public void setTotalLayers(int totalLayers) { this.totalLayers = totalLayers; }

    public Set<String> getCompletedLayers() { return completedLayers; }
    public void setCompletedLayers(Set<String> completedLayers) { this.completedLayers = completedLayers; }

    public Map<String, RegistryLayerMetrics> getLayerMetrics() { return layerMetrics; }
    public void setLayerMetrics(Map<String, RegistryLayerMetrics> layerMetrics) { this.layerMetrics = layerMetrics; }

    public int getTotalRetries() { return totalRetries; }
    public void setTotalRetries(int totalRetries) { this.totalRetries = totalRetries; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }
}
