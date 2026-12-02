package com.autopilot.service.deployment.v5.runtime.compatibility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UniversalServerRenderedVerificationEngineTest {

    @Test
    void testVerificationReportStructure() {
        UniversalServerRenderedVerificationEngine engine = new UniversalServerRenderedVerificationEngine();
        RuntimeCompatibilityContract contract = RuntimeCompatibilityContract.builder()
                .deploymentId("test-123")
                .basePath("/app-123")
                .build();

        // Testing offline/unreachable address verification report generation
        UniversalServerRenderedVerificationEngine.VerificationReport report = engine.verifyDeployment("http://127.0.0.1:59999", "/app-123", contract);

        assertNotNull(report);
        assertFalse(report.isPassed());
        assertFalse(report.getIssues().isEmpty());
    }
}
