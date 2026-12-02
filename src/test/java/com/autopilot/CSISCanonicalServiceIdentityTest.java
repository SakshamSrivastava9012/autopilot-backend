package com.autopilot;

import com.autopilot.analyzer.RepoAnalyzerService;
import com.autopilot.analyzer.identity.CanonicalServiceIdGenerator;
import com.autopilot.analyzer.model.RepoAnalysisResult;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.RouteDescriptor;
import com.autopilot.dto.ServiceDescriptor;
import com.autopilot.service.deployment.validation.CanonicalServiceValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CSISCanonicalServiceIdentityTest {

    @Autowired
    private RepoAnalyzerService repoAnalyzerService;

    @Autowired
    private CanonicalServiceValidator canonicalServiceValidator;

    @TempDir
    Path tempDir;

    @Test
    public void testDuplicateFolderNamesMonorepo() throws Exception {
        // Create duplicate subfolders: backend/backend, api/backend, frontend/frontend, server/server
        Path b1 = tempDir.resolve("backend/backend");
        Path b2 = tempDir.resolve("api/backend");
        Path f1 = tempDir.resolve("frontend/frontend");
        Path s1 = tempDir.resolve("server/server");

        Files.createDirectories(b1);
        Files.createDirectories(b2);
        Files.createDirectories(f1);
        Files.createDirectories(s1);

        Files.writeString(b1.resolve("pom.xml"), "<project><artifactId>backend-service</artifactId></project>");
        Files.writeString(b2.resolve("package.json"), "{\"name\": \"express-backend\", \"scripts\": {\"start\": \"node index.js\"}, \"dependencies\": {\"express\": \"^4.18.2\"}}");
        Files.writeString(b2.resolve("index.js"), "console.log('API');");
        Files.writeString(f1.resolve("package.json"), "{\"name\": \"web-frontend\", \"scripts\": {\"dev\": \"vite\"}, \"dependencies\": {\"react\": \"^18.2.0\", \"vite\": \"^4.0.0\"}}");
        Files.writeString(s1.resolve("requirements.txt"), "Django==4.2.0\n");
        Files.writeString(s1.resolve("manage.py"), "import sys");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        assertNotNull(result);
        List<ServiceConfig> services = result.getServices();

        assertEquals(4, services.size(), "Expected 4 services discovered");

        Set<String> serviceIds = new HashSet<>();
        for (ServiceConfig s : services) {
            assertNotNull(s.getServiceId(), "serviceId must not be null");
            assertTrue(s.getServiceId().startsWith("svc_"), "serviceId must start with 'svc_'");
            assertTrue(serviceIds.add(s.getServiceId()), "serviceId must be globally unique inside repo: " + s.getServiceId());
        }

        // Validate display names retain original folder labels
        List<String> displayNames = services.stream().map(ServiceConfig::getDisplayName).toList();
        assertTrue(displayNames.contains("backend"));
        assertTrue(displayNames.contains("frontend"));
        assertTrue(displayNames.contains("server"));

        // Validate CSIS validator passes
        assertDoesNotThrow(() -> canonicalServiceValidator.validateServiceConfigs(tempDir.toString(), services));
    }

    @Test
    public void testNestedApplications() throws Exception {
        Path rootApp = tempDir.resolve("parent_app");
        Path nestedApp = tempDir.resolve("parent_app/services/child_api");

        Files.createDirectories(rootApp);
        Files.createDirectories(nestedApp);

        Files.writeString(rootApp.resolve("package.json"), "{\"name\": \"root-web\", \"scripts\": {\"dev\": \"vite\"}, \"dependencies\": {\"react\": \"^18.0.0\", \"vite\": \"^4.0.0\"}}");
        Files.writeString(nestedApp.resolve("pom.xml"), "<project><artifactId>child-api</artifactId></project>");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        List<ServiceConfig> services = result.getServices();

        assertEquals(2, services.size());
        assertNotEquals(services.get(0).getServiceId(), services.get(1).getServiceId());
    }

    @Test
    public void testTwoDjangoProjectsMonorepo() throws Exception {
        Path django1 = tempDir.resolve("services/auth_service");
        Path django2 = tempDir.resolve("services/payment_service");

        Files.createDirectories(django1);
        Files.createDirectories(django2);

        Files.writeString(django1.resolve("requirements.txt"), "Django==4.2.0\n");
        Files.writeString(django1.resolve("manage.py"), "import sys");

        Files.writeString(django2.resolve("requirements.txt"), "Django==4.2.0\n");
        Files.writeString(django2.resolve("manage.py"), "import sys");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        List<ServiceConfig> services = result.getServices();

        assertEquals(2, services.size());
        assertNotEquals(services.get(0).getServiceId(), services.get(1).getServiceId());
        assertTrue(services.get(0).getServiceId().startsWith("svc_"));
        assertTrue(services.get(1).getServiceId().startsWith("svc_"));
    }

    @Test
    public void testReactAndDjangoMonorepo() throws Exception {
        Path reactApp = tempDir.resolve("frontend");
        Path djangoApp = tempDir.resolve("backend");

        Files.createDirectories(reactApp);
        Files.createDirectories(djangoApp);

        Files.writeString(reactApp.resolve("package.json"), "{\"name\": \"frontend\", \"scripts\": {\"dev\": \"vite\"}, \"dependencies\": {\"react\": \"^18.2.0\", \"vite\": \"^4.0.0\"}}");
        Files.writeString(djangoApp.resolve("requirements.txt"), "Django==4.2.0\n");
        Files.writeString(djangoApp.resolve("manage.py"), "import sys");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        List<ServiceConfig> services = result.getServices();

        assertEquals(2, services.size());
        for (ServiceConfig s : services) {
            assertNotNull(s.getServiceId());
            assertNotNull(s.getDisplayName());
        }
    }

    @Test
    public void testSpringAndReactMonorepo() throws Exception {
        Path springApp = tempDir.resolve("backend");
        Path reactApp = tempDir.resolve("frontend");

        Files.createDirectories(springApp);
        Files.createDirectories(reactApp);

        Files.writeString(springApp.resolve("pom.xml"), "<project><artifactId>spring-backend</artifactId></project>");
        Files.writeString(reactApp.resolve("package.json"), "{\"name\": \"frontend\", \"scripts\": {\"build\": \"vite build\"}, \"dependencies\": {\"react\": \"^18.2.0\", \"vite\": \"^4.0.0\"}}");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        List<ServiceConfig> services = result.getServices();

        assertEquals(2, services.size());
        Set<String> ids = new HashSet<>();
        for (ServiceConfig s : services) {
            assertTrue(ids.add(s.getServiceId()));
        }
    }

    @Test
    public void testNextJsMonorepo() throws Exception {
        Path nextApp = tempDir.resolve("web");
        Files.createDirectories(nextApp);
        Files.writeString(nextApp.resolve("package.json"), "{\"name\": \"next-app\", \"scripts\": {\"dev\": \"next dev\"}, \"dependencies\": {\"next\": \"13.0.0\", \"react\": \"18.2.0\"}}");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        assertEquals(1, result.getServices().size());
        assertTrue(result.getServices().get(0).getServiceId().startsWith("svc_"));
    }

    @Test
    public void testLaravelMonorepo() throws Exception {
        Path laravelApp = tempDir.resolve("laravel");
        Files.createDirectories(laravelApp);
        Files.writeString(laravelApp.resolve("composer.json"), "{\"name\": \"laravel/laravel\", \"require\": {\"laravel/framework\": \"^10.0\"}}");
        Files.writeString(laravelApp.resolve("artisan"), "<?php");

        RepoAnalysisResult result = repoAnalyzerService.analyzeWorkspace(tempDir);
        assertEquals(1, result.getServices().size());
        assertTrue(result.getServices().get(0).getServiceId().startsWith("svc_"));
    }

    @Test
    public void testCSISValidationRejectsDuplicatesAndBrokenRoutes() {
        ServiceConfig s1 = new ServiceConfig();
        s1.setServiceId("svc_123456");
        s1.setDisplayName("backend");
        s1.setPath("/app/backend");
        s1.setFramework("spring_boot");

        ServiceConfig s2 = new ServiceConfig();
        s2.setServiceId("svc_123456"); // Duplicate ID
        s2.setDisplayName("api");
        s2.setPath("/app/api");
        s2.setFramework("express");

        assertThrows(IllegalStateException.class, () -> canonicalServiceValidator.validateServiceConfigs("/app", List.of(s1, s2)));

        // Test broken route target in DeploymentManifest
        ServiceDescriptor sd1 = ServiceDescriptor.builder()
                .serviceId("svc_123456")
                .displayName("backend")
                .role(com.autopilot.dto.ServiceRole.API)
                .build();

        RouteDescriptor brokenRoute = RouteDescriptor.builder()
                .path("/api")
                .serviceId("svc_999999") // Unknown target serviceId
                .targetService("svc_999999")
                .container("test-container")
                .build();

        DeploymentManifest manifest = DeploymentManifest.builder()
                .deploymentId("test-deployment-id")
                .application("test-app")
                .services(List.of(sd1))
                .routes(List.of(brokenRoute))
                .volumes(new ArrayList<>())
                .networks(new ArrayList<>())
                .assets(new ArrayList<>())
                .buildValidated();

        assertThrows(IllegalStateException.class, () -> canonicalServiceValidator.validateDeploymentManifest(manifest));
    }
}
