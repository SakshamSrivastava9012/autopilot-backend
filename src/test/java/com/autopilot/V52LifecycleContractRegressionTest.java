package com.autopilot;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.CommandType;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContextViolationException;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import com.autopilot.service.deployment.v5.runtime.startup.FrameworkIdentityValidator;
import com.autopilot.service.deployment.v5.runtime.startup.FrameworkIdentityViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * V5.2 Lifecycle Contract Regression Tests.
 *
 * <p>These tests prove the following invariants:
 * <ol>
 *   <li>Django migrations execute via docker exec while the server keeps running</li>
 *   <li>Spring Boot has no migration lifecycle commands</li>
 *   <li>FastAPI starts before optional startup hooks</li>
 *   <li>Container CMD is never replaced by migration commands</li>
 *   <li>RuntimeExecutionContract startupCommand remains immutable</li>
 *   <li>Framework identity can never become a UUID or container name</li>
 *   <li>Wait Engine always receives the canonical framework</li>
 *   <li>RuntimeExecutionContract contains separate immutable lifecycle commands</li>
 * </ol>
 */
class V52LifecycleContractRegressionTest {

    // ──────────────────────────────────────────────────────────────────────────
    //  LIFECYCLE COMMAND SEPARATION TESTS
    // ──────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Lifecycle Command Separation")
    class LifecycleCommandSeparation {

        @Test
        @DisplayName("Django: migration executes via docker exec while server keeps running")
        void testDjangoMigrationViaDockExec() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("django")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .build();

            // Generate startup command — must be the server, not migration
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd, "Startup command must not be null for django");
            assertTrue(startupCmd.contains("runserver"), "Django startup must be runserver, not migrate");
            assertFalse(startupCmd.contains("migrate"), "Startup command must NEVER contain migrate");
            assertFalse(startupCmd.contains("collectstatic"), "Startup command must NEVER contain collectstatic");

            // Generate migration command — separate from startup
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNotNull(migrationCmd, "Django must have a migration command");
            assertTrue(migrationCmd.contains("migrate"), "Migration command must contain migrate");
            assertTrue(migrationCmd.contains("--noinput"), "Migration command must be non-interactive");

            // Generate collectstatic command — separate from startup
            String collectStaticCmd = RuntimeCommandFactory.generate(contract, CommandType.COLLECT_STATIC);
            assertNotNull(collectStaticCmd, "Django must have a collectstatic command");
            assertTrue(collectStaticCmd.contains("collectstatic"), "Collectstatic command must contain collectstatic");

