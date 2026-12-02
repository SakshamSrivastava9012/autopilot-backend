package com.autopilot.service.deployment.runtime.health;

import java.util.Map;

public class HealthReports {

    public static class HealthNegotiationReport {
        private String negotiatedStrategy;
        private String expectedStrategy;
        private String rationale;
        private Map<String, Object> detectionMetadata;

        public HealthNegotiationReport() {}
        public HealthNegotiationReport(String negotiatedStrategy, String expectedStrategy, String rationale, Map<String, Object> detectionMetadata) {
            this.negotiatedStrategy = negotiatedStrategy;
            this.expectedStrategy = expectedStrategy;
            this.rationale = rationale;
            this.detectionMetadata = detectionMetadata;
        }

        public String getNegotiatedStrategy() { return negotiatedStrategy; }
        public void setNegotiatedStrategy(String negotiatedStrategy) { this.negotiatedStrategy = negotiatedStrategy; }
        public String getExpectedStrategy() { return expectedStrategy; }
        public void setExpectedStrategy(String expectedStrategy) { this.expectedStrategy = expectedStrategy; }
        public String getRationale() { return rationale; }
        public void setRationale(String rationale) { this.rationale = rationale; }
        public Map<String, Object> getDetectionMetadata() { return detectionMetadata; }
        public void setDetectionMetadata(Map<String, Object> detectionMetadata) { this.detectionMetadata = detectionMetadata; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String negotiatedStrategy;
            private String expectedStrategy;
            private String rationale;
            private Map<String, Object> detectionMetadata;
            public Builder negotiatedStrategy(String negotiatedStrategy) { this.negotiatedStrategy = negotiatedStrategy; return this; }
            public Builder expectedStrategy(String expectedStrategy) { this.expectedStrategy = expectedStrategy; return this; }
            public Builder rationale(String rationale) { this.rationale = rationale; return this; }
            public Builder detectionMetadata(Map<String, Object> detectionMetadata) { this.detectionMetadata = detectionMetadata; return this; }
            public HealthNegotiationReport build() { return new HealthNegotiationReport(negotiatedStrategy, expectedStrategy, rationale, detectionMetadata); }
        }
    }

    public static class ReadinessReport {
        private HealthState state;
        private boolean isReady;
        private String evidence;
        private long durationMs;

        public ReadinessReport() {}
        public ReadinessReport(HealthState state, boolean isReady, String evidence, long durationMs) {
            this.state = state;
            this.isReady = isReady;
            this.evidence = evidence;
            this.durationMs = durationMs;
        }

        public HealthState getState() { return state; }
        public void setState(HealthState state) { this.state = state; }
        public boolean isReady() { return isReady; }
        public void setReady(boolean ready) { isReady = ready; }
        public String getEvidence() { return evidence; }
        public void setEvidence(String evidence) { this.evidence = evidence; }
        public long getDurationMs() { return durationMs; }
        public void setDurationMs(long durationMs) { this.durationMs = durationMs; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private HealthState state;
            private boolean isReady;
            private String evidence;
            private long durationMs;
            public Builder state(HealthState state) { this.state = state; return this; }
            public Builder isReady(boolean isReady) { this.isReady = isReady; return this; }
            public Builder evidence(String evidence) { this.evidence = evidence; return this; }
            public Builder durationMs(long durationMs) { this.durationMs = durationMs; return this; }
            public ReadinessReport build() { return new ReadinessReport(state, isReady, evidence, durationMs); }
        }
    }

    public static class LivenessReport {
        private HealthState state;
        private boolean isAlive;
        private String processId;
        private String evidence;

        public LivenessReport() {}
        public LivenessReport(HealthState state, boolean isAlive, String processId, String evidence) {
            this.state = state;
            this.isAlive = isAlive;
            this.processId = processId;
            this.evidence = evidence;
        }

        public HealthState getState() { return state; }
        public void setState(HealthState state) { this.state = state; }
        public boolean isAlive() { return isAlive; }
        public void setAlive(boolean alive) { isAlive = alive; }
        public String getProcessId() { return processId; }
        public void setProcessId(String processId) { this.processId = processId; }
        public String getEvidence() { return evidence; }
        public void setEvidence(String evidence) { this.evidence = evidence; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private HealthState state;
            private boolean isAlive;
            private String processId;
            private String evidence;
            public Builder state(HealthState state) { this.state = state; return this; }
            public Builder isAlive(boolean isAlive) { this.isAlive = isAlive; return this; }
            public Builder processId(String processId) { this.processId = processId; return this; }
            public Builder evidence(String evidence) { this.evidence = evidence; return this; }
            public LivenessReport build() { return new LivenessReport(state, isAlive, processId, evidence); }
        }
    }

    public static class HealthFailureReport {
        private String rootCause;
        private String evidence;
        private String negotiatedStrategy;
        private String expectedStrategy;
        private String observedResult;
        private String recommendation;
        private HealthState terminalState;

        public HealthFailureReport() {}
        public HealthFailureReport(String rootCause, String evidence, String negotiatedStrategy, String expectedStrategy,
                                   String observedResult, String recommendation, HealthState terminalState) {
            this.rootCause = rootCause;
            this.evidence = evidence;
            this.negotiatedStrategy = negotiatedStrategy;
            this.expectedStrategy = expectedStrategy;
            this.observedResult = observedResult;
            this.recommendation = recommendation;
            this.terminalState = terminalState;
        }

        public String getRootCause() { return rootCause; }
        public void setRootCause(String rootCause) { this.rootCause = rootCause; }
        public String getEvidence() { return evidence; }
        public void setEvidence(String evidence) { this.evidence = evidence; }
        public String getNegotiatedStrategy() { return negotiatedStrategy; }
        public void setNegotiatedStrategy(String negotiatedStrategy) { this.negotiatedStrategy = negotiatedStrategy; }
        public String getExpectedStrategy() { return expectedStrategy; }
        public void setExpectedStrategy(String expectedStrategy) { this.expectedStrategy = expectedStrategy; }
        public String getObservedResult() { return observedResult; }
        public void setObservedResult(String observedResult) { this.observedResult = observedResult; }
        public String getRecommendation() { return recommendation; }
        public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
        public HealthState getTerminalState() { return terminalState; }
        public void setTerminalState(HealthState terminalState) { this.terminalState = terminalState; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String rootCause;
            private String evidence;
            private String negotiatedStrategy;
            private String expectedStrategy;
            private String observedResult;
            private String recommendation;
            private HealthState terminalState;
            public Builder rootCause(String rootCause) { this.rootCause = rootCause; return this; }
            public Builder evidence(String evidence) { this.evidence = evidence; return this; }
            public Builder negotiatedStrategy(String negotiatedStrategy) { this.negotiatedStrategy = negotiatedStrategy; return this; }
            public Builder expectedStrategy(String expectedStrategy) { this.expectedStrategy = expectedStrategy; return this; }
            public Builder observedResult(String observedResult) { this.observedResult = observedResult; return this; }
            public Builder recommendation(String recommendation) { this.recommendation = recommendation; return this; }
            public Builder terminalState(HealthState terminalState) { this.terminalState = terminalState; return this; }
            public HealthFailureReport build() { return new HealthFailureReport(rootCause, evidence, negotiatedStrategy, expectedStrategy, observedResult, recommendation, terminalState); }
        }
    }
}
