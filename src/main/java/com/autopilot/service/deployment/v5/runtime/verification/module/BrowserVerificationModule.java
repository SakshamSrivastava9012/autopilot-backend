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
public class BrowserVerificationModule implements VerificationModule {

    private final UniversalVerificationHelper verificationHelper;

    public BrowserVerificationModule(UniversalVerificationHelper verificationHelper) {
        this.verificationHelper = verificationHelper;
    }

    @Override public String id() { return "browser-verification-module"; }
    @Override public boolean supports(RuntimeContext context) { return true; }
    @Override public VerificationSeverity severity() { return VerificationSeverity.CRITICAL; }

    @Override
    public ModuleResult verify(RuntimeContext context, VerificationPolicy policy) {
        System.out.println("🌐 V5 Browser Verification Module — Verifying page load, main status, and console/JS runtime errors...");

        String accessUrl = (String) context.getRuntimeContracts().get("accessUrl");
        if (accessUrl == null) accessUrl = "http://localhost:3000";

        PuppeteerResult diag = verificationHelper.getOrRunBrowserDiagnostics(context);
        boolean passed = true;
        List<String> findings = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // 1. Navigation and reachability check
        if (diag.getNavigationError() != null) {
            passed = false;
            findings.add("NAVIGATION_ERROR: " + diag.getNavigationError());
        }

        // 2. HTTP status check of the main page
        if (diag.getPageStatus() != null) {
            int status = diag.getPageStatus();
            if (status >= 500) {
                passed = false;
                findings.add("HTTP_ERROR: Main document returned status " + status);
            } else if (status >= 400 && status != 401 && status != 403) {
                // If it is 404 but we have a SPA, maybe it is acceptable or warning?
                // Typically a 404 on the main page URL is a failure.
                passed = false;
                findings.add("HTTP_ERROR: Main document returned status " + status);
            }
        }

        // 3. Fatal JS exceptions/console errors check
        if (diag.getConsoleErrors() != null) {
            for (PuppeteerResult.PuppeteerConsoleError err : diag.getConsoleErrors()) {
                String msg = err.getMessage();
                if (msg == null) msg = "";

                boolean isFatal = false;

                // Check if it is a true exception or fatal crash
                if ("JS_EXCEPTION".equalsIgnoreCase(err.getType())) {
                    isFatal = true;
                } else if (msg.contains("ReferenceError") || msg.contains("SyntaxError") ||
                           msg.contains("TypeError") || msg.contains("hydration failed") ||
                           msg.contains("Minified React error")) {
                    isFatal = true;
                }

                if (isFatal) {
                    passed = false;
                    findings.add("FATAL_CONSOLE_ERROR: [" + err.getType() + "] " + msg);
                } else {
                    warnings.add("CONSOLE_WARNING: [" + err.getType() + "] " + msg);
                }
            }
        }

        if (!findings.isEmpty()) {
            System.err.println("❌ BrowserVerificationModule findings: " + findings);
        }
        if (!warnings.isEmpty()) {
            System.out.println("⚠️ BrowserVerificationModule warnings: " + warnings);
        }

        String summary = passed
                ? "Browser DOM loaded and verified successfully without fatal runtime exceptions."
                : "Browser verification failed due to fatal page errors.";

        return ModuleResult.builder()
                .moduleId(id())
                .passed(passed)
                .severity(severity())
                .summary(summary)
                .findings(findings)
                .warnings(warnings)
                .metrics(Collections.singletonMap("consoleErrorsCount", diag.getConsoleErrors() != null ? diag.getConsoleErrors().size() : 0))
                .build();
    }
}
