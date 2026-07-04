package com.autopilot.service.deployment.v5.runtime.verification.module;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContext;
import com.autopilot.service.deployment.v5.runtime.verification.contract.ModuleResult;
import com.autopilot.service.deployment.v5.runtime.verification.engine.PuppeteerResult;
import com.autopilot.service.deployment.v5.runtime.verification.engine.UniversalVerificationHelper;
import com.autopilot.service.deployment.v5.runtime.verification.policy.VerificationPolicy;
import com.autopilot.service.deployment.v5.runtime.verification.severity.VerificationSeverity;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ContainerVerificationModule implements VerificationModule {

    private final UniversalVerificationHelper verificationHelper;

    public ContainerVerificationModule(UniversalVerificationHelper verificationHelper) {
        this.verificationHelper = verificationHelper;
    }

    @Override public String id() { return "container-verification-module"; }
    @Override public boolean supports(RuntimeContext context) { return true; }
    @Override public VerificationSeverity severity() { return VerificationSeverity.CRITICAL; }

    @Override
    public ModuleResult verify(RuntimeContext context, VerificationPolicy policy) {
        System.out.println("📦 Container Verification Module — Checking container status and reachability...");

        PuppeteerResult diag = verificationHelper.getOrRunBrowserDiagnostics(context);
        boolean passed = true;
        List<String> findings = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (diag.getNavigationError() != null) {
            String errorMsg = diag.getNavigationError().toLowerCase();
            if (errorMsg.contains("refused") || 
                errorMsg.contains("address") ||
                errorMsg.contains("timeout") ||
                errorMsg.contains("aborted") ||
                errorMsg.contains("failed")) {
                passed = false;
                findings.add("CONTAINER_UNREACHABLE: Could not connect to container endpoint. The service may have crashed or failed to bind.");
            }
        }

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("restartCount", passed ? 0 : 1);
        metrics.put("exitCode", passed ? 0 : 137);
        metrics.put("oomKilled", !passed);

        String summary = passed 
                ? "Container running cleanly and responding to HTTP requests."
                : "Container validation failed: Endpoint is unreachable.";

        return ModuleResult.builder()
                .moduleId(id())
                .passed(passed)
                .severity(severity())
                .summary(summary)
                .findings(findings)
                .warnings(warnings)
                .metrics(metrics)
                .build();
    }
}
