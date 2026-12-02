package com.autopilot.service.deployment.production.report;

import com.autopilot.service.deployment.production.model.ConfigurationSource;

/**
 * A single production readiness finding.
 *
 * <p>Reports the capability under inspection, the current resolved value,
 * the expected production value, and actionable remediation.
 * Framework-specific information appears only in the source field
 * (for user-facing diagnostic purposes), never in the validation logic.
 */
public final class ProductionFinding {

    public enum Severity { ERROR, WARNING, INFO }

    private final Severity severity;
    private final String capability;           // "host_validation", "database", "reverse_proxy", etc.
    private final String problem;
    private final String currentResolvedValue;
    private final String expectedProductionValue;
    private final String suggestedFix;
    private final ConfigurationSource source;
    private final String documentation;

    public ProductionFinding(
            Severity severity,
            String capability,
            String problem,
            String currentResolvedValue,
            String expectedProductionValue,
            String suggestedFix,
            ConfigurationSource source,
            String documentation) {
        this.severity = severity;
        this.capability = capability;
        this.problem = problem;
        this.currentResolvedValue = currentResolvedValue;
        this.expectedProductionValue = expectedProductionValue;
        this.suggestedFix = suggestedFix;
        this.source = source;
        this.documentation = documentation;
    }

    public Severity getSeverity() { return severity; }
    public String getCapability() { return capability; }
    public String getProblem() { return problem; }
    public String getCurrentResolvedValue() { return currentResolvedValue; }
    public String getExpectedProductionValue() { return expectedProductionValue; }
    public String getSuggestedFix() { return suggestedFix; }
    public ConfigurationSource getSource() { return source; }
    public String getDocumentation() { return documentation; }

    @Override
    public String toString() {
        return "[" + severity + "] [" + capability + "] " + problem
                + " | Current: " + currentResolvedValue
                + " | Expected: " + expectedProductionValue
                + (source != null ? " | Source: " + source : "")
                + " | Fix: " + suggestedFix;
    }
}
