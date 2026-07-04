package com.autopilot;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContext;
import com.autopilot.service.deployment.v5.runtime.verification.contract.ModuleResult;
import com.autopilot.service.deployment.v5.runtime.verification.engine.PuppeteerResult;
import com.autopilot.service.deployment.v5.runtime.verification.engine.UniversalVerificationHelper;
import com.autopilot.service.deployment.v5.runtime.verification.module.AssetVerificationModule;
import com.autopilot.service.deployment.v5.runtime.verification.module.BrowserVerificationModule;
import com.autopilot.service.deployment.v5.runtime.verification.module.ContainerVerificationModule;
import com.autopilot.service.deployment.v5.runtime.verification.policy.VerificationPolicyEngine;
import com.autopilot.service.deployment.v5.runtime.verification.quality.DeploymentQualityEngine;
import com.autopilot.service.deployment.v5.runtime.verification.report.VerificationReports;
import com.autopilot.service.deployment.v5.runtime.verification.severity.VerificationSeverity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Deployrix V5.8 — V5 Verification Engine Integration Regression Suite")
public class V58UniversalVerificationEngineTest {

    private UniversalVerificationHelper verificationHelper;
    private BrowserVerificationModule browserModule;
    private AssetVerificationModule assetModule;
    private ContainerVerificationModule containerModule;
    private DeploymentQualityEngine qualityEngine;
    private VerificationPolicyEngine policyEngine;

    @BeforeEach
    void setUp() {
        verificationHelper = mock(UniversalVerificationHelper.class);
        browserModule = new BrowserVerificationModule(verificationHelper);
        assetModule = new AssetVerificationModule(verificationHelper);
        containerModule = new ContainerVerificationModule(verificationHelper);
        qualityEngine = new DeploymentQualityEngine();
        policyEngine = new VerificationPolicyEngine();

        // Stub standard behavior of helper
        when(verificationHelper.isRepositoryFile(anyString())).thenAnswer(inv -> {
            String url = inv.getArgument(0);
            return url.contains("package.json") || url.contains("tsconfig.json") || url.contains(".next/");
        });
        when(verificationHelper.isLocalAsset(anyString(), anyString())).thenAnswer(inv -> {
            String url = inv.getArgument(0);
            String access = inv.getArgument(1);
            return url.contains("15.206.169.10") || url.startsWith("/");
        });
        when(verificationHelper.isCriticalAsset(any(PuppeteerResult.PuppeteerRequest.class), anyString())).thenAnswer(inv -> {
            PuppeteerResult.PuppeteerRequest req = inv.getArgument(0);
            String access = inv.getArgument(1);
            String type = req.getResourceType();
            if (type == null) return false;
            boolean isCssOrJs = "script".equalsIgnoreCase(type) || "stylesheet".equalsIgnoreCase(type);
            if (!isCssOrJs) return false;
            if (req.getUrl().contains("package.json") || req.getUrl().contains("tsconfig.json")) return false;
            return req.getUrl().contains("15.206.169.10") || req.getUrl().startsWith("/");
        });
    }

    private RuntimeContext createMockContext(PuppeteerResult result) {
        RuntimeContext context = mock(RuntimeContext.class);
        Map<String, Object> contracts = new HashMap<>();
        contracts.put("accessUrl", "http://15.206.169.10/app-4a767588");
        contracts.put("publicIp", "15.206.169.10");
        when(context.getRuntimeContracts()).thenReturn(contracts);
        when(context.getResolvedObject("PUPPETEER_VERIFICATION_RESULT")).thenReturn(result);
        when(verificationHelper.getOrRunBrowserDiagnostics(context)).thenReturn(result);
        return context;
    }

    @Test
    @DisplayName("Scenario 1: Repository files (package.json, tsconfig.json) returning 404 DO NOT fail deployment")
    void testRepositoryFiles404DoNotFail() {
        PuppeteerResult result = new PuppeteerResult();
        result.setPageStatus(200);
        
        List<PuppeteerResult.PuppeteerRequest> reqs = new ArrayList<>();
        // Simulate browser loading or crawling tsconfig.json and getting 404
        PuppeteerResult.PuppeteerRequest req1 = new PuppeteerResult.PuppeteerRequest();
        req1.setUrl("http://15.206.169.10/app-4a767588/tsconfig.json");
        req1.setResourceType("fetch");
        req1.setFailed(true);
        req1.setStatus(404);
        reqs.add(req1);
        
        PuppeteerResult.PuppeteerRequest req2 = new PuppeteerResult.PuppeteerRequest();
        req2.setUrl("http://15.206.169.10/app-4a767588/package.json");
        req2.setResourceType("fetch");
        req2.setFailed(true);
        req2.setStatus(404);
        reqs.add(req2);
        
        result.setRequests(reqs);
        result.setConsoleErrors(new ArrayList<>());

        RuntimeContext context = createMockContext(result);

        // Run modules
        ModuleResult browserRes = browserModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult assetRes = assetModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult containerRes = containerModule.verify(context, policyEngine.getActivePolicy());

        // Evaluate overall quality
        VerificationReports.DeploymentQualityReport report = qualityEngine.evaluateQuality(
                "dep-test", List.of(browserRes, assetRes, containerRes)
        );

        assertTrue(browserRes.isPassed());
        assertTrue(assetRes.isPassed());
        assertTrue(containerRes.isPassed());
        assertTrue(report.isSuccessful(), "Deployment should succeed since repository file failures are IGNORED");
    }

