package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.List;
import java.util.Map;

/**
 * Result returned by an ExecutionNode after execution.
 *
 * @since V5.4
 */
public class ExecutionResult {
    private boolean success;
    private String nodeId;
    private String message;
    private Map<String, Object> outputs;
    private List<String> logs;
    private List<String> warnings;
    private long executionDurationMs;

    public ExecutionResult() {}

    public ExecutionResult(boolean success, String nodeId, String message, Map<String, Object> outputs,
                           List<String> logs, List<String> warnings, long executionDurationMs) {
        this.success = success;
        this.nodeId = nodeId;
        this.message = message;
        this.outputs = outputs;
        this.logs = logs;
        this.warnings = warnings;
        this.executionDurationMs = executionDurationMs;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Map<String, Object> getOutputs() { return outputs; }
    public void setOutputs(Map<String, Object> outputs) { this.outputs = outputs; }

    public List<String> getLogs() { return logs; }
    public void setLogs(List<String> logs) { this.logs = logs; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public long getExecutionDurationMs() { return executionDurationMs; }
    public void setExecutionDurationMs(long executionDurationMs) { this.executionDurationMs = executionDurationMs; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean success;
        private String nodeId;
        private String message;
        private Map<String, Object> outputs;
        private List<String> logs;
        private List<String> warnings;
        private long executionDurationMs;

        public Builder success(boolean success) { this.success = success; return this; }
        public Builder nodeId(String nodeId) { this.nodeId = nodeId; return this; }
        public Builder message(String message) { this.message = message; return this; }
        public Builder outputs(Map<String, Object> outputs) { this.outputs = outputs; return this; }
        public Builder logs(List<String> logs) { this.logs = logs; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder executionDurationMs(long executionDurationMs) { this.executionDurationMs = executionDurationMs; return this; }

        public ExecutionResult build() {
            return new ExecutionResult(success, nodeId, message, outputs, logs, warnings, executionDurationMs);
        }
    }
}
