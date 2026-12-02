package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.List;

/**
 * Health verification returned by an ExecutionNode.
 *
 * @since V5.4
 */
public class ExecutionHealth {
    private boolean healthy;
    private String nodeId;
    private String statusMessage;
    private List<String> diagnostics;

    public ExecutionHealth() {}

    public ExecutionHealth(boolean healthy, String nodeId, String statusMessage, List<String> diagnostics) {
        this.healthy = healthy;
        this.nodeId = nodeId;
        this.statusMessage = statusMessage;
        this.diagnostics = diagnostics;
    }

    public boolean isHealthy() { return healthy; }
    public void setHealthy(boolean healthy) { this.healthy = healthy; }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }

    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }

    public List<String> getDiagnostics() { return diagnostics; }
    public void setDiagnostics(List<String> diagnostics) { this.diagnostics = diagnostics; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean healthy;
        private String nodeId;
        private String statusMessage;
        private List<String> diagnostics;

        public Builder healthy(boolean healthy) { this.healthy = healthy; return this; }
        public Builder nodeId(String nodeId) { this.nodeId = nodeId; return this; }
        public Builder statusMessage(String statusMessage) { this.statusMessage = statusMessage; return this; }
        public Builder diagnostics(List<String> diagnostics) { this.diagnostics = diagnostics; return this; }

        public ExecutionHealth build() {
            return new ExecutionHealth(healthy, nodeId, statusMessage, diagnostics);
        }
    }
}
