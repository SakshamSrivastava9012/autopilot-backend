package com.autopilot.service.deployment;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.compatibility.RepositoryBehaviorDiscoveryEngine;
import com.autopilot.service.deployment.v5.runtime.compatibility.RuntimeCompatibilityContract;
import com.autopilot.service.deployment.v5.runtime.compatibility.UniversalCompatibilitySelfHealingEngine;
import com.autopilot.service.deployment.v5.runtime.compatibility.UniversalServerRenderedCompatibilityEngine;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityFailure;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityHop;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.deployment.v7.uce.model.HopType;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import com.autopilot.service.log.DeploymentLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

class UniversalCompatibilityEngineIntegrationTest {

    private RepositoryBehaviorDiscoveryEngine discoveryEngine;
    private UniversalServerRenderedCompatibilityEngine compatibilityEngine;
    private UniversalCompatibilitySelfHealingEngine selfHealingEngine;
    private DeploymentLogService logService;
    private SSMDeployService ssmDeployService;

    @BeforeEach
    void setUp() {
        discoveryEngine = new RepositoryBehaviorDiscoveryEngine();
        compatibilityEngine = new UniversalServerRenderedCompatibilityEngine();
        ssmDeployService = Mockito.mock(SSMDeployService.class);
        selfHealingEngine = new UniversalCompatibilitySelfHealingEngine(compatibilityEngine, ssmDeployService);
        logService = Mockito.mock(DeploymentLogService.class);
    }

