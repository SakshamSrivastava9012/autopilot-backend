package com.autopilot.service.aws;

import java.util.Set;

public class RegistryRetryReport {
    private String sessionId;
    private int attempt;
    private long backoffDurationMs;
    private String errorTrigger;
    private Set<String> layersExistedBeforeRetry;
    private Set<String> layersUploadedDuringAttempt;

    public RegistryRetryReport() {}

    public RegistryRetryReport(String sessionId, int attempt, long backoffDurationMs, String errorTrigger,
                               Set<String> layersExistedBeforeRetry, Set<String> layersUploadedDuringAttempt) {
        this.sessionId = sessionId;
        this.attempt = attempt;
        this.backoffDurationMs = backoffDurationMs;
        this.errorTrigger = errorTrigger;
        this.layersExistedBeforeRetry = layersExistedBeforeRetry;
        this.layersUploadedDuringAttempt = layersUploadedDuringAttempt;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public int getAttempt() { return attempt; }
    public void setAttempt(int attempt) { this.attempt = attempt; }

    public long getBackoffDurationMs() { return backoffDurationMs; }
    public void setBackoffDurationMs(long backoffDurationMs) { this.backoffDurationMs = backoffDurationMs; }

    public String getErrorTrigger() { return errorTrigger; }
    public void setErrorTrigger(String errorTrigger) { this.errorTrigger = errorTrigger; }

    public Set<String> getLayersExistedBeforeRetry() { return layersExistedBeforeRetry; }
    public void setLayersExistedBeforeRetry(Set<String> layersExistedBeforeRetry) { this.layersExistedBeforeRetry = layersExistedBeforeRetry; }

    public Set<String> getLayersUploadedDuringAttempt() { return layersUploadedDuringAttempt; }
    public void setLayersUploadedDuringAttempt(Set<String> layersUploadedDuringAttempt) { this.layersUploadedDuringAttempt = layersUploadedDuringAttempt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String sessionId;
        private int attempt;
        private long backoffDurationMs;
        private String errorTrigger;
        private Set<String> layersExistedBeforeRetry;
        private Set<String> layersUploadedDuringAttempt;

        public Builder sessionId(String sessionId) { this.sessionId = sessionId; return this; }
        public Builder attempt(int attempt) { this.attempt = attempt; return this; }
        public Builder backoffDurationMs(long backoffDurationMs) { this.backoffDurationMs = backoffDurationMs; return this; }
        public Builder errorTrigger(String errorTrigger) { this.errorTrigger = errorTrigger; return this; }
        public Builder layersExistedBeforeRetry(Set<String> layersExistedBeforeRetry) { this.layersExistedBeforeRetry = layersExistedBeforeRetry; return this; }
        public Builder layersUploadedDuringAttempt(Set<String> layersUploadedDuringAttempt) { this.layersUploadedDuringAttempt = layersUploadedDuringAttempt; return this; }

        public RegistryRetryReport build() {
            return new RegistryRetryReport(sessionId, attempt, backoffDurationMs, errorTrigger, layersExistedBeforeRetry, layersUploadedDuringAttempt);
        }
    }
}
