package com.autopilot;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.contract.*;
import com.autopilot.service.deployment.validation.DeploymentContractViolationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for the Universal Container Self-Verification Engine.
 * Validates that RuntimeExecutionContract is correctly populated and
 * that no deployment can proceed with an unverified executable.
 *
 * @since V5.10
 */
public class V510ContainerSelfVerificationTest {

    @Test
    void testRuntimeExecutionContractBuilder() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python3")
                .resolvedEntrypoint(List.of("python3"))
                .resolvedCmd(List.of("manage.py", "runserver", "0.0.0.0:8000"))
                .workingDirectory("/app")
                .startupType("ENTRYPOINT")
                .framework("django")
                .runtimeVersion("Python 3.12.4")
                .migrationCommand("python3 manage.py migrate --noinput")
                .healthCommand("python3 manage.py check")
                .exposedPorts(List.of(8000))
                .applicationRoot("/app")
                .validated(true)
                .build();

        assertEquals("python3", contract.getResolvedExecutable());
        assertEquals("/app", contract.getWorkingDirectory());
        assertEquals("django", contract.getFramework());
        assertEquals("ENTRYPOINT", contract.getStartupType());
        assertTrue(contract.isValidated());
        assertEquals(List.of(8000), contract.getExposedPorts());
        assertEquals("python3 manage.py migrate --noinput", contract.getMigrationCommand());
    }

    @Test
    void testContractDefaultsToValidated() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("node")
                .workingDirectory("/app")
                .framework("django")
                .build();

        assertTrue(contract.isValidated());
        assertNotNull(contract.getResolvedEntrypoint());
        assertNotNull(contract.getResolvedCmd());
        assertNotNull(contract.getExposedPorts());
    }

    @Test
    void testContainerInspectionResultEffectiveExecutable() {
        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "test-image:latest",
                List.of("python3"),
                List.of("manage.py", "runserver"),
                "/app",
                java.util.Map.of("8000/tcp", ""),
                List.of("PATH=/usr/local/bin:/usr/bin"),
                125_000_000L,
                "amd64", "linux"
        );

        assertEquals("python3", inspection.effectiveExecutable());
        assertTrue(inspection.hasStartupCommand());
        assertEquals("/app", inspection.getWorkingDir());
        assertEquals(125_000_000L, inspection.getImageSize());
    }

    @Test
    void testContainerInspectionResultNoEntrypoint() {
        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "test-image:latest",
                List.of(),
                List.of("node", "server.js"),
                "/app",
                java.util.Map.of(),
                List.of(),
                0L, "amd64", "linux"
        );

        assertEquals("node", inspection.effectiveExecutable());
        assertTrue(inspection.hasStartupCommand());
    }

    @Test
    void testContainerInspectionResultEmptyStartup() {
        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "test-image:latest", List.of(), List.of(), "/", java.util.Map.of(),
                List.of(), 0L, null, null
        );

        assertNull(inspection.effectiveExecutable());
        assertFalse(inspection.hasStartupCommand());
        assertEquals("unknown", inspection.getArchitecture());
        assertEquals("linux", inspection.getOs());
    }

    @Test
    void testVerificationReportCheckResults() {
        var checks = List.of(
                ContainerVerificationReport.CheckResult.pass("OCI_INSPECT", "OK"),
                ContainerVerificationReport.CheckResult.pass("EXEC_DISCOVERY", "python3"),
                ContainerVerificationReport.CheckResult.fail("FILE_requirements.txt", "Missing")
        );

        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python3")
                .workingDirectory("/app")
                .framework("django")
                .build();

        ContainerVerificationReport report = new ContainerVerificationReport(
                ContainerVerificationReport.Verdict.DEGRADED,
                contract, null, checks, 350L
        );

        assertTrue(report.isPassed()); // DEGRADED is still passable
        assertFalse(report.isFailed());
        assertEquals(1, report.getFailedCheckNames().size());
        assertEquals("FILE_requirements.txt", report.getFailedCheckNames().get(0));
        assertTrue(report.toSummary().contains("DEGRADED"));
    }

    @Test
    void testVerificationReportFailedVerdict() {
        var checks = List.of(
                ContainerVerificationReport.CheckResult.fail("EXEC_DISCOVERY", "No executable")
        );

        ContainerVerificationReport report = new ContainerVerificationReport(
                ContainerVerificationReport.Verdict.FAILED,
                null, null, checks, 100L
        );

        assertFalse(report.isPassed());
        assertTrue(report.isFailed());
    }

    @Test
    void testVerificationReportPassedVerdict() {
        var checks = List.of(
                ContainerVerificationReport.CheckResult.pass("OCI_INSPECT", "OK"),
                ContainerVerificationReport.CheckResult.pass("EXEC_DISCOVERY", "java"),
                ContainerVerificationReport.CheckResult.pass("WORKING_DIR", "/app"),
                ContainerVerificationReport.CheckResult.pass("FILE_app.jar", "Found"),
                ContainerVerificationReport.CheckResult.pass("SMOKE_TEST", "java -version")
        );

        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("java")
                .workingDirectory("/app")
                .framework("spring-boot")
                .build();

        ContainerVerificationReport report = new ContainerVerificationReport(
                ContainerVerificationReport.Verdict.PASSED,
                contract, null, checks, 500L
        );

        assertTrue(report.isPassed());
        assertFalse(report.isFailed());
        assertTrue(report.getFailedCheckNames().isEmpty());
    }

    @Test
    void testContractCannotHaveNullExecutableInDeployment() {
        assertThrows(DeploymentContractViolationException.class, () -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable(null)
                    .workingDirectory("/app")
                    .framework("django")
                    .build();
        });
    }

    @Test
    void testNoEnvironmentVariableInExecutable() {
        // Verify the architectural invariant: executable must never contain '='
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python3")
                .workingDirectory("/app")
                .framework("django")
                .build();

        assertFalse(contract.getResolvedExecutable().contains("="),
                "Executable must never contain '=' — env vars belong in environment, not command");
    }
}
