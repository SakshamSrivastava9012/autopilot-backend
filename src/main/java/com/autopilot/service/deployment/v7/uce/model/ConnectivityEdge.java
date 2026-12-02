package com.autopilot.service.deployment.v7.uce.model;

public class ConnectivityEdge {
    private final String sourceId;
    private final String targetId;
    private final String label;

    public ConnectivityEdge(String sourceId, String targetId, String label) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.label = label;
    }

    public String getSourceId() { return sourceId; }
    public String getTargetId() { return targetId; }
    public String getLabel() { return label; }
}
