package com.autopilot;

import com.autopilot.analyzer.model.RepoAnalysisResult;
import com.autopilot.dto.ServiceConfig;
import com.autopilot.service.deployment.v5.build.BuildPlan;
import com.autopilot.service.deployment.v5.runtime.contract.*;
import com.autopilot.service.deployment.validation.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class V63UniversalRuntimeAuthorityTest {

    @BeforeEach
    void setUp() {
        RuntimeAuthority.clear();
    }

    @AfterEach
    void tearDown() {
        RuntimeAuthority.clear();
    }

    @Test
    void testStartCommandAccessPreBuild() {
        // ServiceConfig (dto)
        ServiceConfig scDto = new ServiceConfig();
        scDto.setStartCommand("npm run start");
        assertEquals("npm run start", scDto.getStartCommand());

        // ServiceConfig (analyzer.model)
        com.autopilot.analyzer.model.ServiceConfig scModel = new com.autopilot.analyzer.model.ServiceConfig();
        scModel.setStartCommand("python manage.py runserver");
        assertEquals("python manage.py runserver", scModel.getStartCommand());

        // BuildPlan
        BuildPlan bp = BuildPlan.builder()
                .strategy("DOCKER")
                .baseImage("node:alpine")
                .devCommand("npm run dev")
                .build();
        assertEquals("npm run dev", bp.getStartCommand());

        // RepoAnalysisResult
        RepoAnalysisResult rar = new RepoAnalysisResult();
        assertNull(rar.getStartCommand());

        // FrameworkStrategy
        FrameworkStrategy fs = new FrameworkStrategy() {
            @Override
            public List<String> expectedManifestFiles() { return List.of(); }
            @Override
            public BuildCommand buildCommand() { return null; }
            @Override
            public DockerStrategy dockerStrategy() { return null; }
            @Override
            public int containerPort() { return 80; }
            @Override
            public String healthPath() { return "/health"; }
            @Override
            public String protocol() { return "HTTP"; }
            @Override
            public List<Integer> expectedStatusCodes() { return List.of(200); }
            @Override
            public int startupTimeout() { return 30; }
            @Override
            public int retryPolicy() { return 3; }
        };
        assertNull(fs.startCommand());
    }

    @Test
    void testStartCommandAccessPostBuild() {
        RuntimeAuthority.setBuildCompleted(true);

        // ServiceConfig (dto)
        ServiceConfig scDto = new ServiceConfig();
        scDto.setStartCommand("npm run start");
        assertThrows(RuntimeAuthorityViolationException.class, scDto::getStartCommand);

        // ServiceConfig (analyzer.model)
        com.autopilot.analyzer.model.ServiceConfig scModel = new com.autopilot.analyzer.model.ServiceConfig();
        scModel.setStartCommand("python manage.py runserver");
        assertThrows(RuntimeAuthorityViolationException.class, scModel::getStartCommand);

        // BuildPlan
        BuildPlan bp = BuildPlan.builder()
                .strategy("DOCKER")
                .baseImage("node:alpine")
                .devCommand("npm run dev")
                .build();
        assertThrows(RuntimeAuthorityViolationException.class, bp::getStartCommand);

        // RepoAnalysisResult
        RepoAnalysisResult rar = new RepoAnalysisResult();
        assertThrows(RuntimeAuthorityViolationException.class, rar::getStartCommand);

        // FrameworkStrategy
        FrameworkStrategy fs = new FrameworkStrategy() {
            @Override
            public List<String> expectedManifestFiles() { return List.of(); }
            @Override
            public BuildCommand buildCommand() { return null; }
            @Override
            public DockerStrategy dockerStrategy() { return null; }
            @Override
            public int containerPort() { return 80; }
            @Override
            public String healthPath() { return "/health"; }
            @Override
            public String protocol() { return "HTTP"; }
            @Override
            public List<Integer> expectedStatusCodes() { return List.of(200); }
            @Override
            public int startupTimeout() { return 30; }
            @Override
            public int retryPolicy() { return 3; }
        };
        assertThrows(RuntimeAuthorityViolationException.class, fs::startCommand);
    }

    @Test
    void testFrameworkValidation() {
        // Valid
        assertDoesNotThrow(() -> Framework.fromString("django"));
        assertDoesNotThrow(() -> Framework.fromString("spring-boot"));
        assertDoesNotThrow(() -> Framework.fromString("react-vite"));
        assertDoesNotThrow(() -> Framework.fromString("mariadb"));

        // Invalid: UUID
        assertThrows(RuntimeContextViolationException.class, () ->
            Framework.fromString("d011-4268-b5bd-5edb11b8df5a-api")
        );
        // Invalid: Container Name
        assertThrows(RuntimeContextViolationException.class, () ->
            Framework.fromString("autopilot-django-service")
        );
        // Invalid: Container ID
        assertThrows(RuntimeContextViolationException.class, () ->
            Framework.fromString("a1b2c3d4e5f6")
        );
        // Invalid: Image reference
        assertThrows(RuntimeContextViolationException.class, () ->
            Framework.fromString("library/nginx:latest")
        );
    }

    @Test
    void testImmutableDeploymentRuntimeInvariants() {
        assertThrows(RuntimeContextViolationException.class, () ->
            new ImmutableDeploymentRuntime(
                null, // null family
                RuntimeEngine.CPYTHON,
                Framework.DJANGO,
                "python",
                List.of(),
                List.of(),
                Paths.get("/app"),
                List.of(8000),
                Map.of(),
                HealthStrategy.HTTP,
                new ContainerCapabilities(Set.of()),
                null,
                null,
                List.of(),
                List.of(),
                List.of()
            )
        );

        assertThrows(RuntimeContextViolationException.class, () ->
            new ImmutableDeploymentRuntime(
                RuntimeFamily.PYTHON,
                RuntimeEngine.CPYTHON,
                Framework.DJANGO,
                "", // empty executable
                List.of(),
                List.of(),
                Paths.get("/app"),
                List.of(8000),
                Map.of(),
                HealthStrategy.HTTP,
                new ContainerCapabilities(Set.of()),
                null,
                null,
                List.of(),
                List.of(),
                List.of()
            )
        );
    }

    @Test
    void testImmutableDeploymentRuntimeConstruct() {
        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "nginx:alpine",
                List.of("/docker-entrypoint.sh"),
                List.of("nginx", "-g", "daemon off;"),
                "/etc/nginx",
                Map.of("80/tcp", ""),
                List.of("NGINX_VERSION=1.25.1"),
                15000L,
                "amd64",
                "linux"
        );

        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("nginx")
                .resolvedEntrypoint(List.of("/docker-entrypoint.sh"))
                .resolvedCmd(List.of("nginx", "-g", "daemon off;"))
                .workingDirectory("/usr/share/nginx/html")
                .startupType("CMD")
                .framework("react-vite")
                .runtimeVersion("nginx/1.25.1")
                .exposedPorts(List.of(80))
                .applicationRoot("/usr/share/nginx/html")
                .validated(true)
                .build();

        ContainerVerificationReport report = new ContainerVerificationReport(
                ContainerVerificationReport.Verdict.PASSED,
                contract,
                inspection,
                List.of(),
                120L
        );

        ImmutableDeploymentRuntime runtime = ImmutableDeploymentRuntime.construct(report);
        assertNotNull(runtime);
        assertEquals(RuntimeFamily.NGINX, runtime.getRuntimeFamily());
        assertEquals(RuntimeEngine.NGINX, runtime.getRuntimeEngine());
        assertEquals(Framework.REACT_VITE, runtime.getFramework());
        assertEquals("nginx", runtime.getExecutable());
        assertEquals(Paths.get("/usr/share/nginx/html"), runtime.getWorkingDirectory());
        assertTrue(runtime.getCapabilities().has("SPA"));
        assertTrue(runtime.getCapabilities().has("STATIC_SITE"));
        assertNotNull(runtime.getStartupCommand());
        assertNotNull(runtime.getPreStartCommands());
        assertNotNull(runtime.getPostStartCommands());
    }

    @Test
    void testPerServiceLockingSequence() {
        String backendId = "svc-backend";
        String frontendId = "svc-frontend";

        ServiceConfig backendConfig = new ServiceConfig();
        backendConfig.setServiceId(backendId);
        backendConfig.setStartCommand("java -jar app.jar");

        ServiceConfig frontendConfig = new ServiceConfig();
        frontendConfig.setServiceId(frontendId);
        frontendConfig.setStartCommand("npm run start");

        assertEquals("java -jar app.jar", backendConfig.getStartCommand());
        assertEquals("npm run start", frontendConfig.getStartCommand());

        RuntimeAuthority.setBuildCompleted(backendId, true);

        assertThrows(RuntimeAuthorityViolationException.class, backendConfig::getStartCommand);
        assertEquals("npm run start", frontendConfig.getStartCommand());

        RuntimeAuthority.setBuildCompleted(frontendId, true);

        assertThrows(RuntimeAuthorityViolationException.class, frontendConfig::getStartCommand);
    }

    @Test
    void testPerServiceBuildPlanLocking() {
        String serviceId = "svc-python";
        BuildPlan plan = BuildPlan.builder()
                .serviceId(serviceId)
                .strategy("PYTHON")
                .baseImage("python:3.12")
                .devCommand("python manage.py runserver")
                .build();

        assertEquals("python manage.py runserver", plan.getStartCommand());

        RuntimeAuthority.setBuildCompleted(serviceId, true);

        assertThrows(RuntimeAuthorityViolationException.class, plan::getStartCommand);
    }

    @Test
    void testGlobalLockFallback() {
        ServiceConfig config = new ServiceConfig();
        config.setStartCommand("python manage.py runserver");

        assertEquals("python manage.py runserver", config.getStartCommand());

        RuntimeAuthority.setBuildCompleted(true);

        assertThrows(RuntimeAuthorityViolationException.class, config::getStartCommand);
    }
}
