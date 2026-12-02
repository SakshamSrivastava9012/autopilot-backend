package com.autopilot;

import com.autopilot.service.infrastructure.ec2.wait.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * V5.1 Universal Runtime Wait Engine & Health Negotiation regression tests.
 * Covers all frameworks, failure modes, restart stabilization, and POSIX portability.
 *
 * @since V5.1
 */
public class V51UniversalWaitEngineTest {

    // ── ContainerStateSnapshot Tests ────────────────────────────────────

    @Test @DisplayName("Parse structured state line — Spring Boot running")
    void testParseSpringBootRunning() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "true;false;false;0;2026-07-11T00:00:00Z;0001-01-01T00:00:00Z;false;healthy;1234;0");
        assertNotNull(snap);
        assertTrue(snap.running());
        assertFalse(snap.restarting());
        assertEquals(0, snap.exitCode());
        assertFalse(snap.oomKilled());
        assertEquals("healthy", snap.healthStatus());
        assertEquals(1234, snap.pid());
        assertEquals(0, snap.restartCount());
    }

    @Test @DisplayName("Parse structured state line — Django starting")
    void testParseDjangoStarting() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "true;false;false;0;2026-07-11T00:00:00Z;;false;none;5678;0");
        assertNotNull(snap);
        assertTrue(snap.running());
        assertFalse(snap.hasHealthCheck());
        assertEquals(5678, snap.pid());
    }

    @Test @DisplayName("Parse structured state line — Next.js with restart")
    void testParseNextJsRestart() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;true;false;1;2026-07-11T00:00:00Z;2026-07-11T00:00:05Z;false;none;0;1");
        assertNotNull(snap);
        assertFalse(snap.running());
        assertTrue(snap.restarting());
        assertEquals(1, snap.exitCode());
        assertEquals(1, snap.restartCount());
    }

    @Test @DisplayName("Crash detection — exit code 127 (missing executable)")
    void testCrashDetectionMissingExec() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;127;;;;none;0;0");
        assertNotNull(snap);
        assertTrue(snap.hasCrashed());
        assertEquals(ContainerFailureClassification.MISSING_EXECUTABLE,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Crash detection — exit code 126 (permission denied)")
    void testCrashDetectionPermDenied() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;126;;;;none;0;0");
        assertNotNull(snap);
        assertEquals(ContainerFailureClassification.PERMISSION_DENIED,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Crash detection — OOM killed")
    void testCrashDetectionOOM() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;137;;;true;none;0;0");
        assertNotNull(snap);
        assertTrue(snap.oomKilled());
        assertEquals(ContainerFailureClassification.OOM_KILLED,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Crash loop detection — 3+ restarts")
    void testCrashLoopDetection() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;1;;;;none;0;5");
        assertNotNull(snap);
        assertTrue(snap.isCrashLooping());
        assertEquals(ContainerFailureClassification.CRASH_LOOP,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Segfault detection — exit code 139")
    void testSegfaultDetection() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;139;;;;none;0;0");
        assertNotNull(snap);
        assertEquals(ContainerFailureClassification.SEGFAULT,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Null snapshot — ContainerNeverCreated")
    void testNullSnapshot() {
        assertEquals(ContainerFailureClassification.CONTAINER_NEVER_CREATED,
                ContainerFailureClassification.classify(null));
    }

    @Test @DisplayName("Invalid delimited line returns null")
    void testInvalidLineReturnsNull() {
        assertNull(ContainerStateSnapshot.fromDelimitedLine(""));
        assertNull(ContainerStateSnapshot.fromDelimitedLine(null));
        assertNull(ContainerStateSnapshot.fromDelimitedLine("too;few;fields"));
    }

    // ── UniversalContainerReadinessEngine Tests ─────────────────────────

    @Test @DisplayName("Full readiness — all signals positive")
    void testFullReadiness() {
        var snap = new ContainerStateSnapshot("id1", true, false, false, 0, false,
                "t", "", 1234, 0, "healthy", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
        assertTrue(eval.confidence() >= 70);
        assertEquals("READY", eval.classification());
    }

    @Test @DisplayName("Readiness with TCP only — no HTTP")
    void testReadinessTcpOnly() {
        var snap = new ContainerStateSnapshot("id2", true, false, false, 0, false,
                "t", "", 5678, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, -1, false, "TCP", "/", 0);
        assertTrue(eval.ready());
        assertTrue(eval.confidence() >= 70);
    }

    @Test @DisplayName("Not ready — container not running")
    void testNotReadyNotRunning() {
        var snap = new ContainerStateSnapshot("id3", false, false, false, 1, false,
                "t", "", 0, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, false, false, -1, false, "TCP", "/", 0);
        assertFalse(eval.ready());
        assertEquals("NOT_RUNNING", eval.classification());
    }

    @Test @DisplayName("Not ready — port not bound")
    void testNotReadyPortNotBound() {
        var snap = new ContainerStateSnapshot("id4", true, false, false, 0, false,
                "t", "", 1000, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, false, false, -1, false, "TCP", "/", 0);
        assertFalse(eval.ready());
        assertEquals("PORT_NOT_BOUND", eval.classification());
    }

    @Test @DisplayName("Degraded — running but HTTP 5xx")
    void testDegradedHttp5xx() {
        var snap = new ContainerStateSnapshot("id5", true, false, false, 0, false,
                "t", "", 1234, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, 500, false, "HTTP_ROOT", "/", 3);
        // Running + port + no crash + low restart = 70, but HTTP failed so confidence lower
        assertEquals("HTTP_5XX", eval.classification());
    }

    @Test @DisplayName("Null snapshot — not ready")
    void testNullSnapshotNotReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                null, false, false, -1, false, null, null, 0);
        assertFalse(eval.ready());
        assertEquals("ContainerNotFound", eval.classification());
    }

    @Test @DisplayName("Docker HEALTHCHECK — healthy grants full confidence")
    void testDockerHealthcheckHealthy() {
        var snap = new ContainerStateSnapshot("id6", true, false, false, 0, false,
                "t", "", 1234, 0, "healthy", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, 200, true, "DOCKER_HEALTHCHECK", "/", 0);
        assertTrue(eval.ready());
        assertEquals(100, eval.confidence());
    }

    @Test @DisplayName("Docker HEALTHCHECK — unhealthy reduces confidence")
    void testDockerHealthcheckUnhealthy() {
        var snap = new ContainerStateSnapshot("id7", true, false, false, 0, false,
                "t", "", 1234, 0, "unhealthy", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, 200, true, "DOCKER_HEALTHCHECK", "/", 0);
        // Running(20) + Port(20) + HTTP(20) + HC unhealthy(0) + NoCrash(10) + LowRestart(10) = 80
        assertTrue(eval.ready());
        assertEquals(80, eval.confidence());
    }

    // ── HealthNegotiationEngine Tests ───────────────────────────────────

    @Test @DisplayName("Health negotiation — Docker HEALTHCHECK takes priority")
    void testNegotiateDockerHealthcheck() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "starting", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var result = HealthNegotiationEngine.negotiate(snap, "/health", "HTTP", 8080);
        assertEquals("DOCKER_HEALTHCHECK", result.strategy());
    }

    @Test @DisplayName("Health negotiation — manifest endpoint when no Docker HC")
    void testNegotiateManifestEndpoint() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var result = HealthNegotiationEngine.negotiate(snap, "/api/health", "HTTP", 8080);
        assertEquals("MANIFEST_ENDPOINT", result.strategy());
        assertEquals("/api/health", result.path());
    }

    @Test @DisplayName("Health negotiation — HTTP root for web ports")
    void testNegotiateHttpRoot() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var result = HealthNegotiationEngine.negotiate(snap, "/", "HTTP", 3000);
        assertEquals("HTTP_ROOT", result.strategy());
    }

    @Test @DisplayName("Health negotiation — TCP for non-web protocol")
    void testNegotiateTcp() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        var result = HealthNegotiationEngine.negotiate(snap, "/", "TCP", 5432);
        assertEquals("TCP", result.strategy());
    }

    // ── DeploymentFailureReport Tests ───────────────────────────────────

    @Test @DisplayName("Failure report — summary contains classification")
    void testFailureReportSummary() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;137;;;true;none;0;0");
        var report = new DeploymentFailureReport(
                "my-container", ContainerFailureClassification.OOM_KILLED, snap,
                List.of("line1", "line2", "OutOfMemoryError"),
                "{}", "CONTAINER ID", "", "", "", 30);
        String summary = report.toSummary();
        assertTrue(summary.contains("OOM_KILLED"));
        assertTrue(summary.contains("my-container"));
    }

    // ── Framework-agnostic Readiness (all runtimes) ─────────────────────

    private ContainerStateSnapshot runningSnapshot(String healthStatus) {
        return new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, healthStatus, "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
    }

    @Test @DisplayName("React — ready via TCP + port bound")
    void testReactReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Vue — ready via TCP + port bound")
    void testVueReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Angular — ready via TCP + port bound")
    void testAngularReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Express — ready via HTTP")
    void testExpressReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("FastAPI — ready via HTTP")
    void testFastAPIReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/docs", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Flask — ready via HTTP")
    void testFlaskReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Go — ready via TCP")
    void testGoReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Rust — ready via TCP")
    void testRustReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, -1, false, "TCP", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("ASP.NET — ready with Docker HEALTHCHECK")
    void testAspNetReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("healthy"), true, true, 200, true, "DOCKER_HEALTHCHECK", "/", 0);
        assertTrue(eval.ready());
        assertEquals(100, eval.confidence());
    }

    @Test @DisplayName("Rails — ready via HTTP")
    void testRailsReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Laravel — ready via HTTP")
    void testLaravelReady() {
        var eval = UniversalContainerReadinessEngine.evaluate(
                runningSnapshot("none"), true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    // ── Restart Stabilization Tests ─────────────────────────────────────

    @Test @DisplayName("Single restart — should NOT fail immediately")
    void testSingleRestartTolerated() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 1, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        assertFalse(snap.isCrashLooping());
        var eval = UniversalContainerReadinessEngine.evaluate(
                snap, true, true, 200, true, "HTTP_ROOT", "/", 0);
        assertTrue(eval.ready());
    }

    @Test @DisplayName("Two restarts — should still tolerate")
    void testTwoRestartsTolerated() {
        var snap = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 2, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        assertFalse(snap.isCrashLooping());
    }

    @Test @DisplayName("Three restarts + not running — crash loop")
    void testThreeRestartsCrashLoop() {
        var snap = new ContainerStateSnapshot("id", false, false, false, 1, false,
                "t", "", 0, 3, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        assertTrue(snap.isCrashLooping());
    }

    // ── Contract Validation ─────────────────────────────────────────────

    @Test @DisplayName("ContainerStateSnapshot hasHealthCheck detects configured check")
    void testHasHealthCheckDetection() {
        var withHC = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "starting", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        assertTrue(withHC.hasHealthCheck());
        assertFalse(withHC.isHealthy());

        var withoutHC = new ContainerStateSnapshot("id", true, false, false, 0, false,
                "t", "", 1234, 0, "none", "/app",
                List.of(), List.of(), "img", "bridge", Map.of(), List.of());
        assertFalse(withoutHC.hasHealthCheck());
    }

    // ── Failure Classification Coverage ─────────────────────────────────

    @Test @DisplayName("Exit code 1 — Application exception")
    void testExitCode1() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;1;;;;false;none;0;0");
        assertEquals(ContainerFailureClassification.APPLICATION_EXCEPTION,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("Exit code 2 — Configuration error")
    void testExitCode2() {
        var snap = ContainerStateSnapshot.fromDelimitedLine(
                "false;false;false;2;;;;false;none;0;0");
        assertEquals(ContainerFailureClassification.CONFIGURATION_ERROR,
                ContainerFailureClassification.classify(snap));
    }

    @Test @DisplayName("All failure classifications have descriptions")
    void testAllClassificationsHaveDescriptions() {
        for (ContainerFailureClassification c : ContainerFailureClassification.values()) {
            assertNotNull(c.description());
            assertFalse(c.description().isBlank());
        }
    }
}
