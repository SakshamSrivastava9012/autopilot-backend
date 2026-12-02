package com.autopilot.service.deployment.v5.negotiation;

import java.util.List;

/**
 * Report of a single dependency negotiation decision.
 * Provides full auditability for the Deployrix dashboard.
 *
 * @since V5.2 — ADR-005
 */
public class NegotiationReport {
    private String dependencyType;
    private String decision;            // e.g. "EXISTING_EXTERNAL", "DOCKER_RUNTIME"
    private int confidence;
    private String reason;
    private List<String> evidence;
    private List<String> rulesMatched;
    private List<String> warnings;

    public NegotiationReport() {}

    public NegotiationReport(String dependencyType, String decision, int confidence, String reason,
                             List<String> evidence, List<String> rulesMatched, List<String> warnings) {
        this.dependencyType = dependencyType;
        this.decision = decision;
        this.confidence = confidence;
        this.reason = reason;
        this.evidence = evidence;
        this.rulesMatched = rulesMatched;
        this.warnings = warnings;
    }

    public String getDependencyType() { return dependencyType; }
    public void setDependencyType(String dependencyType) { this.dependencyType = dependencyType; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public int getConfidence() { return confidence; }
    public void setConfidence(int confidence) { this.confidence = confidence; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public List<String> getEvidence() { return evidence; }
    public void setEvidence(List<String> evidence) { this.evidence = evidence; }

    public List<String> getRulesMatched() { return rulesMatched; }
    public void setRulesMatched(List<String> rulesMatched) { this.rulesMatched = rulesMatched; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String dependencyType;
        private String decision;
        private int confidence;
        private String reason;
        private List<String> evidence;
        private List<String> rulesMatched;
        private List<String> warnings;

        public Builder dependencyType(String dependencyType) { this.dependencyType = dependencyType; return this; }
        public Builder decision(String decision) { this.decision = decision; return this; }
        public Builder confidence(int confidence) { this.confidence = confidence; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder evidence(List<String> evidence) { this.evidence = evidence; return this; }
        public Builder rulesMatched(List<String> rulesMatched) { this.rulesMatched = rulesMatched; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }

        public NegotiationReport build() {
            return new NegotiationReport(dependencyType, decision, confidence, reason, evidence, rulesMatched, warnings);
        }
    }
}
