package com.autopilot.service.deployment.validation;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.adapter.*;
import com.autopilot.service.deployment.production.engine.*;
import com.autopilot.service.deployment.production.validator.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class DeploymentReadinessValidatorTest {

    @TempDir
    Path tempDir;

    private UniversalConfigurationResolutionEngine resolutionEngine;
    private ProductionReadinessEngine readinessEngine;
    private DeploymentValidationEngine validationEngine;
    private DeploymentContext context;
    private DependencyGraph dummyGraph;

    @BeforeEach
    public void setUp() {
        // Instantiate adapters
        List<FrameworkConfigurationAdapter> adapters = List.of(
                new DjangoConfigurationAdapter(),
                new SpringConfigurationAdapter(),
                new GenericConfigurationAdapter()
        );
        resolutionEngine = new UniversalConfigurationResolutionEngine(adapters);

        // Instantiate capability-driven validators
        List<ProductionReadinessValidator> validators = List.of(
                new HostProductionValidator(),
                new ReverseProxyProductionValidator(),
                new DatabaseProductionValidator(),
                new SecretProductionValidator(),
                new SecurityProductionValidator(),
                new CorsProductionValidator(),
                new HttpProductionValidator()
        );
        readinessEngine = new ProductionReadinessEngine(validators);

        // DeploymentValidationEngine delegates to resolutionEngine and readinessEngine
        validationEngine = new DeploymentValidationEngine(List.of(), resolutionEngine, readinessEngine);

        context = new DefaultDeploymentContext("15.207.85.110", null, "/", "production");
        dummyGraph = new DependencyGraph(null, Set.of());
    }

    @Test
    public void testDjangoValidator_EmptyAllowedHosts() throws IOException {
        Path settingsFile = tempDir.resolve("settings.py");
        Files.writeString(settingsFile, "ALLOWED_HOSTS = []\nDEBUG = True\nCSRF_TRUSTED_ORIGINS = []");

        ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                FrameworkType.DJANGO, 8000, new HashMap<>(), new HashMap<>(), new HashMap<>(), tempDir.toString());

        ImmutableEnvironmentContract env = ImmutableEnvironmentContract.freeze(new HashMap<>(), "DJANGO");
        ResolvedDeploymentContract resolvedContract = new ResolvedDeploymentContract(
                Map.of("django", env), Set.of("DJANGO"), Set.of(), Set.of()
        );

        ValidationReport report = validationEngine.validate(context, blueprint, env, dummyGraph, resolvedContract);
        assertNotNull(report);

        // Assertions: Should find errors for ALLOWED_HOSTS = [] and secrets, and warning for DEBUG = True
        long errorsCount = report.getFindings().stream()
                .filter(f -> f.getSeverity() == ValidationReport.Severity.ERROR)
                .count();
        assertTrue(errorsCount >= 2, "Should report at least 2 errors (hosts, secrets).");

        long warningsCount = report.getFindings().stream()
                .filter(f -> f.getSeverity() == ValidationReport.Severity.WARNING)
                .count();
        assertTrue(warningsCount >= 1, "Should report debug mode warning.");
    }

    @Test
    public void testSpringBootValidator_HardcodedLocalhost() throws IOException {
        Path propertiesFile = tempDir.resolve("application.properties");
        Files.writeString(propertiesFile, "spring.datasource.url=jdbc:mysql://localhost:3306/mydb\nspring.profiles.active=dev");

        ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                FrameworkType.SPRING_BOOT, 8080, new HashMap<>(), new HashMap<>(), new HashMap<>(), tempDir.toString());

        ImmutableEnvironmentContract env = ImmutableEnvironmentContract.freeze(new HashMap<>(), "SPRING_BOOT");
        ResolvedDeploymentContract resolvedContract = new ResolvedDeploymentContract(
                Map.of("springboot", env), Set.of("SPRING_BOOT"), Set.of("MYSQL"), Set.of()
        );

        ValidationReport report = validationEngine.validate(context, blueprint, env, dummyGraph, resolvedContract);
        assertNotNull(report);

        // Assertions: Should find hardcoded localhost datasource error and dev profile warning
        long errorsCount = report.getFindings().stream()
                .filter(f -> f.getSeverity() == ValidationReport.Severity.ERROR)
                .count();
        assertEquals(1, errorsCount, "Should report database error.");

        long warningsCount = report.getFindings().stream()
                .filter(f -> f.getSeverity() == ValidationReport.Severity.WARNING)
                .count();
        assertTrue(warningsCount >= 1, "Should report active profile/debug warning.");
    }

    @Test
    public void testGenericValidator_InvalidPortAndPlaceholders() {
        Map<String, String> envMap = new HashMap<>();
        envMap.put("SECRET_KEY", "TODO_YOUR_SECRET_HERE");
        envMap.put("DATABASE_URL", "postgres://localhost:5432/db");

        ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                FrameworkType.GENERIC, 0, new HashMap<>(), new HashMap<>(), envMap, tempDir.toString());

        ImmutableEnvironmentContract env = ImmutableEnvironmentContract.freeze(envMap, "GENERIC");
        ResolvedDeploymentContract resolvedContract = new ResolvedDeploymentContract(
                Map.of("generic", env), Set.of("GENERIC"), Set.of("POSTGRESQL"), Set.of()
        );

        ValidationReport report = validationEngine.validate(context, blueprint, env, dummyGraph, resolvedContract);
        assertNotNull(report);

        long errorsCount = report.getFindings().stream()
                .filter(f -> f.getSeverity() == ValidationReport.Severity.ERROR)
                .count();
        // With generic validator, the database url can be validated, the secret placeholder can be validated, and port 0 is an error.
        assertTrue(errorsCount >= 2, "Should report errors for port and database/secret issues.");
    }
}