    @Test
    @DisplayName("Scenario 2: Third-party CDN failures become warnings and DO NOT fail deployment")
    void testThirdPartyCdnFailuresBecomeWarnings() {
        PuppeteerResult result = new PuppeteerResult();
        result.setPageStatus(200);

        List<PuppeteerResult.PuppeteerRequest> reqs = new ArrayList<>();
        // Simulate a third-party CDN image failure
        PuppeteerResult.PuppeteerRequest cdnReq = new PuppeteerResult.PuppeteerRequest();
        cdnReq.setUrl("https://images.unsplash.com/photo-1558494947-860d53281829?w=1200");
        cdnReq.setResourceType("image");
        cdnReq.setFailed(true);
        cdnReq.setStatus(404);
        reqs.add(cdnReq);

        result.setRequests(reqs);
        result.setConsoleErrors(new ArrayList<>());

        RuntimeContext context = createMockContext(result);

        ModuleResult browserRes = browserModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult assetRes = assetModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult containerRes = containerModule.verify(context, policyEngine.getActivePolicy());

        VerificationReports.DeploymentQualityReport report = qualityEngine.evaluateQuality(
                "dep-test", List.of(browserRes, assetRes, containerRes)
        );

        assertTrue(browserRes.isPassed());
        assertTrue(assetRes.isPassed(), "Asset module should pass (non-critical CDN failure)");
        assertEquals(VerificationSeverity.WARNING, assetRes.getSeverity(), "Asset module severity should be WARNING");
        assertTrue(containerRes.isPassed());
        assertTrue(report.isSuccessful(), "Deployment should pass with CDN failures mapped to warning level");
    }

    @Test
    @DisplayName("Scenario 3: Working website always passes verification")
    void testWorkingWebsitePasses() {
        PuppeteerResult result = new PuppeteerResult();
        result.setPageStatus(200);

        List<PuppeteerResult.PuppeteerRequest> reqs = new ArrayList<>();
        // Successful local stylesheet
        PuppeteerResult.PuppeteerRequest cssReq = new PuppeteerResult.PuppeteerRequest();
        cssReq.setUrl("http://15.206.169.10/app-4a767588/global.css");
        cssReq.setResourceType("stylesheet");
        cssReq.setFailed(false);
        cssReq.setStatus(200);
        reqs.add(cssReq);

        // Successful local script
        PuppeteerResult.PuppeteerRequest jsReq = new PuppeteerResult.PuppeteerRequest();
        jsReq.setUrl("http://15.206.169.10/app-4a767588/main.js");
        jsReq.setResourceType("script");
        jsReq.setFailed(false);
        jsReq.setStatus(200);
        reqs.add(jsReq);

        result.setRequests(reqs);
        result.setConsoleErrors(new ArrayList<>());

        RuntimeContext context = createMockContext(result);

        ModuleResult browserRes = browserModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult assetRes = assetModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult containerRes = containerModule.verify(context, policyEngine.getActivePolicy());

        VerificationReports.DeploymentQualityReport report = qualityEngine.evaluateQuality(
                "dep-test", List.of(browserRes, assetRes, containerRes)
        );

        assertTrue(browserRes.isPassed());
        assertTrue(assetRes.isPassed());
        assertTrue(containerRes.isPassed());
        assertTrue(report.isSuccessful());
        assertEquals(100, report.getQualityScore());
    }

    @Test
    @DisplayName("Scenario 4: Broken JS bundles fail verification")
    void testBrokenJsBundleFails() {
        PuppeteerResult result = new PuppeteerResult();
        result.setPageStatus(200);

        List<PuppeteerResult.PuppeteerRequest> reqs = new ArrayList<>();
        // Local critical JavaScript bundle returns 404
        PuppeteerResult.PuppeteerRequest jsReq = new PuppeteerResult.PuppeteerRequest();
        jsReq.setUrl("http://15.206.169.10/app-4a767588/main-bundle.js");
        jsReq.setResourceType("script");
        jsReq.setFailed(true);
        jsReq.setStatus(404);
        reqs.add(jsReq);

        result.setRequests(reqs);
        result.setConsoleErrors(new ArrayList<>());

        RuntimeContext context = createMockContext(result);

        ModuleResult browserRes = browserModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult assetRes = assetModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult containerRes = containerModule.verify(context, policyEngine.getActivePolicy());

        VerificationReports.DeploymentQualityReport report = qualityEngine.evaluateQuality(
                "dep-test", List.of(browserRes, assetRes, containerRes)
        );

        assertFalse(assetRes.isPassed(), "Asset module should fail due to critical JS bundle failure");
        assertEquals(VerificationSeverity.CRITICAL, assetRes.getSeverity());
        assertFalse(report.isSuccessful(), "Deployment should fail on critical local bundle failure");
    }

    @Test
    @DisplayName("Scenario 5: Container unreachable or crashed fails verification")
    void testContainerCrashedFails() {
        PuppeteerResult result = new PuppeteerResult();
        result.setNavigationError("net::ERR_CONNECTION_REFUSED");
        result.setRequests(new ArrayList<>());
        result.setConsoleErrors(new ArrayList<>());

        RuntimeContext context = createMockContext(result);

        ModuleResult browserRes = browserModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult assetRes = assetModule.verify(context, policyEngine.getActivePolicy());
        ModuleResult containerRes = containerModule.verify(context, policyEngine.getActivePolicy());

        VerificationReports.DeploymentQualityReport report = qualityEngine.evaluateQuality(
                "dep-test", List.of(browserRes, assetRes, containerRes)
        );

        assertFalse(browserRes.isPassed());
        assertFalse(containerRes.isPassed(), "Container module should fail when the server is unreachable");
        assertFalse(report.isSuccessful(), "Deployment should fail when container connection is refused");
    }
}
