package com.autopilot;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.startup.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class UniversalExecutionPlatformRegressionTest {

    private final ExecutionContractResolver resolver = new ExecutionContractResolver();

    @Test
    @DisplayName("ExecutionContractResolver — Spring Boot and Spring resolution")
    void testSpringResolution() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("SPRING_BOOT");
        config.setLanguage("java");
        config.setPort(8080);
        config.setServiceId("spring-svc");

        ExecutionContract contract = resolver.resolve(config);
        assertEquals(Framework.SPRING_BOOT, contract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.JAVA, contract.getRuntime());
        assertEquals("java", contract.getExecutable());
        assertTrue(contract.getArguments().contains("app.jar"));
        assertEquals("production", contract.getEnvironment().get("SPRING_PROFILES_ACTIVE"));
        assertEquals(MigrationStrategy.SPRING_MIGRATE, contract.getMigrationStrategy());
    }

    @Test
    @DisplayName("ExecutionContractResolver — Django resolution")
    void testDjangoResolution() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("DJANGO");
        config.setLanguage("python");
        config.setPort(8000);
        config.setServiceId("django-svc");

        ExecutionContract contract = resolver.resolve(config);
        assertEquals(Framework.DJANGO, contract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.PYTHON, contract.getRuntime());
        assertEquals("python", contract.getExecutable());
        assertTrue(contract.getArguments().contains("manage.py"));
        assertEquals("backend.settings", contract.getEnvironment().get("DJANGO_SETTINGS_MODULE"));
        assertEquals(MigrationStrategy.DJANGO_MIGRATE, contract.getMigrationStrategy());
    }

    @Test
    @DisplayName("ExecutionContractResolver — FastAPI resolution")
    void testFastApiResolution() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("FASTAPI");
        config.setLanguage("python");
        config.setPort(8000);
        config.setServiceId("fastapi-svc");

        ExecutionContract contract = resolver.resolve(config);
        assertEquals(Framework.FASTAPI, contract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.PYTHON, contract.getRuntime());
        assertEquals("uvicorn", contract.getExecutable());
        assertTrue(contract.getArguments().contains("main:app"));
    }

    @Test
    @DisplayName("ExecutionContractResolver — Node/Express/NestJS/NextJS resolution")
    void testNodeFrameworksResolution() {
        // Express
        ServiceConfig express = new ServiceConfig();
        express.setFramework("EXPRESS");
        express.setLanguage("javascript");
        ExecutionContract expressContract = resolver.resolve(express);
        assertEquals(Framework.EXPRESS, expressContract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.NODE, expressContract.getRuntime());
        assertEquals("node", expressContract.getExecutable());

        // NestJS
        ServiceConfig nest = new ServiceConfig();
        nest.setFramework("NESTJS");
        nest.setLanguage("typescript");
        ExecutionContract nestContract = resolver.resolve(nest);
        assertEquals(Framework.NESTJS, nestContract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.NODE, nestContract.getRuntime());

        // Next.js
        ServiceConfig next = new ServiceConfig();
        next.setFramework("NEXTJS");
        next.setLanguage("typescript");
        ExecutionContract nextContract = resolver.resolve(next);
        assertEquals(Framework.NEXTJS, nextContract.getFramework());
        assertEquals(com.autopilot.service.deployment.v5.runtime.startup.Runtime.NODE, nextContract.getRuntime());
    }

    @Test
    @DisplayName("ExecutionContractResolver — Static/Frontend resolution (React/Vue/Nuxt/Angular)")
    void testStaticFrameworksResolution() {
        for (String fw : List.of("REACT", "VUE", "NUXT", "ANGULAR")) {
            ServiceConfig config = new ServiceConfig();
            config.setFramework(fw);
            config.setLanguage("javascript");
            ExecutionContract contract = resolver.resolve(config);
            assertEquals("nginx", contract.getExecutable());
            assertEquals(VerificationStrategy.HTTP_PING, contract.getVerificationStrategy());
        }
    }

    @Test
    @DisplayName("ExecutionContractResolver — Go/Rust/Dotnet/PHP/Ruby/Micronaut/Quarkus resolution")
    void testOtherFrameworksResolution() {
        // Go
        ServiceConfig go = new ServiceConfig();
        go.setFramework("GO");
        go.setLanguage("go");
        assertEquals("./server", resolver.resolve(go).getExecutable());

        // Rust
        ServiceConfig rust = new ServiceConfig();
        rust.setFramework("RUST");
        rust.setLanguage("rust");
        assertEquals("./application", resolver.resolve(rust).getExecutable());

        // Dotnet
        ServiceConfig dotnet = new ServiceConfig();
        dotnet.setFramework("DOTNET");
        dotnet.setLanguage("c#");
        assertEquals("dotnet", resolver.resolve(dotnet).getExecutable());

        // PHP
        ServiceConfig php = new ServiceConfig();
        php.setFramework("PHP");
        php.setLanguage("php");
        assertEquals("php", resolver.resolve(php).getExecutable());

        // Ruby
        ServiceConfig ruby = new ServiceConfig();
        ruby.setFramework("RUBY");
        ruby.setLanguage("ruby");
        assertEquals("bundle", resolver.resolve(ruby).getExecutable());

        // Quarkus
        ServiceConfig quarkus = new ServiceConfig();
        quarkus.setFramework("QUARKUS");
        quarkus.setLanguage("java");
        assertEquals(Framework.QUARKUS, resolver.resolve(quarkus).getFramework());

        // Micronaut
        ServiceConfig micronaut = new ServiceConfig();
        micronaut.setFramework("MICRONAUT");
        micronaut.setLanguage("java");
        assertEquals(Framework.MICRONAUT, resolver.resolve(micronaut).getFramework());
    }

    @Test
    @DisplayName("ExecutionContract — Invariants Validation Checks")
    void testExecutionContractInvariants() {
        // Reject empty executable
        assertThrows(InvalidProcessLaunchSpecificationException.class, () ->
            ExecutionContract.builder()
                .executable("")
                .workingDirectory("/app")
                .build()
        );

        // Reject executable containing '='
        assertThrows(InvalidProcessLaunchSpecificationException.class, () ->
            ExecutionContract.builder()
                .executable("ENV=val")
                .workingDirectory("/app")
                .build()
        );

        // Reject arguments containing env assignments
        assertThrows(InvalidProcessLaunchSpecificationException.class, () ->
            ExecutionContract.builder()
                .executable("python")
                .argument("manage.py")
                .argument("PORT=8000")
                .workingDirectory("/app")
                .build()
        );

        // Reject empty working directory
        assertThrows(InvalidProcessLaunchSpecificationException.class, () ->
            ExecutionContract.builder()
                .executable("python")
                .workingDirectory("")
                .build()
        );
    }

    @Test
    @DisplayName("ExecutionContractResolver — Start command override with leading env vars is parsed correctly")
    void testStartCommandOverrideWithLeadingEnv() {
        ServiceConfig config = new ServiceConfig();
        config.setFramework("DJANGO");
        config.setLanguage("python");
        config.setPort(8000);
        config.setStartCommand("DJANGO_SETTINGS_MODULE=backend.settings PORT=8000 python manage.py migrate");

        ExecutionContract contract = resolver.resolve(config);
        assertEquals("python", contract.getExecutable());
        assertEquals("backend.settings", contract.getEnvironment().get("DJANGO_SETTINGS_MODULE"));
        assertEquals("8000", contract.getEnvironment().get("PORT"));
        assertTrue(contract.getArguments().contains("manage.py"));
        assertTrue(contract.getArguments().contains("migrate"));
    }

    @Test
    @DisplayName("FrameworkMetadata — Start command is cleaned and environment variables extracted during construction")
    void testFrameworkMetadataStartCommandCleaning() {
        com.autopilot.analyzer.model.FrameworkMetadata metadata = new com.autopilot.analyzer.model.FrameworkMetadata(
            "django-test",
            com.autopilot.analyzer.model.FrameworkType.DJANGO,
            com.autopilot.analyzer.model.RuntimeType.PYTHON,
            com.autopilot.analyzer.model.PackageManager.PIP,
            "pip install -r requirements.txt",
            "DJANGO_SETTINGS_MODULE=backend.settings PORT=8000 python manage.py runserver",
            "dist",
            8000,
            "/health",
            "python",
            "3.10",
            false,
            new HashMap<>(),
            "/app"
        );

        assertEquals("python manage.py runserver", metadata.getStartCommand());
        assertEquals("backend.settings", metadata.getEnvironmentVariables().get("DJANGO_SETTINGS_MODULE"));
        assertEquals("8000", metadata.getEnvironmentVariables().get("PORT"));
    }
}
