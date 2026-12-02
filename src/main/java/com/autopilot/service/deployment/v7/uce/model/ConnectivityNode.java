package com.autopilot.service.deployment.v7.uce.model;

import java.util.Map;

public class ConnectivityNode {
    private final String id;
    private final String type; // e.g., BROWSER, PUBLIC_URL, PROXY, HOST_PORT, CONTAINER, FRAMEWORK, ENDPOINT
    private final Map<String, String> metadata;

    public ConnectivityNode(String id, String type, Map<String, String> metadata) {
        this.id = id;
        this.type = type;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Map.of();
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public Map<String, String> getMetadata() { return metadata; }
}
