package com.autopilot.service.deployment.v5.runtime.verification.report;

import com.autopilot.service.deployment.v5.runtime.verification.contract.ModuleResult;
import java.util.List;

/**
 * Dashboard-ready verification reports.
 *
 * @since V5.4 — ADR-012
 */
public class VerificationReports {

    public static class DeploymentQualityReport {
        private final String deploymentId;
        private final int qualityScore;
        private final boolean successful;
        private final List<String> criticalFailures;
        private final List<String> warnings;
        private final List<String> recommendations;
        private final List<ModuleResult> moduleResults;

        public DeploymentQualityReport(String deploymentId, int qualityScore, boolean successful,
                                      List<String> criticalFailures, List<String> warnings,
                                      List<String> recommendations, List<ModuleResult> moduleResults) {
            this.deploymentId = deploymentId;
            this.qualityScore = qualityScore;
            this.successful = successful;
            this.criticalFailures = criticalFailures;
            this.warnings = warnings;
            this.recommendations = recommendations;
            this.moduleResults = moduleResults;
        }

        public String getDeploymentId() { return deploymentId; }
        public int getQualityScore() { return qualityScore; }
        public boolean isSuccessful() { return successful; }
        public List<String> getCriticalFailures() { return criticalFailures; }
        public List<String> getWarnings() { return warnings; }
        public List<String> getRecommendations() { return recommendations; }
        public List<ModuleResult> getModuleResults() { return moduleResults; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String deploymentId;
            private int qualityScore;
            private boolean successful;
            private List<String> criticalFailures;
            private List<String> warnings;
            private List<String> recommendations;
            private List<ModuleResult> moduleResults;

            public Builder deploymentId(String deploymentId) { this.deploymentId = deploymentId; return this; }
            public Builder qualityScore(int qualityScore) { this.qualityScore = qualityScore; return this; }
            public Builder successful(boolean successful) { this.successful = successful; return this; }
            public Builder criticalFailures(List<String> criticalFailures) { this.criticalFailures = criticalFailures; return this; }
            public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
            public Builder recommendations(List<String> recommendations) { this.recommendations = recommendations; return this; }
            public Builder moduleResults(List<ModuleResult> moduleResults) { this.moduleResults = moduleResults; return this; }

            public DeploymentQualityReport build() {
                return new DeploymentQualityReport(deploymentId, qualityScore, successful, criticalFailures, warnings, recommendations, moduleResults);
            }
        }
    }

    public static class CapabilityReport {
        private final String moduleId;
        private final boolean passed;
        private final String severity;
        private final String summary;

        public CapabilityReport(String moduleId, boolean passed, String severity, String summary) {
            this.moduleId = moduleId;
            this.passed = passed;
            this.severity = severity;
            this.summary = summary;
        }

        public String getModuleId() { return moduleId; }
        public boolean isPassed() { return passed; }
        public String getSeverity() { return severity; }
        public String getSummary() { return summary; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String moduleId;
            private boolean passed;
            private String severity;
            private String summary;

            public Builder moduleId(String moduleId) { this.moduleId = moduleId; return this; }
            public Builder passed(boolean passed) { this.passed = passed; return this; }
            public Builder severity(String severity) { this.severity = severity; return this; }
            public Builder summary(String summary) { this.summary = summary; return this; }

            public CapabilityReport build() {
                return new CapabilityReport(moduleId, passed, severity, summary);
            }
        }
    }
}