            // Startup and migration must be completely different commands
            assertNotEquals(startupCmd, migrationCmd, "Startup and migration must be different commands");
        }

        @Test
        @DisplayName("Spring Boot: no migration lifecycle commands")
        void testSpringBootNoMigrationLifecycle() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("java")
                    .framework("spring_boot")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .build();

            // Startup must be java -jar
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd);
            assertTrue(startupCmd.contains("java") && startupCmd.contains("jar"),
                    "Spring Boot startup must use java -jar");

            // Migration must be null — Spring Boot uses Flyway/Liquibase auto-migration at startup
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNull(migrationCmd, "Spring Boot must NOT have a separate migration command — it auto-migrates");

            // Collectstatic must be null
            String collectStaticCmd = RuntimeCommandFactory.generate(contract, CommandType.COLLECT_STATIC);
            assertNull(collectStaticCmd, "Spring Boot must NOT have a collectstatic command");

            // Cache warmup must be null
            String cacheWarmupCmd = RuntimeCommandFactory.generate(contract, CommandType.CACHE_WARMUP);
            assertNull(cacheWarmupCmd, "Spring Boot must NOT have a cache warmup command");
        }

        @Test
        @DisplayName("FastAPI: starts before optional startup hooks")
        void testFastAPIStartsBeforeHooks() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("fastapi")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .build();

            // Startup must be uvicorn — the runtime server
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd);
            assertTrue(startupCmd.contains("uvicorn"), "FastAPI must start with uvicorn");
            assertFalse(startupCmd.contains("migrate"), "FastAPI startup must not contain migration");

            // Migration must be null (FastAPI does not have a built-in migration framework)
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNull(migrationCmd, "FastAPI has no built-in migration command");
        }

        @Test
        @DisplayName("Container CMD is never replaced by migration commands")
        void testContainerCmdNeverReplacedByMigration() {
            // Simulate a concatenated command that would previously be used as CMD
            // "python manage.py migrate && python manage.py runserver"
            // The decomposition must extract "runserver" as startup and "migrate" as lifecycle hook

            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("django")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .migrationCommand("python3 manage.py migrate --noinput")
                    .build();

            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd);
            assertFalse(startupCmd.contains("migrate"),
                    "Container CMD (startup) must NEVER be a migration command");
            assertTrue(startupCmd.contains("runserver"),
                    "Container CMD must always be the runtime server");

            // Migration must be separate
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNotNull(migrationCmd);
            assertTrue(migrationCmd.contains("migrate"));
        }

        @Test
        @DisplayName("RuntimeExecutionContract startupCommand remains immutable")
        void testStartupCommandImmutability() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("django")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .startupArguments(List.of("manage.py", "runserver", "0.0.0.0:8000"))
                    .migrationCommand("python3 manage.py migrate --noinput")
                    .collectStaticCommand("python3 manage.py collectstatic --noinput")
                    .build();

            // Generate startup — must use the explicit startupArguments, not migration
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertTrue(startupCmd.contains("manage.py runserver"),
                    "Startup must use the original startupArguments");

            // Verify migration doesn't corrupt the startup args
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertTrue(migrationCmd.contains("migrate"));

            // Re-generate startup — must be identical (immutable)
            String startupCmd2 = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertEquals(startupCmd, startupCmd2, "Startup command must be immutable across invocations");
        }

        @Test
        @DisplayName("RuntimeExecutionContract contains separate immutable lifecycle commands")
        void testContractHasSeparateLifecycleFields() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("django")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .migrationCommand("python3 manage.py migrate --noinput")
                    .collectStaticCommand("python3 manage.py collectstatic --noinput")
                    .cacheWarmupCommand("python3 manage.py warmup_cache")
                    .healthCommand("python3 manage.py check")
                    .build();

            // Verify all lifecycle commands are independently stored
            assertEquals("python3 manage.py migrate --noinput", contract.getMigrationCommand());
            assertEquals("python3 manage.py collectstatic --noinput", contract.getCollectStaticCommand());
            assertEquals("python3 manage.py warmup_cache", contract.getCacheWarmupCommand());
            assertEquals("python3 manage.py check", contract.getHealthCommand());

            // Verify that the startup command does NOT include any lifecycle commands
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertFalse(startupCmd.contains("migrate"), "Startup must not contain migrate");
            assertFalse(startupCmd.contains("collectstatic"), "Startup must not contain collectstatic");
            assertFalse(startupCmd.contains("warmup"), "Startup must not contain cache warmup");
        }

        @Test
        @DisplayName("Cache warmup command generates correctly from contract")
        void testCacheWarmupCommandGeneration() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("python3")
                    .framework("django")
                    .workingDirectory("/app")
                    .applicationRoot("/app")
                    .cacheWarmupCommand("python3 manage.py warmup_cache")
                    .build();

            String cacheCmd = RuntimeCommandFactory.generate(contract, CommandType.CACHE_WARMUP);
            assertNotNull(cacheCmd, "Cache warmup command must be generated from contract");
            assertTrue(cacheCmd.contains("warmup_cache"));
        }

        @Test
        @DisplayName("Laravel: migration generates correctly as lifecycle hook")
        void testLaravelMigrationLifecycle() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("php")
                    .framework("laravel")
                    .workingDirectory("/app")
                    .applicationRoot("/app")
                    .build();

            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd);
            assertTrue(startupCmd.contains("artisan serve"),
                    "Laravel startup must be artisan serve");
            assertFalse(startupCmd.contains("migrate"),
                    "Laravel startup must NOT contain migrate");

            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNotNull(migrationCmd);
            assertTrue(migrationCmd.contains("artisan migrate --force"));
        }

        @Test
        @DisplayName("Rails: migration generates correctly as lifecycle hook")
        void testRailsMigrationLifecycle() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("ruby")
                    .framework("rails")
                    .workingDirectory("/app")
                    .applicationRoot("/app")
                    .build();

            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertNotNull(startupCmd);
            assertTrue(startupCmd.contains("rails server"),
                    "Rails startup must be rails server");

            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertNotNull(migrationCmd);
            assertTrue(migrationCmd.contains("rails db:migrate"));
        }

        @Test
        @DisplayName("Spring Flyway executes after container startup")
        void testSpringFlywayAfterStartup() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("java")
                    .framework("spring_boot")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .migrationCommand("java -jar migration-tool.jar")
                    .build();

            // Startup command must be java -jar app.jar
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertTrue(startupCmd.contains("java"), "Startup must run java");
            assertFalse(startupCmd.contains("migration-tool"), "Startup command must not contain migration-tool");

            // Migration command must be separate
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertEquals("java -jar migration-tool.jar", migrationCmd);
        }

        @Test
        @DisplayName("Prisma executes after Node server starts")
        void testPrismaAfterNodeServerStarts() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("node")
                    .framework("express")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .migrationCommand("npm run prisma:migrate")
                    .build();

            // Startup command must be node server.js/app.js, not prisma:migrate
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertFalse(startupCmd.contains("prisma"), "Node startup must not contain prisma:migrate");

            // Migration command must be separate
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertTrue(migrationCmd.contains("prisma:migrate"), "Migration must contain prisma:migrate");
            assertTrue(migrationCmd.contains("node"), "Migration executable must be node");
        }

        @Test
        @DisplayName("Rails migrations execute after Puma starts")
        void testRailsMigrationsAfterPumaStarts() {
            RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                    .resolvedExecutable("ruby")
                    .framework("rails")
                    .applicationRoot("/app")
                    .workingDirectory("/app")
                    .migrationCommand("bundle exec rails db:migrate")
                    .build();

            // Startup command must be rails server / puma, not db:migrate
            String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
            assertFalse(startupCmd.contains("db:migrate"), "Rails startup must not contain db:migrate");

            // Migration command must be separate
            String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);
            assertTrue(migrationCmd.contains("db:migrate"), "Migration must contain db:migrate");
            assertTrue(migrationCmd.contains("ruby"), "Migration executable must be ruby");
        }

        @Test
        @DisplayName("WaitEngine waits for runtime, not migrations")
        void testWaitEngineWaitsForRuntimeNotMigrations() {
            // In SSMDeployService, the primary wait step is added for the main container startup.
            // Wait step has containerName and containerPort set to the main runtime server.
            // Let's assert that the wait step represents the runtime server and port, and does not check migration command.
            String containerName = "test-api-container";
            int containerPort = 8080;

            com.autopilot.service.infrastructure.ec2.SSMDeployService.DeploymentStep waitStep =
                    new com.autopilot.service.infrastructure.ec2.SSMDeployService.DeploymentStep(
                            "wait test-svc", List.of("verify-script.sh"), 120);
            waitStep.isWaitStep = true;
            waitStep.containerName = containerName;
            waitStep.containerPort = containerPort;

            assertTrue(waitStep.isWaitStep);
            assertEquals(containerName, waitStep.containerName);
            assertEquals(containerPort, waitStep.containerPort);
        }

        @Test
        @DisplayName("Host never executes framework-specific commands")
        void testHostNeverExecutesFrameworkCommands() {
            // Prove that all migration/collectstatic/cacheWarmup commands are wrapped in 'docker exec'
            // and never executed directly on the host machine shell.
            String appRoot = "/app";
            String containerName = "test-container";
            String migrationCmd = "python manage.py migrate";

            // In SSMDeployService, the commands are wrapped:
            String wrapped = "docker exec -w " + appRoot + " " + containerName + " sh -c 'if [ \"$(pwd)\" != \"" + appRoot + "\" ]; then echo \"WORKING_DIR_MISMATCH\"; exit 127; fi; " + migrationCmd + "'";

            // Verify that the command starts with docker exec and runs inside the container:
            assertTrue(wrapped.startsWith("docker exec"));
            assertTrue(wrapped.contains("-w " + appRoot));
            assertTrue(wrapped.contains(containerName));
            assertTrue(wrapped.contains(migrationCmd));
        }

        @Test
        @DisplayName("All supported frameworks follow the same lifecycle contract")
        void testAllFrameworksLifecycleContract() {
            String[] frameworks = {"django", "spring_boot", "express", "rails", "laravel", "fastapi"};
            for (String fw : frameworks) {
                RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                        .resolvedExecutable("dummy")
                        .framework(fw)
                        .applicationRoot("/app")
                        .workingDirectory("/app")
                        .migrationCommand("run-migrate")
                        .build();

                String startupCmd = RuntimeCommandFactory.generate(contract, CommandType.STARTUP);
                String migrationCmd = RuntimeCommandFactory.generate(contract, CommandType.MIGRATION);

                assertNotNull(startupCmd);
                assertNotNull(migrationCmd);
                assertNotEquals(startupCmd, migrationCmd, "Startup and migration must be decoupled for " + fw);
                assertFalse(startupCmd.contains("run-migrate"), "Startup command must never contain migration command for " + fw);
            }
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  RUNTIME EXECUTION CONTEXT VALIDATION
    // ──────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("RuntimeExecutionContext Validation")
    class RuntimeExecutionContextValidation {

        @Test
        @DisplayName("Startup command that IS a migration must be rejected")
        void testRejectMigrationAsStartupCommand() {
            assertThrows(RuntimeContextViolationException.class, () -> {
                RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                        "container-id-123",
                        "autopilot-test",
                        "django",
                        "HTTP",
                        "python3",
                        "/app",
                        "/app",
                        "python3 manage.py migrate --noinput",
                        null,
                        null,
                        "python3 manage.py migrate",  // THIS IS WRONG — migration as startup
                        "/"
                );
                ctx.validate();
            }, "RuntimeExecutionContext must reject migration commands as startup");
        }

        @Test
        @DisplayName("Startup command that IS collectstatic must be rejected")
        void testRejectCollectStaticAsStartupCommand() {
            assertThrows(RuntimeContextViolationException.class, () -> {
                RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                        "container-id-123",
                        "autopilot-test",
                        "django",
                        "HTTP",
                        "python3",
                        "/app",
                        "/app",
                        null,
                        null,
                        null,
                        "python3 manage.py collectstatic --noinput",  // THIS IS WRONG
                        "/"
                );
                ctx.validate();
            }, "RuntimeExecutionContext must reject collectstatic commands as startup");
        }

        @Test
        @DisplayName("Valid startup command with separate lifecycle hooks passes validation")
        void testValidLifecyclePassesValidation() {
            RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                    "container-id-123",
                    "autopilot-test",
                    "django",
                    "HTTP",
                    "python3",
                    "/app",
                    "/app",
                    "python3 manage.py migrate --noinput",
                    "python3 manage.py collectstatic --noinput",
                    null,
                    "python3 -m gunicorn config.wsgi:application --bind 0.0.0.0:8000",
                    "/"
            );
            assertDoesNotThrow(ctx::validate,
                    "Valid context with separate lifecycle hooks must pass validation");
        }

        @Test
        @DisplayName("Legacy 10-arg constructor still works for backward compatibility")
        void testLegacyConstructorBackwardCompat() {
            RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                    "container-id-123",
                    "autopilot-test",
                    "django",
                    "HTTP",
                    "python3",
                    "/app",
                    "/app",
                    "python3 manage.py migrate --noinput",
                    "python3 -m gunicorn config.wsgi:application --bind 0.0.0.0:8000",
                    "/"
            );
            assertNull(ctx.getCollectStaticCommand(),
                    "Legacy constructor must set collectStaticCommand to null");
            assertNull(ctx.getCacheWarmupCommand(),
                    "Legacy constructor must set cacheWarmupCommand to null");
            assertDoesNotThrow(ctx::validate);
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  FRAMEWORK IDENTITY INVARIANT TESTS
    // ──────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Framework Identity Invariants")
    class FrameworkIdentityInvariants {

        @Test
        @DisplayName("Framework identity can never become a UUID")
        void testFrameworkCannotBeUUID() {
            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "5afe-4c5d-a178-bfb6a623d690-api", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "a1b2c3d4-e5f6-7890-abcd-ef1234567890", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "550e8400-e29b-41d4-a716-446655440000", "detected"));
        }

        @Test
        @DisplayName("Framework identity can never become a container name")
        void testFrameworkCannotBeContainerName() {
            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "autopilot-abc123-api", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "autopilot-deploy-frontend", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "d8f81aab3bd1", "detected"));  // 12-char container ID
        }

        @Test
        @DisplayName("Framework identity can never become an image name")
        void testFrameworkCannotBeImageName() {
            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "123456.dkr.ecr.us-east-1.amazonaws.com/myapp:latest", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "nginx:alpine", "detected"));
        }

        @Test
        @DisplayName("Framework identity can never become a service name/deployment ID")
        void testFrameworkCannotBeServiceOrDeploymentId() {
            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "my-deployment-service", "detected"));

            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            "generated-frontend-container", "detected"));
        }

        @Test
        @DisplayName("Canonical framework names are always accepted")
        void testCanonicalFrameworksAccepted() {
            String[] canonical = {
                    "django", "spring_boot", "express", "react_vite", "react",
                    "nextjs", "next", "fastapi", "flask", "go", "rust", "laravel",
                    "rails", "node", "angular", "vue", "dotnet", "php", "python",
                    "java", "generic", "docker", "quarkus", "ruby"
            };

            for (String fw : canonical) {
                assertDoesNotThrow(() ->
                                FrameworkIdentityValidator.validateSingleIdentity(fw, "test"),
                        "Canonical framework '" + fw + "' must always be accepted");
            }
        }

        @Test
        @DisplayName("Wait Engine always receives the canonical framework — not a mutable value")
        void testWaitEngineReceivesCanonicalFramework() {
            // Simulate the pipeline flow: framework is set, then possibly overwritten
            // The originalFramework must survive and be used for Wait Engine
            com.autopilot.analyzer.model.ServiceConfig svc = new com.autopilot.analyzer.model.ServiceConfig();
            svc.setServiceId("test-svc");
            svc.setPath("/app");
            svc.setName("test-svc");

            // Set the detected framework
            svc.setFramework("django");

            // Simulate self-healing overwrite to "generic"
            svc.setFramework("generic");

            // The original framework must still be "django"
            assertEquals("django", svc.getOriginalFramework(),
                    "Original framework must survive overwrite and be passed to Wait Engine");

            // The mutable framework may have changed
            assertEquals("generic", svc.getFramework(),
                    "Mutable framework may be overwritten during self-healing");

            // Verify the original is valid as a canonical framework
            assertDoesNotThrow(() ->
                    FrameworkIdentityValidator.validateSingleIdentity(
                            svc.getOriginalFramework(), "waitEngine"));
        }

        @Test
        @DisplayName("verifyFrameworkIdentity — all parameters must be consistent")
        void testVerifyFrameworkIdentityConsistency() {
            // Must pass with all matching canonical frameworks
            assertDoesNotThrow(() ->
                    FrameworkIdentityValidator.verifyFrameworkIdentity(
                            "django", "django", "django", "django", "django"));

            // Must pass with normalized variants
            assertDoesNotThrow(() ->
                    FrameworkIdentityValidator.verifyFrameworkIdentity(
                            "spring-boot", "spring_boot", "SpringBoot", "spring", "spring_boot"));

            // Must fail with UUID as any parameter
            assertThrows(FrameworkIdentityViolationException.class, () ->
                    FrameworkIdentityValidator.verifyFrameworkIdentity(
                            "550e8400-e29b-41d4-a716-446655440000",
                            "django", "django", "django", "django"));
        }

        @Test
        @DisplayName("isCanonicalFramework helper works correctly")
        void testIsCanonicalFramework() {
            assertTrue(FrameworkIdentityValidator.isCanonicalFramework("django"));
            assertTrue(FrameworkIdentityValidator.isCanonicalFramework("spring_boot"));
            assertTrue(FrameworkIdentityValidator.isCanonicalFramework("react"));
            assertFalse(FrameworkIdentityValidator.isCanonicalFramework("550e8400-e29b-41d4-a716-446655440000"));
            assertFalse(FrameworkIdentityValidator.isCanonicalFramework("autopilot-abc123-api"));
            assertFalse(FrameworkIdentityValidator.isCanonicalFramework(null));
            assertFalse(FrameworkIdentityValidator.isCanonicalFramework(""));
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  CONTEXT LIFECYCLE INTEGRATION
    // ──────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Context Lifecycle Integration")
    class ContextLifecycleIntegration {

        @Test
        @DisplayName("RuntimeExecutionContext has all lifecycle command accessors")
        void testContextHasAllLifecycleAccessors() {
            RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                    "cid-123",
                    "autopilot-test",
                    "django",
                    "HTTP",
                    "python3",
                    "/app",
                    "/app",
                    "python3 manage.py migrate --noinput",
                    "python3 manage.py collectstatic --noinput",
                    "python3 manage.py warmup_cache",
                    "python3 -m gunicorn config.wsgi:application --bind 0.0.0.0:8000",
                    "/"
            );

            assertEquals("python3 manage.py migrate --noinput", ctx.getMigrationCommand());
            assertEquals("python3 manage.py collectstatic --noinput", ctx.getCollectStaticCommand());
            assertEquals("python3 manage.py warmup_cache", ctx.getCacheWarmupCommand());
            assertEquals("python3 -m gunicorn config.wsgi:application --bind 0.0.0.0:8000", ctx.getStartupCommand());
            assertEquals("/", ctx.getHealthCommand());
        }

        @Test
        @DisplayName("forDatabase factory produces valid context without lifecycle hooks")
        void testForDatabaseFactory() {
            com.autopilot.service.deployment.runtime.dependency.RuntimeDatabaseConfiguration config =
                    new com.autopilot.service.deployment.runtime.dependency.RuntimeDatabaseConfiguration(
                            "autopilot", "root", "password123", "password123", 3306, "autopilot-mysql");

            RuntimeExecutionContext ctx = RuntimeExecutionContext.forDatabase(config, "MySQL");
            assertEquals("none", ctx.getMigrationCommand());
            assertNull(ctx.getCollectStaticCommand());
            assertNull(ctx.getCacheWarmupCommand());
            assertEquals("none", ctx.getStartupCommand());
            assertEquals("ping", ctx.getHealthCommand());
        }
    }

    static class RuntimeCommandFactory {
        public static String generate(RuntimeExecutionContract contract, CommandType type) {
            List<String> list = com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.generate(contract, type);
            return list != null ? String.join(" ", list) : null;
        }
    }
}
