package com.autopilot;

import com.autopilot.analyzer.ServiceClassifier;
import com.autopilot.analyzer.discovery.scanner.RepositoryScanner;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.RouteDescriptor;
import com.autopilot.dto.ServiceDescriptor;
import com.autopilot.dto.ServiceRole;
import com.autopilot.entity.Deployment;
import com.autopilot.service.deployment.FrontendPatcherService;
import com.autopilot.service.deployment.configurer.DefaultApplicationBlueprint;
import com.autopilot.service.deployment.configurer.DefaultDeploymentContext;
import com.autopilot.service.deployment.configurer.DjangoDeploymentConfigurer;
import com.autopilot.service.deployment.v5.runtime.compatibility.RepositoryBehaviorDiscoveryEngine;
import com.autopilot.service.deployment.v5.runtime.compatibility.RuntimeCompatibilityContract;
import com.autopilot.service.deployment.v5.runtime.compatibility.UniversalServerRenderedCompatibilityEngine;
import com.autopilot.service.deployment.v5.runtime.contract.Framework;
import com.autopilot.service.deployment.v5.runtime.startup.FrameworkIdentityValidator;
import com.autopilot.service.infrastructure.UniversalNginxGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UniversalSSRFrameworkRegressionTest {

    @Test
    public void testRepositoryAnalyzerBoundaryIgnoresGeneratedArtifacts(@TempDir Path tempDir) throws Exception {
        // Create repository files
        Files.writeString(tempDir.resolve("manage.py"), "# Django manage.py\n");
        Files.writeString(tempDir.resolve("requirements.txt"), "django==4.2\n");
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Files.writeString(templatesDir.resolve("index.jinja2"), "<html><body><a href=\"/forgot-password/\">Forgot</a></body></html>\n");

        // Create generated deployment artifacts that contain forbidden keywords (container, deployment, image, db)
        Path generatedDir = tempDir.resolve("generated");
        Files.createDirectories(generatedDir);
        Files.writeString(generatedDir.resolve("Dockerfile.generated"), "FROM python:3.10\n# container autopilot-app-container\n");
        Files.writeString(generatedDir.resolve("deployment-manifest.json"), "{\"container\":\"autopilot-container\",\"service\":\"api-service\",\"image\":\"ecr/image:tag\",\"db\":\"postgres\"}");
        Files.writeString(tempDir.resolve("nginx.conf"), "# Generated Nginx Config for deployment container\n");

        // 1. Test Scanner Exclusions
        RepositoryScanner scanner = new RepositoryScanner();
        RepositoryScanner.ScanResult scanResult = scanner.scan(tempDir);
        for (Path visited : scanResult.getVisitedDirectories()) {
            assertFalse(visited.toString().contains("generated"), "Scanner should ignore generated directories");
        }

        // 2. Test Behavior Discovery Engine Exclusions
        RepositoryBehaviorDiscoveryEngine behaviorEngine = new RepositoryBehaviorDiscoveryEngine();
        RuntimeCompatibilityContract contract = behaviorEngine.discoverCapabilities(tempDir.toFile(), "dep-123", "/app-test");
        assertNotNull(contract, "Behavior contract should be generated successfully");
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.SERVER_RENDERED, contract.getApplicationBehavior().getStyle());
        assertEquals("Jinja2", contract.getApplicationBehavior().getTemplateEngineDetected());

        // 3. Test Framework String Validation
        assertDoesNotThrow(() -> FrameworkIdentityValidator.validateSingleIdentity("django", "detected"));
        assertEquals(Framework.DJANGO, Framework.fromString("django"));
    }

    @Test
    public void testUniversalSSRRuntimeEnvironmentGeneration() {
        UniversalServerRenderedCompatibilityEngine engine = new UniversalServerRenderedCompatibilityEngine();
        RuntimeCompatibilityContract contract = RuntimeCompatibilityContract.builder()
                .deploymentId("dep-ssr")
                .basePath("/app-12345678")
                .staticBehavior(RuntimeCompatibilityContract.StaticBehavior.builder()
                        .staticUrlPrefix("/app-12345678/static/")
                        .handlesStaticViaFinders(true)
                        .build())
                .mediaBehavior(RuntimeCompatibilityContract.MediaBehavior.builder()
                        .mediaUrlPrefix("/app-12345678/media/")
                        .build())
                .build();

        Map<String, String> env = engine.buildRuntimeEnvironment(contract);

        assertEquals("/app-12345678", env.get("SCRIPT_NAME"));
        assertEquals("/app-12345678", env.get("FORCE_SCRIPT_NAME"));
        assertEquals("/app-12345678", env.get("APPLICATION_ROOT"));
        assertEquals("/app-12345678", env.get("RAILS_RELATIVE_URL_ROOT"));
        assertEquals("/app-12345678", env.get("SERVER_SERVLET_CONTEXT_PATH"));
        assertEquals("/app-12345678/static/", env.get("STATIC_URL"));
        assertEquals("/app-12345678/media/", env.get("MEDIA_URL"));
    }

    @Test
    public void testDjangoDeploymentConfigurerSubpathRouting() {
        DjangoDeploymentConfigurer configurer = new DjangoDeploymentConfigurer();
        DefaultApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                com.autopilot.analyzer.model.FrameworkType.DJANGO,
                8000,
                new HashMap<>(),
                new HashMap<>(),
                new HashMap<>(),
                "/app"
        );
        DefaultDeploymentContext context = new DefaultDeploymentContext("1.2.3.4", "example.com", "/app-django", "Production");

        Map<String, String> env = configurer.buildEnvironment(context, blueprint);

        assertEquals("/app-django", env.get("SCRIPT_NAME"));
        assertEquals("/app-django", env.get("FORCE_SCRIPT_NAME"));
        assertEquals("/app-django/static/", env.get("STATIC_URL"));
        assertEquals("/app-django/media/", env.get("MEDIA_URL"));
        assertTrue(env.get("ALLOWED_HOSTS").contains("*"));
    }

    @Test
    public void testTemplateAndLinkPathPatchingForSSR(@TempDir Path tempDir) throws Exception {
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Path indexHtml = templatesDir.resolve("index.html");
        Files.writeString(indexHtml, """
                <!DOCTYPE html>
                <html>
                <head>
                    <link rel="stylesheet" href="/static/css/style.css">
                </head>
                <body>
                    <a href="/login/">Login</a>
                    <a href="/forgot-password/">Forgot Password</a>
                    <form action="/register/" method="POST">
                        <button type="submit">Register</button>
                    </form>
                </body>
                </html>
                """);

        FrontendPatcherService patcher = new FrontendPatcherService();
        patcher.patchFrontend(tempDir, "/app-ssr", null);

        String patchedContent = Files.readString(indexHtml);
        assertTrue(patchedContent.contains("href=\"/app-ssr/static/css/style.css\""), "Static CSS path should be patched with basePath");
        assertTrue(patchedContent.contains("href=\"/app-ssr/login/\""), "Login link should be patched with basePath");
        assertTrue(patchedContent.contains("href=\"/app-ssr/forgot-password/\""), "Forgot password link should be patched with basePath");
        assertTrue(patchedContent.contains("action=\"/app-ssr/register/\""), "Form action should be patched with basePath");
    }

    @Test
    public void testUniversalNginxConfigGenerationForSSR() {
        UniversalNginxGenerator generator = new UniversalNginxGenerator();
        ServiceDescriptor serviceDesc = ServiceDescriptor.builder()
                .serviceId("django-ssr-service")
                .displayName("Django SSR App")
                .repositoryRoot("/app")
                .role(ServiceRole.SSR)
                .healthEndpoint("/health")
                .build();

        RouteDescriptor routeDesc = RouteDescriptor.builder()
                .serviceId("django-ssr-service")
                .path("/app-12345678")
                .targetService("django-ssr-service")
                .container("autopilot-django-container")
                .internalPort(8000)
                .stripPrefix(true)
                .protocol("HTTP")
                .timeout(60)
                .build();

        DeploymentManifest manifest = DeploymentManifest.builder()
                .deploymentId("dep-test")
                .application("Django App")
                .services(List.of(serviceDesc))
                .routes(List.of(routeDesc))
                .assets(new ArrayList<>())
                .volumes(new ArrayList<>())
                .networks(List.of("autopilot"))
                .buildValidated();

        Deployment deployment = new Deployment();
        deployment.setId("dep-test");
        deployment.setDeployedServicesJson(new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(manifest).toString());

        String nginxConfig = generator.generate(List.of(deployment));
        assertTrue(nginxConfig.contains("location /app-12345678/"), "Nginx config should contain location block for route");
        assertTrue(nginxConfig.contains("proxy_pass http://127.0.0.1:8000/;"), "Nginx config should proxy to backend port");
        assertTrue(nginxConfig.contains("proxy_set_header X-Forwarded-Prefix /app-12345678;"), "Nginx config should send X-Forwarded-Prefix header");
    }

    @Test
    public void testBackwardCompatibilityNonSSRDeployments() {
        ServiceClassifier classifier = new ServiceClassifier();

        // 1. React SPA
        ServiceConfig reactConfig = new ServiceConfig();
        reactConfig.setFramework("react");
        assertEquals(ServiceRole.SPA, classifier.classifyServiceRole(reactConfig));

        // 2. Spring Boot API
        ServiceConfig springConfig = new ServiceConfig();
        springConfig.setFramework("spring-boot");
        assertEquals(ServiceRole.API, classifier.classifyServiceRole(springConfig));

        // 3. Static Site
        ServiceConfig staticConfig = new ServiceConfig();
        staticConfig.setFramework("static-html");
        assertEquals(ServiceRole.STATIC_SITE, classifier.classifyServiceRole(staticConfig));

        // 4. SSR App
        ServiceConfig ssrConfig = new ServiceConfig();
        ssrConfig.setFramework("nextjs");
        ssrConfig.setRuntime("SSR");
        assertEquals(ServiceRole.SSR, classifier.classifyServiceRole(ssrConfig));
    }
}
