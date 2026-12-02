package com.autopilot;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.contract.*;
import com.autopilot.service.deployment.validation.RuntimeLaunchContractViolationException;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class V53UniversalRuntimeLaunchTest {

    // Helper subclass to mock Docker commands
    static class MockContainerSelfVerificationEngine extends ContainerSelfVerificationEngine {
        private final Map<String, Boolean> probedExecutables = new HashMap<>();
        private ContainerInspectionResult mockedInspectionResult;

        public void setProbed(String exec, boolean exists) {
            probedExecutables.put(exec, exists);
        }

        public void setMockedInspection(ContainerInspectionResult inspection) {
            this.mockedInspectionResult = inspection;
        }

        @Override
        protected ContainerInspectionResult inspectImage(String imageName) {
            return mockedInspectionResult;
        }

        @Override
        protected boolean probeExecutable(String imageName, String executable) {
            return probedExecutables.getOrDefault(executable, false);
        }

        @Override
        protected boolean verifyDirectoryExists(String imageName, String dir) {
            return true;
        }

        @Override
        protected boolean verifyFileExists(String imageName, String workingDir, String file) {
            return true;
        }

        @Override
        protected boolean runSmokeTest(String imageName, String smokeCmd) {
            return true;
        }
    }

    @Test
    void testReactNginxRuntimeClassificationAndDecoupling() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("nginx", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "react-nginx-image",
                List.of("/docker-entrypoint.sh"),
                List.of("nginx", "-g", "daemon off;"),
                "/usr/share/nginx/html",
                Map.of("80/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("react");
        service.setLanguage("javascript");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("react-nginx-image", service);
        assertNotNull(report);
        assertFalse(report.isFailed());

        RuntimeExecutionContract contract = report.getContract();
        assertNotNull(contract);
        assertEquals("nginx", contract.getResolvedExecutable());
        assertEquals("Node runtime", contract.getBuildRuntime());
        assertEquals("Nginx runtime", contract.getImageRuntime());
        assertEquals("Nginx runtime", contract.getDeploymentRuntime());

        // Verify Docker run command builder decouples and does NOT append startup commands
        String runCmd = DockerRunCommandBuilder.buildRunCommand(
                contract,
                "react-nginx-image",
                "react-container",
                List.of(),
                8080,
                80,
                null,
                "TEST"
        );
        // Ensure no start command or serve is appended
        assertFalse(runCmd.contains("serve"));
        assertFalse(runCmd.contains("npm"));
        assertTrue(runCmd.endsWith("react-nginx-image"));
    }

    @Test
    void testReactIllegalOverrideThrowsViolationException() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("nginx", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "react-nginx-image",
                List.of("/docker-entrypoint.sh"),
                List.of("nginx", "-g", "daemon off;"),
                "/usr/share/nginx/html",
                Map.of("80/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("react");
        service.setLanguage("javascript");
        // Set startCommand to illegal python override on Nginx
        service.setStartCommand("python manage.py runserver");

        assertThrows(RuntimeLaunchContractViolationException.class, () -> {
            engine.verify("react-nginx-image", service);
        });
    }

    @Test
    void testNextExportRuntimeClassification() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("nginx", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "next-export-image",
                List.of("/docker-entrypoint.sh"),
                List.of("nginx", "-g", "daemon off;"),
                "/usr/share/nginx/html",
                Map.of("80/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("next");
        service.setLanguage("javascript");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("next-export-image", service);
        assertNotNull(report);
        assertEquals("nginx", report.getContract().getResolvedExecutable());
    }

    @Test
    void testNextSSRRuntimeClassification() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("node", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "next-ssr-image",
                List.of("node"),
                List.of("server.js"),
                "/app",
                Map.of("3000/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("next");
        service.setLanguage("javascript");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("next-ssr-image", service);
        assertNotNull(report);
        assertEquals("node", report.getContract().getResolvedExecutable());
    }

    @Test
    void testDjangoRuntimeClassification() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("python3", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "django-image",
                List.of("python3"),
                List.of("manage.py", "runserver"),
                "/app",
                Map.of("8000/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("django");
        service.setLanguage("python");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("django-image", service);
        assertNotNull(report);
        assertEquals("python3", report.getContract().getResolvedExecutable());
    }

    @Test
    void testSpringBootRuntimeClassification() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("java", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "springboot-image",
                List.of("java"),
                List.of("-jar", "app.jar"),
                "/app",
                Map.of("8080/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("spring-boot");
        service.setLanguage("java");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("springboot-image", service);
        assertNotNull(report);
        assertEquals("java", report.getContract().getResolvedExecutable());
    }

    @Test
    void testGoRuntimeClassification() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("./server", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "go-image",
                List.of("./server"),
                List.of(),
                "/app",
                Map.of("8080/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("go");
        service.setLanguage("go");
        service.setStartCommand(null);

        ContainerVerificationReport report = engine.verify("go-image", service);
        assertNotNull(report);
        assertEquals("./server", report.getContract().getResolvedExecutable());
    }

    @Test
    void testExecutionContractImmutability() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("node")
                .workingDirectory("/app")
                .framework("next")
                .startupCommand("node server.js")
                .buildRuntime("Node runtime")
                .imageRuntime("Node runtime")
                .deploymentRuntime("Node runtime")
                .build();

        contract.lock();
        assertThrows(com.autopilot.service.deployment.validation.RuntimeLaunchContractViolationException.class, () -> {
            contract.setStartupCommand(List.of("node", "different.js"));
        });
    }

    @Test
    void testThreeStageRuntimeModelValidationIntegrity() {
        // 1. Same build and image runtimes, no override: passes
        assertDoesNotThrow(() -> {
            com.autopilot.service.deployment.validation.RuntimeLaunchContractValidator.validate(
                    "Node runtime", "Node runtime", "Node runtime", null
            );
        });

        // 2. Different build and image runtime (static spa: node compiled, nginx deployed): passes
        assertDoesNotThrow(() -> {
            com.autopilot.service.deployment.validation.RuntimeLaunchContractValidator.validate(
                    "Node runtime", "Nginx runtime", "Nginx runtime", null
            );
        });

        // 3. Different build and image runtime, but deployment overrides with invalid command: fails
        assertThrows(RuntimeLaunchContractViolationException.class, () -> {
            com.autopilot.service.deployment.validation.RuntimeLaunchContractValidator.validate(
                    "Node runtime", "Nginx runtime", "Node runtime", "serve -s dist"
            );
        });
    }

    @Test
    void testPostBuildStartupCommandEnforcements() {
        // 1. React -> Nginx
        RuntimeExecutionContract reactContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("nginx")
                .resolvedEntrypoint(List.of("/docker-entrypoint.sh"))
                .resolvedCmd(List.of("nginx", "-g", "daemon off;"))
                .workingDirectory("/usr/share/nginx/html")
                .framework("react")
                .startupCommand("nginx -g 'daemon off;'")
                .buildRuntime("Node runtime")
                .imageRuntime("Nginx runtime")
                .deploymentRuntime("Nginx runtime")
                .build();

        String reactCmd = DockerRunCommandBuilder.buildRunCommand(
                reactContract, "react-nginx-image", "react-container", List.of(), 80, 80, null, "TEST"
        );
        assertTrue(reactCmd.endsWith("react-nginx-image"), "Should not append startup command, letting Docker use image metadata");
        assertFalse(reactCmd.contains("serve"));

        // 2. Vue -> Nginx
        RuntimeExecutionContract vueContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("nginx")
                .resolvedEntrypoint(List.of("/docker-entrypoint.sh"))
                .resolvedCmd(List.of("nginx", "-g", "daemon off;"))
                .workingDirectory("/usr/share/nginx/html")
                .framework("vue")
                .startupCommand("nginx -g 'daemon off;'")
                .buildRuntime("Node runtime")
                .imageRuntime("Nginx runtime")
                .deploymentRuntime("Nginx runtime")
                .build();

        String vueCmd = DockerRunCommandBuilder.buildRunCommand(
                vueContract, "vue-nginx-image", "vue-container", List.of(), 80, 80, null, "TEST"
        );
        assertTrue(vueCmd.endsWith("vue-nginx-image"));

        // 3. Angular -> Nginx
        RuntimeExecutionContract angularContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("nginx")
                .resolvedEntrypoint(List.of("/docker-entrypoint.sh"))
                .resolvedCmd(List.of("nginx", "-g", "daemon off;"))
                .workingDirectory("/usr/share/nginx/html")
                .framework("angular")
                .startupCommand("nginx -g 'daemon off;'")
                .buildRuntime("Node runtime")
                .imageRuntime("Nginx runtime")
                .deploymentRuntime("Nginx runtime")
                .build();

        String angularCmd = DockerRunCommandBuilder.buildRunCommand(
                angularContract, "angular-nginx-image", "angular-container", List.of(), 80, 80, null, "TEST"
        );
        assertTrue(angularCmd.endsWith("angular-nginx-image"));

        // 4. Django (Python)
        RuntimeExecutionContract djangoContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python3")
                .resolvedEntrypoint(List.of("python3"))
                .resolvedCmd(List.of("manage.py", "runserver"))
                .workingDirectory("/app")
                .framework("django")
                .startupCommand("python3 manage.py runserver")
                .buildRuntime("Python runtime")
                .imageRuntime("Python runtime")
                .deploymentRuntime("Python runtime")
                .build();

        String djangoCmd = DockerRunCommandBuilder.buildRunCommand(
                djangoContract, "django-image", "django-container", List.of(), 8000, 8000, null, "TEST"
        );
        assertTrue(djangoCmd.endsWith("django-image"));

        // 5. Spring Boot (Java)
        RuntimeExecutionContract springContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("java")
                .resolvedEntrypoint(List.of("java"))
                .resolvedCmd(List.of("-jar", "app.jar"))
                .workingDirectory("/app")
                .framework("spring-boot")
                .startupCommand("java -jar app.jar")
                .buildRuntime("Java runtime")
                .imageRuntime("Java runtime")
                .deploymentRuntime("Java runtime")
                .build();

        String springCmd = DockerRunCommandBuilder.buildRunCommand(
                springContract, "spring-image", "spring-container", List.of(), 8080, 8080, null, "TEST"
        );
        assertTrue(springCmd.endsWith("spring-image"));

        // 6. Go
        RuntimeExecutionContract goContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("./server")
                .resolvedEntrypoint(List.of("./server"))
                .resolvedCmd(List.of())
                .workingDirectory("/app")
                .framework("go")
                .startupCommand("./server")
                .buildRuntime("Go runtime")
                .imageRuntime("Go runtime")
                .deploymentRuntime("Go runtime")
                .build();

        String goCmd = DockerRunCommandBuilder.buildRunCommand(
                goContract, "go-image", "go-container", List.of(), 8080, 8080, null, "TEST"
        );
        assertTrue(goCmd.endsWith("go-image"));

        // 7. Rust
        RuntimeExecutionContract rustContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("./app")
                .resolvedEntrypoint(List.of("./app"))
                .resolvedCmd(List.of())
                .workingDirectory("/app")
                .framework("rust")
                .startupCommand("./app")
                .buildRuntime("Rust runtime")
                .imageRuntime("Rust runtime")
                .deploymentRuntime("Rust runtime")
                .build();

        String rustCmd = DockerRunCommandBuilder.buildRunCommand(
                rustContract, "rust-image", "rust-container", List.of(), 8080, 8080, null, "TEST"
        );
        assertTrue(rustCmd.endsWith("rust-image"));

        // 8. Assert that trying to append an illegal command override fails
        RuntimeExecutionContract illegalContract = RuntimeExecutionContract.builder()
                .resolvedExecutable("nginx")
                .resolvedEntrypoint(List.of())
                .resolvedCmd(List.of())
                .workingDirectory("/usr/share/nginx/html")
                .framework("react")
                .startupCommand("npx serve -s dist") // Illegal
                .buildRuntime("Node runtime")
                .imageRuntime("Nginx runtime")
                .deploymentRuntime("Node runtime")
                .build();

        assertThrows(IllegalStateException.class, () -> {
            DockerRunCommandBuilder.buildRunCommand(
                    illegalContract, "react-nginx-image", "react-container", List.of(), 80, 80, null, "TEST"
            );
        });
    }

    @Test
    void testOciImageCmdInvariantsForFrameworks() {
        // 1. Django (Python)
        com.autopilot.analyzer.model.FrameworkMetadata djangoMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("django-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.DJANGO)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.PYTHON)
                .packageManager(com.autopilot.analyzer.model.PackageManager.PIP)
                .startCommand("DJANGO_SETTINGS_MODULE=backend.settings python manage.py migrate --noinput && python manage.py collectstatic --noinput && uvicorn backend.asgi:application --host 0.0.0.0 --port 8000")
                .port(8000)
                .build();
        String djangoDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.PythonRuntimeStrategy().generateDockerfile(djangoMetadata);
        String cmdLine = java.util.Arrays.stream(djangoDockerfile.split("\n"))
                .filter(line -> line.trim().startsWith("CMD") || line.trim().startsWith("ENTRYPOINT"))
                .findFirst()
                .orElse("");
        // Assert: CMD contains "python", "-m", "uvicorn", but NOT migrate, collectstatic, &&
        assertTrue(cmdLine.contains("python") && cmdLine.contains("-m") && cmdLine.contains("uvicorn"));
        assertFalse(cmdLine.contains("migrate"));
        assertFalse(cmdLine.contains("collectstatic"));
        assertFalse(cmdLine.contains("&&"));

        // 2. React (Static)
        com.autopilot.analyzer.model.FrameworkMetadata reactMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("react-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.REACT_VITE)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.STATIC)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NPM)
                .port(80)
                .build();
        String reactDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.StaticSiteRuntimeStrategy().generateDockerfile(reactMetadata);
        assertTrue(reactDockerfile.contains("CMD [\"nginx\""));

        // 3. Spring Boot (Java)
        com.autopilot.analyzer.model.FrameworkMetadata springMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("spring-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.SPRING_BOOT)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.JAVA_JAR)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NONE)
                .port(8080)
                .build();
        String springDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.JavaJarRuntimeStrategy().generateDockerfile(springMetadata);
        assertTrue(springDockerfile.contains("CMD [\"java\", \"-jar\", \"app.jar\"]"));

        // 4. Laravel (PHP)
        com.autopilot.analyzer.model.FrameworkMetadata laravelMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("laravel-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.LARAVEL)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.PHP)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NONE)
                .port(8000)
                .build();
        String laravelDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.PhpRuntimeStrategy().generateDockerfile(laravelMetadata);
        assertTrue(laravelDockerfile.contains("CMD [\"php-fpm\"]"));

        // 5. Rails (Ruby)
        com.autopilot.analyzer.model.FrameworkMetadata railsMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("rails-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.RUBY_ON_RAILS)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.RUBY_ON_RAILS)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NONE)
                .port(3000)
                .build();
        String railsDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.RubyOnRailsRuntimeStrategy().generateDockerfile(railsMetadata);
        assertTrue(railsDockerfile.contains("CMD [\"puma\"]"));

        // 6. Go
        com.autopilot.analyzer.model.FrameworkMetadata goMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("go-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.GO)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.GO_BINARY)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NONE)
                .port(8080)
                .build();
        String goDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.GoBinaryRuntimeStrategy().generateDockerfile(goMetadata);
        assertTrue(goDockerfile.contains("CMD [\"./server\"]"));

        // 7. Rust
        com.autopilot.analyzer.model.FrameworkMetadata rustMetadata = com.autopilot.analyzer.model.FrameworkMetadata.builder()
                .name("rust-app")
                .frameworkType(com.autopilot.analyzer.model.FrameworkType.RUST)
                .runtimeType(com.autopilot.analyzer.model.RuntimeType.RUST_BINARY)
                .packageManager(com.autopilot.analyzer.model.PackageManager.NONE)
                .port(8080)
                .build();
        String rustDockerfile = new com.autopilot.service.deployment.strategies.RuntimeStrategies.RustBinaryRuntimeStrategy().generateDockerfile(rustMetadata);
        assertTrue(rustDockerfile.contains("CMD [\"./app\"]"));
    }

    @Test
    void testSemanticOciCommandValidation() {
        // PASS CMD ["nginx","-g","daemon off;"]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("nginx")
                    .resolvedCmd(List.of("nginx", "-g", "daemon off;"))
                    .framework("react")
                    .workingDirectory("/app")
                    .build();
        });

        // PASS CMD ["python","-m","uvicorn",...]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("python")
                    .resolvedCmd(List.of("python", "-m", "uvicorn", "backend.asgi:application"))
                    .framework("django")
                    .workingDirectory("/app")
                    .build();
        });

        // FAIL CMD ["python","manage.py","migrate","&&","uvicorn"]
        assertThrows(com.autopilot.service.deployment.validation.DeploymentContractViolationException.class, () -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("python")
                    .resolvedCmd(List.of("python", "manage.py", "migrate", "&&", "uvicorn"))
                    .framework("django")
                    .workingDirectory("/app")
                    .build();
        });

        // FAIL CMD ["node","server.js","&&","npm"]
        assertThrows(com.autopilot.service.deployment.validation.DeploymentContractViolationException.class, () -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("node")
                    .resolvedCmd(List.of("node", "server.js", "&&", "npm"))
                    .framework("node")
                    .workingDirectory("/app")
                    .build();
        });

        // PASS CMD ["java","-jar","app.jar"]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("java")
                    .resolvedCmd(List.of("java", "-jar", "app.jar"))
                    .framework("springboot")
                    .workingDirectory("/app")
                    .build();
        });

        // PASS CMD ["dotnet","App.dll"]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("dotnet")
                    .resolvedCmd(List.of("dotnet", "App.dll"))
                    .framework("dotnet")
                    .workingDirectory("/app")
                    .build();
        });

        // PASS CMD ["gunicorn","config.wsgi:application"]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("gunicorn")
                    .resolvedCmd(List.of("gunicorn", "config.wsgi:application"))
                    .framework("django")
                    .workingDirectory("/app")
                    .build();
        });

        // PASS Shell process with operators: CMD ["bash","-c","python migrate && uvicorn"]
        assertDoesNotThrow(() -> {
            RuntimeExecutionContract.builder()
                    .resolvedExecutable("bash")
                    .resolvedCmd(List.of("bash", "-c", "python migrate && uvicorn"))
                    .framework("django")
                    .workingDirectory("/app")
                    .build();
        });
    }

    @Test
    void testDjangoNestedProjectRootWorkingDirectoryPropagation() {
        MockContainerSelfVerificationEngine engine = new MockContainerSelfVerificationEngine();
        engine.setProbed("python", true);

        ContainerInspectionResult inspection = new ContainerInspectionResult(
                "django-nested-image",
                List.of(),
                List.of("python", "-m", "uvicorn", "social.asgi:application", "--host", "0.0.0.0", "--port", "8000"),
                "/app",
                Map.of("8000/tcp", ""),
                List.of(),
                10000L, "amd64", "linux"
        );
        engine.setMockedInspection(inspection);

        ServiceConfig service = new ServiceConfig();
        service.setFramework("django");
        service.setLanguage("python");
        service.setStartCommand("python -m uvicorn social.asgi:application --host 0.0.0.0 --port 8000");

        com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract startContract =
                com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract.builder()
                .framework(com.autopilot.service.deployment.v5.runtime.startup.Framework.DJANGO)
                .runtime(com.autopilot.service.deployment.v5.runtime.startup.Runtime.PYTHON)
                .workingDirectory("/app/src")
                .executable("python")
                .arguments(List.of("-m", "uvicorn", "social.asgi:application", "--host", "0.0.0.0", "--port", "8000"))
                .environment(new HashMap<>())
                .startupStrategy(com.autopilot.service.deployment.v5.runtime.startup.StartupStrategy.RUN)
                .shutdownStrategy(com.autopilot.service.deployment.v5.runtime.startup.ShutdownStrategy.SIGTERM)
                .healthStrategy(com.autopilot.service.deployment.v5.runtime.startup.HealthStrategy.HTTP_GET)
                .migrationStrategy(com.autopilot.service.deployment.v5.runtime.startup.MigrationStrategy.DJANGO_MIGRATE)
                .verificationStrategy(com.autopilot.service.deployment.v5.runtime.startup.VerificationStrategy.HTTP_PING)
                .shellExecution(false)
                .build();

        com.autopilot.service.deployment.v5.runtime.python.PythonRuntimeContext pyCtx =
                com.autopilot.service.deployment.v5.runtime.python.PythonRuntimeContext.builder()
                .framework("django")
                .resolvedPythonExecutable("python")
                .resolvedProjectRoot("/app/src")
                .resolvedStartCommand("python -m uvicorn social.asgi:application --host 0.0.0.0 --port 8000")
                .resolvedContainerPort(8000)
                .environment(new HashMap<>())
                .executionContract(startContract)
                .build();
        service.setPythonRuntimeContext(pyCtx);

        ContainerVerificationReport report = engine.verify("django-nested-image", service);
        assertNotNull(report);
        assertFalse(report.isFailed());

        RuntimeExecutionContract contract = report.getContract();
        assertNotNull(contract);
        assertEquals("/app/src", contract.getWorkingDirectory());
        assertEquals("/app/src", contract.getApplicationRoot());

        // Verify Docker run command builder correctly appends working directory -w /app/src
        String runCmd = DockerRunCommandBuilder.buildRunCommand(
                contract,
                "django-nested-image",
                "django-container",
                List.of(),
                8000,
                8000,
                null,
                "TEST"
        );
        assertTrue(runCmd.contains(" -w /app/src "));
    }
}
