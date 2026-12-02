package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aggregated result from the Container Self-Verification Engine.
 * Contains the overall pass/fail verdict, a populated RuntimeExecutionContract,
 * and the full audit trail of verification checks.
 *
 * @since V5.10 — Universal Runtime Contract Verification
 */
public class ContainerVerificationReport {

    public enum Verdict { PASSED, FAILED, DEGRADED }

    private final Verdict verdict;
    private final RuntimeExecutionContract contract;
    private final ContainerInspectionResult inspectionResult;
    private final List<CheckResult> checks;
    private final long verificationDurationMs;

    public ContainerVerificationReport(Verdict verdict,
                                        RuntimeExecutionContract contract,
                                        ContainerInspectionResult inspectionResult,
                                        List<CheckResult> checks,
                                        long verificationDurationMs) {
        this.verdict = verdict;
        this.contract = contract;
        this.inspectionResult = inspectionResult;
        this.checks = checks != null ? Collections.unmodifiableList(new ArrayList<>(checks)) : Collections.emptyList();
        this.verificationDurationMs = verificationDurationMs;
    }

    public Verdict getVerdict() { return verdict; }
    public RuntimeExecutionContract getContract() { return contract; }
    public ContainerInspectionResult getInspectionResult() { return inspectionResult; }
    public List<CheckResult> getChecks() { return checks; }
    public long getVerificationDurationMs() { return verificationDurationMs; }

    public boolean isPassed() { return verdict == Verdict.PASSED || verdict == Verdict.DEGRADED; }
    public boolean isFailed() { return verdict == Verdict.FAILED; }

    public List<String> getFailedCheckNames() {
        List<String> failed = new ArrayList<>();
        for (CheckResult c : checks) {
            if (!c.passed()) failed.add(c.name());
        }
        return Collections.unmodifiableList(failed);
    }

    /**
     * Single verification check result (executable discovery, file existence, smoke test, etc.).
     */
    public record CheckResult(String name, boolean passed, String detail) {
        public static CheckResult pass(String name, String detail) {
            return new CheckResult(name, true, detail);
        }
        public static CheckResult fail(String name, String detail) {
            return new CheckResult(name, false, detail);
        }
    }

    public String toSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("📋 Container Self-Verification Report\n");
        sb.append("   Verdict: ").append(verdict).append("\n");
        sb.append("   Duration: ").append(verificationDurationMs).append("ms\n");
        sb.append("   Checks: ").append(checks.size()).append("\n");
        for (CheckResult c : checks) {
            sb.append("   ").append(c.passed() ? "✅" : "❌").append(" ").append(c.name());
            if (c.detail() != null && !c.detail().isBlank()) {
                sb.append(" — ").append(c.detail());
            }
            sb.append("\n");
        }
        if (contract != null) {
            sb.append("   Resolved Executable: ").append(contract.getResolvedExecutable()).append("\n");
            sb.append("   Working Directory: ").append(contract.getWorkingDirectory()).append("\n");
            sb.append("   Framework: ").append(contract.getFramework()).append("\n");
        }
        return sb.toString();
    }
}
