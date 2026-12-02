package com.autopilot;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v7.uce.*;
import com.autopilot.service.deployment.v7.uce.model.*;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.File;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class V7UCEComponentsTest {

    private SSMDeployService ssmDeployService;
    private TrafficInspectionEngine trafficInspectionEngine;
    private UniversalConfigurationVerificationEngine configEngine;
    private UniversalRuntimeRouteVerifier routeVerifier;
    private UniversalBrowserSimulationEngine browserEngine;
    private UniversalAPIReachabilityVerifier apiVerifier;
    private UniversalConnectivityVerificationEngine uceEngine;

    @BeforeEach
    public void setUp() {
        ssmDeployService = mock(SSMDeployService.class);
        trafficInspectionEngine = mock(TrafficInspectionEngine.class);
        configEngine = new UniversalConfigurationVerificationEngine(ssmDeployService);
        routeVerifier = new UniversalRuntimeRouteVerifier(ssmDeployService);
        browserEngine = new UniversalBrowserSimulationEngine(ssmDeployService);
        apiVerifier = new UniversalAPIReachabilityVerifier(ssmDeployService);
        uceEngine = new UniversalConnectivityVerificationEngine(
                ssmDeployService, configEngine, routeVerifier, browserEngine, apiVerifier, trafficInspectionEngine
        );

        // Intelligent default mock answer for ssmDeployService
        when(ssmDeployService.runCommandAndGetOutput(anyString(), anyString(), anyString(), any()))
            .thenAnswer(invocation -> {
                String cmd = invocation.getArgument(1);
                if (cmd.contains("printenv")) {
                    return "APP_ENV=production\nDATABASE_URL=mysql://db:3306\n";
                }
                if (cmd.contains("pwd")) {
                    return "/app\n";
                }
                if (cmd.contains("which java")) {
                    return "/usr/bin/java\n";
                }
                if (cmd.contains("-D -")) {
                    return "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\n";
                }
                if (cmd.contains("curl")) {
                    return "200";
                }
                return "";
            });
    }

    @Test
    public void testConfigurationVerificationSuccess() {
        ConnectivityGraph graph = ConnectivityGraph.builder()
                .serviceId("srv-123")
                .serviceName("backend-service")
                .role("backend")
                .containerName("backend-container")
                .runtimeExecutable("java -jar app.jar")
                .expectedConfig(Map.of("APP_ENV", "production", "DATABASE_URL", "mysql://db:3306"))
                .build();

        ConnectivityReport report = configEngine.verify("inst-123", graph, "us-east-1", new AwsCredentialsDto());
        assertTrue(report.isSuccess());
        assertEquals(3, report.getHops().size());
        assertTrue(report.getHops().get(0).isPassed()); // Env vars match
        assertTrue(report.getHops().get(1).isPassed()); // Working directory
        assertTrue(report.getHops().get(2).isPassed()); // Executable exists
    }

    @Test
    public void testConfigurationVerificationMissingVar() {
        // Override default mock to simulate missing env var
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("printenv"), anyString(), any()))
                .thenReturn("APP_ENV=production\n");

        ConnectivityGraph graph = ConnectivityGraph.builder()
                .serviceId("srv-123")
                .serviceName("backend-service")
                .role("backend")
                .containerName("backend-container")
                .expectedConfig(Map.of("APP_ENV", "production", "DATABASE_URL", "mysql://db:3306"))
                .build();

        ConnectivityReport report = configEngine.verify("inst-123", graph, "us-east-1", new AwsCredentialsDto());
        assertFalse(report.isSuccess());
        assertEquals(HopType.CONFIGURATION, report.getFailure().getFailedHop());
        assertTrue(report.getFailure().getErrorMessage().contains("Configuration injection failed"));
    }

    @Test
    public void testRouteVerificationSuccess() {
        ConnectivityGraph graph = ConnectivityGraph.builder()
                .serviceId("srv-123")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .healthEndpoint("/health")
                .apiPrefix("/v1")
                .build();

        ConnectivityReport report = routeVerifier.verify("inst-123", graph, "us-east-1", new AwsCredentialsDto());
        assertTrue(report.isSuccess());
    }

    @Test
    public void testBrowserSimulationStaleReferences() {
        // Mock HTML response with localhost in JS source
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("curl -s --max-time 15"), anyString(), any()))
                .thenReturn("<html><body><script src=\"http://localhost:8080/api/main.js\"></script></body></html>");

        ConnectivityGraph frontend = ConnectivityGraph.builder()
                .serviceId("srv-fe")
                .serviceName("frontend-service")
                .role("frontend")
                .reverseProxyPath("/")
                .publicUrl("http://app.com")
                .build();

        ConnectivityGraph backend = ConnectivityGraph.builder()
                .serviceId("srv-be")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .build();

        ConnectivityReport report = browserEngine.verify("inst-123", frontend, backend, "us-east-1", new AwsCredentialsDto());
        assertFalse(report.isSuccess());
        assertEquals(HopType.BROWSER_SIMULATION, report.getFailure().getFailedHop());
        assertTrue(report.getFailure().getErrorMessage().contains("stale API references"));
    }

    @Test
    public void testBrowserSimulationSuccess() {
        // Mock HTML without stale references
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("curl -s --max-time 15"), anyString(), any()))
                .thenReturn("<html><body><script src=\"/assets/main.js\"></script></body></html>");

        ConnectivityGraph frontend = ConnectivityGraph.builder()
                .serviceId("srv-fe")
                .serviceName("frontend-service")
                .role("frontend")
                .reverseProxyPath("/")
                .publicUrl("http://app.com")
                .build();

        ConnectivityGraph backend = ConnectivityGraph.builder()
                .serviceId("srv-be")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .healthEndpoint("/health")
                .build();

        ConnectivityReport report = browserEngine.verify("inst-123", frontend, backend, "us-east-1", new AwsCredentialsDto());
        assertTrue(report.isSuccess());
    }

    @Test
    public void testAPIReachabilitySuccess() {
        ConnectivityGraph graph = ConnectivityGraph.builder()
                .serviceId("srv-be")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .healthEndpoint("/health")
                .apiPrefix("/v1")
                .build();

        ConnectivityReport report = apiVerifier.verify("inst-123", graph, "us-east-1", new AwsCredentialsDto());
        assertTrue(report.isSuccess());
    }

    @Test
    public void testBrowserSimulationHtmlInsteadOfJson() {
        // Mock HTML frontend load
        Mockito.when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("curl -s --max-time 15 http://localhost/"), anyString(), any()))
                .thenReturn("<html><body><script src=\"/assets/main.js\"></script></body></html>");

        // Mock backend health request to return 200 OK but with index.html body (routing fallback)
        Mockito.when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("curl -s -w '\\n%{http_code}' --max-time 10 http://localhost/api/health"), anyString(), any()))
                .thenReturn("<!DOCTYPE html><html><body>fallback SPA routing</body></html>\n200");

        ConnectivityGraph frontend = ConnectivityGraph.builder()
                .serviceId("srv-fe")
                .serviceName("frontend-service")
                .role("frontend")
                .reverseProxyPath("/")
                .publicUrl("http://app.com")
                .build();

        ConnectivityGraph backend = ConnectivityGraph.builder()
                .serviceId("srv-be")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .healthEndpoint("/health")
                .build();

        ConnectivityReport report = browserEngine.verify("inst-123", frontend, backend, "us-east-1", new AwsCredentialsDto());
        assertFalse(report.isSuccess());
        assertEquals(HopType.API_REACHABILITY, report.getFailure().getFailedHop());
        assertTrue(report.getFailure().getErrorMessage().contains("JSON endpoint returned HTML page"));
        assertTrue(report.getFailure().getDiagnosis().contains("routing backend API requests to the frontend service fallback rule"));
    }

    @Test
    public void testBrowserSimulationContractMismatch() throws java.io.IOException {
        java.nio.file.Path tempDir = java.nio.file.Files.createTempDirectory("autopilot-fe-test");
        java.nio.file.Path apiJs = tempDir.resolve("api.js");
        java.nio.file.Files.writeString(apiJs, "const url = `${API_BASE}/api/auth/register`;");

        BackendContract contract = new BackendContract();
        contract.setDiscoveredEndpoints(List.of(
            new BackendContract.DiscoveredEndpoint("GET", "/api/auth/login", "*/*", "*/*", false, "", null, null)
        ));

        ConnectivityGraph frontend = ConnectivityGraph.builder()
                .serviceId("srv-fe")
                .serviceName("frontend-service")
                .role("frontend")
                .reverseProxyPath("/")
                .publicUrl("http://app.com")
                .path(tempDir.toString())
                .build();

        ConnectivityGraph backend = ConnectivityGraph.builder()
                .serviceId("srv-be")
                .serviceName("backend-service")
                .role("backend")
                .reverseProxyPath("/api")
                .backendContract(contract)
                .build();

        try {
            browserEngine.verify("inst-123", frontend, backend, "us-east-1", new AwsCredentialsDto());
            fail("Expected DeploymentContractMismatchException was not thrown");
        } catch (com.autopilot.service.deployment.validation.DeploymentContractMismatchException e) {
            assertTrue(e.getRequestedFrontendEndpoints().contains("/api/auth/register"));
            assertTrue(e.getDiscoveredBackendEndpoints().contains("/api/auth/login"));
            assertEquals("api.js line 1", e.getOriginTraceback());
        } finally {
            java.nio.file.Files.deleteIfExists(apiJs);
            java.nio.file.Files.deleteIfExists(tempDir);
        }
    }
}