    @Test
    void testDjangoTemplatesBehaviorDiscoveryAndRuntimeEnv(@TempDir Path tempDir) throws IOException {
        // Create simulated Django application structure
        Files.createDirectories(tempDir.resolve("templates"));
        Files.createDirectories(tempDir.resolve("static"));
        Files.writeString(tempDir.resolve("templates/index.html"), "<html><body><a href=\"{% url 'login' %}\">Login</a><img src=\"{% static 'logo.png' %}\"></body></html>");
        Files.writeString(tempDir.resolve("settings.py"), "STATIC_URL = '/static/'\nFORCE_SCRIPT_NAME = '/app-12345678'\nSTATICFILES_FINDERS = []\n");

        RuntimeCompatibilityContract contract = discoveryEngine.discoverCapabilities(tempDir.toFile(), "dep-1", "/app-12345678");

        assertNotNull(contract);
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.SERVER_RENDERED, contract.getApplicationBehavior().getStyle());
        assertTrue(contract.getApplicationBehavior().isHasTemplates());
        assertTrue(contract.getStaticBehavior().isRequiresStaticCollection() || contract.getStaticBehavior().isHandlesStaticViaFinders());
        assertTrue(contract.getProxyBehavior().getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.FORCE_SCRIPT_NAME));

        Map<String, String> env = compatibilityEngine.buildRuntimeEnvironment(contract);
        assertEquals("/app-12345678", env.get("SCRIPT_NAME"));
        assertEquals("/app-12345678", env.get("FORCE_SCRIPT_NAME"));
        assertEquals("/app-12345678/static/", env.get("STATIC_URL"));
    }

    @Test
    void testSpringBootMvcThymeleafDiscoveryAndRuntimeEnv(@TempDir Path tempDir) throws IOException {
        Files.createDirectories(tempDir.resolve("src/main/resources/templates"));
        Files.writeString(tempDir.resolve("src/main/resources/templates/home.th.html"), "<html xmlns:th=\"http://www.thymeleaf.org\"><a th:href=\"@{/login}\">Login</a></html>");
        Files.writeString(tempDir.resolve("src/main/resources/application.properties"), "server.servlet.context-path=/app-87654321");

        RuntimeCompatibilityContract contract = discoveryEngine.discoverCapabilities(tempDir.toFile(), "dep-2", "/app-87654321");

        assertNotNull(contract);
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.SERVER_RENDERED, contract.getApplicationBehavior().getStyle());
        assertEquals("Thymeleaf", contract.getApplicationBehavior().getTemplateEngineDetected());
        assertTrue(contract.getProxyBehavior().getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.SERVER_CONTEXT_PATH));

        Map<String, String> env = compatibilityEngine.buildRuntimeEnvironment(contract);
        assertEquals("/app-87654321", env.get("SERVER_CONTEXT_PATH"));
        assertEquals("/app-87654321", env.get("SERVER_SERVLET_CONTEXT_PATH"));
    }

    @Test
    void testReactViteSpaDiscoveryAndRuntimeEnv(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("package.json"), "{\"name\": \"my-app\", \"dependencies\": {\"react\": \"^18.0.0\"}}");
        Files.writeString(tempDir.resolve("vite.config.js"), "export default { base: '/app-11223344/' };");

        RuntimeCompatibilityContract contract = discoveryEngine.discoverCapabilities(tempDir.toFile(), "dep-3", "/app-11223344");

        assertNotNull(contract);
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.SPA, contract.getApplicationBehavior().getStyle());
        assertTrue(contract.getApplicationBehavior().isSPA());

        Map<String, String> env = compatibilityEngine.buildRuntimeEnvironment(contract);
        assertEquals("/app-11223344", env.get("VITE_BASE_PATH"));
        assertEquals("/app-11223344", env.get("PUBLIC_URL"));
    }

    @Test
    void testSelfHealingOnStaticAssetFailure() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("DJANGO");
        config.setEnvVars(new HashMap<>());

        RuntimeCompatibilityContract contract = RuntimeCompatibilityContract.builder()
                .basePath("/app-999")
                .build();

        List<ConnectivityHop> hops = new ArrayList<>();
        hops.add(new ConnectivityHop(HopType.STATIC_ASSET, false, "Failed assets: logo.png -> HTTP 404", ""));
        ConnectivityReport report = new ConnectivityReport("web", "DJANGO", false, hops,
                new ConnectivityFailure(HopType.STATIC_ASSET, "1 static assets returned error status codes", "Assets failed", "Check static URL"));

        UniversalCompatibilitySelfHealingEngine.RepairResult repairResult = selfHealingEngine.repairConfiguration("dep-99", config, contract, report, logService);

        assertTrue(repairResult.isRepaired());
        assertEquals(UniversalCompatibilitySelfHealingEngine.RootCause.INCORRECT_STATIC_URL, repairResult.getRootCause());
        assertEquals("/app-999/static/", config.getEnvVars().get("STATIC_URL"));
        assertEquals("True", config.getEnvVars().get("WHITENOISE_USE_FINDERS"));
    }

    @Test
    void testSelfHealingOnScriptNameFailure() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("FLASK");
        config.setEnvVars(new HashMap<>());

        RuntimeCompatibilityContract contract = RuntimeCompatibilityContract.builder()
                .basePath("/app-888")
                .build();

        List<ConnectivityHop> hops = new ArrayList<>();
        hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, false, "Escaping hyperlinks detected", ""));
        ConnectivityReport report = new ConnectivityReport("web", "FLASK", false, hops,
                new ConnectivityFailure(HopType.BROWSER_SIMULATION, "Escaping hyperlinks detected", "Escaping", "Fix SCRIPT_NAME"));

        UniversalCompatibilitySelfHealingEngine.RepairResult repairResult = selfHealingEngine.repairConfiguration("dep-88", config, contract, report, logService);

        assertTrue(repairResult.isRepaired());
        assertEquals(UniversalCompatibilitySelfHealingEngine.RootCause.UNHANDLED_SCRIPT_NAME, repairResult.getRootCause());
        assertEquals("/app-888", config.getEnvVars().get("FORCE_SCRIPT_NAME"));
        assertEquals("/app-888", config.getEnvVars().get("SCRIPT_NAME"));
    }
}
