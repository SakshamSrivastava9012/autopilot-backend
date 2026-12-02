package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.List;

/**
 * Result returned by an ExecutionNode after a rollback operation.
 *
 * @since V5.4
 */
public class RollbackResult {
    private boolean success;
    private String nodeId;
    private String message;
    private List<String> logs;
    private List<String> warnings;
    private long durationMs;

    public RollbackResult() {}

    public RollbackResult(boolean success, String nodeId, String message, List<String> logs, List<String> warnings, long durationMs) {
        this.success = success;
        this.nodeId = nodeId;
        this.message = message;
        this.logs = logs;
        this.warnings = warnings;
        this.durationMs = durationMs;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<String> getLogs() { return logs; }
    public void setLogs(List<String> logs) { this.logs = logs; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean success;
        private String nodeId;
        private String message;
        private List<String> logs;
        private List<String> warnings;
        private long durationMs;

        public Builder success(boolean success) { this.success = success; return this; }
        public Builder nodeId(String nodeId) { this.nodeId = nodeId; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder logs(List<String> logs) { this.logs = logs; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder durationMs(long durationMs) { this.durationMs = durationMs; return this; }

        public RollbackResult build() {
            return new RollbackResult(success, nodeId, message, logs, warnings, durationMs);
        }
    }
}
