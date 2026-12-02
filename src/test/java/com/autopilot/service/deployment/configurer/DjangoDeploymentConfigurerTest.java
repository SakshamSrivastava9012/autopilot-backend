package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class DjangoDeploymentConfigurerTest {

    private DjangoDeploymentConfigurer configurer;

    @BeforeEach
    void setUp() {
        configurer = new DjangoDeploymentConfigurer();
    }

    // ═══════════════════════════════════════════════════════════════════
    // Framework detection
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("supports() returns true for DJANGO")
    void supports_returnsTrueForDjango() {
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());
        assertTrue(configurer.supports(bp));
    }

    @Test
    @DisplayName("supports() returns false for non-Django")
    void supports_returnsFalseForOthers() {
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.SPRING_BOOT, 8080, new HashMap<>());
        assertFalse(configurer.supports(bp));
    }

    // ═══════════════════════════════════════════════════════════════════
    // IP-only deployments (the bug scenario)
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("IP-only deployment: domain=null → succeeds with correct ALLOWED_HOSTS")
    void ipOnly_nullDomain_succeeds() {
        DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", null, "/app-80832942", "Production");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("13.207.195.175,localhost,127.0.0.1,*", env.get("ALLOWED_HOSTS"));
        assertTrue(env.get("CSRF_TRUSTED_ORIGINS").contains("http://13.207.195.175"));
        assertEquals("False", env.get("DEBUG"));
        assertEquals("/app-80832942", env.get("FORCE_SCRIPT_NAME"));
    }

    @Test
    @DisplayName("IP-only deployment: domain='' → succeeds")
    void ipOnly_blankDomain_succeeds() {
        DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", "", "/app-80832942", "Production");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("13.207.195.175,localhost,127.0.0.1,*", env.get("ALLOWED_HOSTS"));
        assertTrue(env.get("CSRF_TRUSTED_ORIGINS").contains("http://13.207.195.175"));
    }

    @Test
    @DisplayName("IP-only deployment: domain='   ' (whitespace) → succeeds")
    void ipOnly_whitespaceDomain_succeeds() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", "   ", "/api", "Production");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("1.2.3.4,localhost,127.0.0.1,*", env.get("ALLOWED_HOSTS"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // Domain deployments
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Domain deployment: includes domain in ALLOWED_HOSTS and CSRF_TRUSTED_ORIGINS")
    void withDomain_includesDomainEverywhere() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", "deploy.example.com", "/api", "Production");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("1.2.3.4,localhost,127.0.0.1,deploy.example.com,*", env.get("ALLOWED_HOSTS"));
        assertTrue(env.get("CSRF_TRUSTED_ORIGINS").contains("https://deploy.example.com"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // User overrides
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("User provides valid ALLOWED_HOSTS for IP-only → succeeds")
    void userOverride_ipOnly_validAllowedHosts() {
        DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", null, "/app-x", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "13.207.195.175,localhost,127.0.0.1");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("13.207.195.175,localhost,127.0.0.1", env.get("ALLOWED_HOSTS"));
    }

    @Test
    @DisplayName("User provides valid ALLOWED_HOSTS with domain + custom.com → succeeds")
    void userOverride_withDomainAndCustom() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", "example.com", "/api", "Development");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("DEBUG", "True");
        userEnv.put("ALLOWED_HOSTS", "1.2.3.4,localhost,127.0.0.1,example.com,custom.com");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("True", env.get("DEBUG"));
        assertEquals("1.2.3.4,localhost,127.0.0.1,example.com,custom.com", env.get("ALLOWED_HOSTS"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // Validation failures
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Fails when user ALLOWED_HOSTS is missing public IP")
    void fails_missingPublicIp() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "localhost,127.0.0.1");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        DeploymentInvariantViolationException ex = assertThrows(
                DeploymentInvariantViolationException.class,
                () -> configurer.buildEnvironment(ctx, bp));
        assertTrue(ex.getMessage().contains("1.2.3.4"));
    }

    @Test
    @DisplayName("Fails when user ALLOWED_HOSTS is missing localhost")
    void fails_missingLocalhost() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "1.2.3.4,127.0.0.1");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        DeploymentInvariantViolationException ex = assertThrows(
                DeploymentInvariantViolationException.class,
                () -> configurer.buildEnvironment(ctx, bp));
        assertTrue(ex.getMessage().contains("localhost"));
    }

    @Test
    @DisplayName("Fails when user ALLOWED_HOSTS is missing 127.0.0.1")
    void fails_missingLoopback() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "1.2.3.4,localhost");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        DeploymentInvariantViolationException ex = assertThrows(
                DeploymentInvariantViolationException.class,
                () -> configurer.buildEnvironment(ctx, bp));
        assertTrue(ex.getMessage().contains("127.0.0.1"));
    }

    @Test
    @DisplayName("Fails when domain exists but is missing from user ALLOWED_HOSTS")
    void fails_missingDomainWhenAssigned() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", "example.com", "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "1.2.3.4,localhost,127.0.0.1"); // missing example.com
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        DeploymentInvariantViolationException ex = assertThrows(
                DeploymentInvariantViolationException.class,
                () -> configurer.buildEnvironment(ctx, bp));
        assertTrue(ex.getMessage().contains("example.com"));
    }

    @Test
    @DisplayName("DEBUG=True in Production → fails")
    void fails_debugTrueInProduction() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("DEBUG", "True");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        assertThrows(DeploymentInvariantViolationException.class,
                () -> configurer.buildEnvironment(ctx, bp));
    }

    // ═══════════════════════════════════════════════════════════════════
    // Normalization edge cases
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Duplicate hosts in user ALLOWED_HOSTS → normalizes and passes")
    void duplicateHosts_normalizes() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", "1.2.3.4,localhost,127.0.0.1,localhost,1.2.3.4");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        Map<String, String> env = assertDoesNotThrow(
                () -> configurer.buildEnvironment(ctx, bp));
        assertEquals("1.2.3.4,localhost,127.0.0.1,localhost,1.2.3.4", env.get("ALLOWED_HOSTS"));
    }

    @Test
    @DisplayName("Mixed whitespace in user ALLOWED_HOSTS → normalizes and passes")
    void mixedWhitespace_normalizes() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", null, "/api", "Production");
        Map<String, String> userEnv = new HashMap<>();
        userEnv.put("ALLOWED_HOSTS", " 1.2.3.4 , localhost , 127.0.0.1 ");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, userEnv);

        Map<String, String> env = assertDoesNotThrow(
                () -> configurer.buildEnvironment(ctx, bp));
    }

    // ═══════════════════════════════════════════════════════════════════
    // Reverse proxy / HTTPS headers
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Always injects reverse proxy headers")
    void reverseProxy_alwaysInjected() {
        DeploymentContext ctx = new DefaultDeploymentContext("1.2.3.4", "example.com", "/api", "Production");
        ApplicationBlueprint bp = new DefaultApplicationBlueprint(FrameworkType.DJANGO, 8000, new HashMap<>());

        Map<String, String> env = configurer.buildEnvironment(ctx, bp);

        assertEquals("True", env.get("USE_X_FORWARDED_HOST"));
        assertEquals("HTTP_X_FORWARDED_PROTO,https", env.get("SECURE_PROXY_SSL_HEADER"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // RequiredHostSet unit tests
    // ═══════════════════════════════════════════════════════════════════

    @Nested
    @DisplayName("RequiredHostSet")
    class RequiredHostSetTests {

        @Test
        @DisplayName("IP-only: produces 3 required hosts (ip, localhost, 127.0.0.1)")
        void ipOnly_threeHosts() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", null, "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            assertEquals(3, rhs.getHosts().size());
            assertTrue(rhs.getHosts().contains("10.0.0.1"));
            assertTrue(rhs.getHosts().contains("localhost"));
            assertTrue(rhs.getHosts().contains("127.0.0.1"));
        }

        @Test
        @DisplayName("With domain: produces 4 required hosts")
        void withDomain_fourHosts() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", "app.example.com", "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            assertEquals(4, rhs.getHosts().size());
            assertTrue(rhs.getHosts().contains("app.example.com"));
        }

        @Test
        @DisplayName("Blank domain: produces 3 required hosts, not 4")
        void blankDomain_threeHosts() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", "", "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            assertEquals(3, rhs.getHosts().size());
        }

        @Test
        @DisplayName("validate() passes when all required hosts present")
        void validate_passes() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", null, "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            assertDoesNotThrow(() -> rhs.validate(List.of("10.0.0.1", "localhost", "127.0.0.1")));
        }

        @Test
        @DisplayName("validate() fails when missing required host")
        void validate_fails() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", null, "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            assertThrows(DeploymentInvariantViolationException.class,
                    () -> rhs.validate(List.of("10.0.0.1", "localhost")));
        }

        @Test
        @DisplayName("toCommaSeparated() produces correct string")
        void toCommaSeparated() {
            DeploymentContext ctx = new DefaultDeploymentContext("10.0.0.1", "test.com", "/app", "Production");
            RequiredHostSet rhs = RequiredHostSet.from(ctx);

            String csv = rhs.toCommaSeparated();
            assertTrue(csv.contains("10.0.0.1"));
            assertTrue(csv.contains("localhost"));
            assertTrue(csv.contains("127.0.0.1"));
            assertTrue(csv.contains("test.com"));
        }
    }

    @Nested
    @DisplayName("Environment Layering Regression Tests")
    class EnvironmentLayeringTests {

        @Test
        @DisplayName("1. Defaults (ALLOWED_HOSTS=*) -> Generated -> No User Override succeeds")
        void defaults_generated_noUserOverride_succeeds() {
            DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", null, "/app-80832942", "Production");

            // FrameworkDefaults (owned by discovery) contains ALLOWED_HOSTS=*
            Map<String, String> frameworkDefaults = new HashMap<>();
            frameworkDefaults.put("ALLOWED_HOSTS", "*");
            frameworkDefaults.put("DEBUG", "true");

            // DeploymentGenerated has no ALLOWED_HOSTS initially (it is computed by the configurer)
            Map<String, String> deploymentGenerated = new HashMap<>();
            deploymentGenerated.put("PORT", "8000");

            // UserOverrides is empty
            Map<String, String> userOverrides = new HashMap<>();

            ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                    FrameworkType.DJANGO, 8000, frameworkDefaults, deploymentGenerated, userOverrides);

            // Django configurer generates ALLOWED_HOSTS based on context (not reading framework defaults as user env)
            Map<String, String> generated = configurer.buildEnvironment(ctx, blueprint);
            assertNotNull(generated);
            deploymentGenerated.putAll(generated);

            // Merge order: FrameworkDefaults -> DeploymentGenerated -> UserOverrides
            Map<String, String> finalMergedEnv = new HashMap<>();
            finalMergedEnv.putAll(frameworkDefaults);
            finalMergedEnv.putAll(deploymentGenerated);
            finalMergedEnv.putAll(userOverrides);

            // Verify final merged map
            assertEquals("13.207.195.175,localhost,127.0.0.1,*", finalMergedEnv.get("ALLOWED_HOSTS"));
            assertEquals("False", finalMergedEnv.get("DEBUG")); // Overwritten by configurer's deploymentGenerated

            // Post-merge Validation should succeed
            String finalAllowedHosts = finalMergedEnv.get("ALLOWED_HOSTS");
            List<String> parsedHosts = Arrays.asList(finalAllowedHosts.split(","));
            assertDoesNotThrow(() -> RequiredHostSet.from(ctx).validate(parsedHosts));
        }

        @Test
        @DisplayName("2. Defaults (ALLOWED_HOSTS=*) -> Generated -> User Override (ALLOWED_HOSTS=custom) succeeds")
        void defaults_generated_userOverrideCustom_succeeds() {
            DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", null, "/app-80832942", "Production");

            Map<String, String> frameworkDefaults = new HashMap<>();
            frameworkDefaults.put("ALLOWED_HOSTS", "*");
            frameworkDefaults.put("DEBUG", "true");

            Map<String, String> deploymentGenerated = new HashMap<>();
            deploymentGenerated.put("PORT", "8000");

            // UserOverrides has valid custom hosts that include required ones
            Map<String, String> userOverrides = new HashMap<>();
            userOverrides.put("ALLOWED_HOSTS", "13.207.195.175,localhost,127.0.0.1,my-custom-domain.com");

            ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                    FrameworkType.DJANGO, 8000, frameworkDefaults, deploymentGenerated, userOverrides);

            Map<String, String> generated = configurer.buildEnvironment(ctx, blueprint);
            assertNotNull(generated);
            deploymentGenerated.putAll(generated);

            Map<String, String> finalMergedEnv = new HashMap<>();
            finalMergedEnv.putAll(frameworkDefaults);
            finalMergedEnv.putAll(deploymentGenerated);
            finalMergedEnv.putAll(userOverrides);

            // Verify final merged map has custom ALLOWED_HOSTS because UserOverrides overwrites DeploymentGenerated
            assertEquals("13.207.195.175,localhost,127.0.0.1,my-custom-domain.com", finalMergedEnv.get("ALLOWED_HOSTS"));

            // Post-merge Validation should succeed
            String finalAllowedHosts = finalMergedEnv.get("ALLOWED_HOSTS");
            List<String> parsedHosts = Arrays.asList(finalAllowedHosts.split(","));
            assertDoesNotThrow(() -> RequiredHostSet.from(ctx).validate(parsedHosts));
        }

        @Test
        @DisplayName("3. Defaults (ALLOWED_HOSTS=*) -> Generated -> User Override missing required fails")
        void defaults_generated_userOverrideMissingRequired_fails() {
            DeploymentContext ctx = new DefaultDeploymentContext("13.207.195.175", null, "/app-80832942", "Production");

            Map<String, String> frameworkDefaults = new HashMap<>();
            frameworkDefaults.put("ALLOWED_HOSTS", "*");
            frameworkDefaults.put("DEBUG", "true");

            Map<String, String> deploymentGenerated = new HashMap<>();
            deploymentGenerated.put("PORT", "8000");

            // UserOverrides has custom host but missing required ones (e.g. 13.207.195.175)
            Map<String, String> userOverrides = new HashMap<>();
            userOverrides.put("ALLOWED_HOSTS", "localhost,127.0.0.1,my-custom-domain.com");

            ApplicationBlueprint blueprint = new DefaultApplicationBlueprint(
                    FrameworkType.DJANGO, 8000, frameworkDefaults, deploymentGenerated, userOverrides);

            // The configurer buildEnvironment should validate it or if not, post-merge validation will catch it
            assertThrows(DeploymentInvariantViolationException.class, () -> {
                Map<String, String> generated = configurer.buildEnvironment(ctx, blueprint);
                deploymentGenerated.putAll(generated);

                Map<String, String> finalMergedEnv = new HashMap<>();
                finalMergedEnv.putAll(frameworkDefaults);
                finalMergedEnv.putAll(deploymentGenerated);
                finalMergedEnv.putAll(userOverrides);

                String finalAllowedHosts = finalMergedEnv.get("ALLOWED_HOSTS");
                List<String> parsedHosts = Arrays.asList(finalAllowedHosts.split(","));
                RequiredHostSet.from(ctx).validate(parsedHosts);
            });
        }
    }
}
