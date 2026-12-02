package com.autopilot.service.deployment.production.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated production readiness report containing all findings from
 * all capability validators.
 */
public final class ProductionReadinessReport {
    private final List<ProductionFinding> findings = new ArrayList<>();

    public void addFinding(ProductionFinding finding) {
        findings.add(finding);
    }

    public void addAll(ProductionReadinessReport other) {
        if (other != null && other.findings != null) {
            findings.addAll(other.findings);
        }
    }

    public List<ProductionFinding> getFindings() {
        return Collections.unmodifiableList(findings);
    }

    public boolean hasErrors() {
        return findings.stream().anyMatch(f -> f.getSeverity() == ProductionFinding.Severity.ERROR);
    }

    public boolean hasWarnings() {
        return findings.stream().anyMatch(f -> f.getSeverity() == ProductionFinding.Severity.WARNING);
    }

    public long errorCount() {
        return findings.stream().filter(f -> f.getSeverity() == ProductionFinding.Severity.ERROR).count();
    }

    public long warningCount() {
        return findings.stream().filter(f -> f.getSeverity() == ProductionFinding.Severity.WARNING).count();
    }
}
