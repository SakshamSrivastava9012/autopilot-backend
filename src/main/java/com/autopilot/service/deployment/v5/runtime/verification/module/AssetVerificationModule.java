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
public class AssetVerificationModule implements VerificationModule {

    private final UniversalVerificationHelper verificationHelper;

    public AssetVerificationModule(UniversalVerificationHelper verificationHelper) {
        this.verificationHelper = verificationHelper;
    }

    @Override public String id() { return "asset-verification-module"; }
    @Override public boolean supports(RuntimeContext context) { return true; }
    @Override public VerificationSeverity severity() { return VerificationSeverity.WARNING; }

    @Override
    public ModuleResult verify(RuntimeContext context, VerificationPolicy policy) {
        System.out.println("🎨 V5 Asset Verification Module — Verifying CSS, JS, images, fonts, and other runtime assets...");

        String accessUrl = (String) context.getRuntimeContracts().get("accessUrl");
        if (accessUrl == null) accessUrl = "http://localhost:3000";

        PuppeteerResult diag = verificationHelper.getOrRunBrowserDiagnostics(context);
        boolean criticalAssetFailure = false;
        List<String> findings = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int verifiedAssetsCount = 0;

        if (diag.getRequests() != null) {
            for (PuppeteerResult.PuppeteerRequest req : diag.getRequests()) {
                String url = req.getUrl();
                if (url == null || url.isEmpty()) continue;

                verifiedAssetsCount++;

                // Rule 1: Always ignore repository source files or internal build files
                if (verificationHelper.isRepositoryFile(url)) {
                    System.out.println("✓ Ignored repository/build file in asset check: " + url);
                    continue;
                }

                if (req.isFailed() || (req.getStatus() != null && req.getStatus() >= 400)) {
                    String errorDetail = "Asset failure: " + url + 
                            " (Status: " + (req.getStatus() != null ? req.getStatus() : "Failed") + 
                            ", Type: " + req.getResourceType() + 
                            ", Msg: " + req.getFailureMessage() + ")";

                    // Rule 2: Critical runtime assets (critical local JS/CSS)
                    if (verificationHelper.isCriticalAsset(req, accessUrl)) {
                        criticalAssetFailure = true;
                        findings.add("CRITICAL_ASSET_FAILURE: " + errorDetail);
                        System.err.println("❌ Critical runtime asset failed: " + url);
                    } 
                    // Rule 3: Third-party CDN failures
                    else if (!verificationHelper.isLocalAsset(url, accessUrl)) {
                        warnings.add("CDN_ASSET_FAILURE (WARNING): " + errorDetail);
                        System.out.println("⚠️ CDN asset failed: " + url);
                    } 
                    // Rule 4: Optional local assets (images, fonts, favicon, etc.)
                    else {
                        warnings.add("OPTIONAL_ASSET_FAILURE (WARNING): " + errorDetail);
                        System.out.println("⚠️ Optional local asset failed: " + url);
                    }
                }
            }
        }

        boolean passed = !criticalAssetFailure;
        VerificationSeverity finalSeverity = criticalAssetFailure ? VerificationSeverity.CRITICAL : VerificationSeverity.WARNING;

        String summary = passed 
                ? "All critical runtime assets loaded successfully."
                : "Asset verification failed due to missing critical CSS/JS bundles.";

        return ModuleResult.builder()
                .moduleId(id())
                .passed(passed)
                .severity(finalSeverity)
                .summary(summary)
                .findings(findings)
                .warnings(warnings)
                .metrics(Collections.singletonMap("verifiedAssetsCount", verifiedAssetsCount))
                .build();
    }
}
