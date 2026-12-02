package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class SpringConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        FrameworkType ft = blueprint.getFramework();
        return ft == FrameworkType.SPRING_BOOT || ft == FrameworkType.QUARKUS || ft == FrameworkType.MICRONAUT;
    }

    @Override
    public int priority() { return 100; }

    @Override
    public void resolve(
            ResolvedProductionRuntime.Builder builder,
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();
        String path = blueprint.getPath();

        builder.port(ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port")));

        // ── Reverse Proxy ────────────────────────────────────────────────
        resolveProxyTrust(builder, path);

        // ── Host Validation ──────────────────────────────────────────────
        builder.trustedHosts(ResolvedCapability.notApplicable()); // Spring does not use ALLOWED_HOSTS

        // ── Profile / Debug ──────────────────────────────────────────────
        resolveProfiles(builder, env, path);

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env, path);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/actuator/health", ConfigurationSource.runtimeDefault("actuator")));

        // ── Secrets ──────────────────────────────────────────────────────
        builder.secrets(ResolvedCapability.resolved(List.of(), ConfigurationSource.runtimeDefault("none")));

        // ── CORS ─────────────────────────────────────────────────────────
        resolveCors(builder, path);
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }

        for (Path file : AdapterUtils.findFiles(path, "application\\.properties")) {
            for (String line : AdapterUtils.readLines(file)) {
                if (line.trim().startsWith("server.forward-headers-strategy")) {
                    builder.proxyTrustEnabled(ResolvedCapability.resolved(true,
                            ConfigurationSource.configFile(Path.of(path).relativize(file).toString(), 0, "server.forward-headers-strategy")));
                    return;
                }
            }
        }
        for (Path file : AdapterUtils.findFiles(path, "application\\.ya?ml")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("forward-headers-strategy")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true,
                        ConfigurationSource.configFile(Path.of(path).relativize(file).toString(), 0, "forward-headers-strategy")));
                return;
            }
        }
        // Also check Java source for WebMvcConfigurer or ForwardedHeaderFilter
        for (Path file : AdapterUtils.findFiles(path, ".*\\.java")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("ForwardedHeaderFilter") || content.contains("ForwardedHeadersStrategy")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true,
                        ConfigurationSource.code(Path.of(path).relativize(file).toString(), 0)));
                return;
            }
        }
        builder.proxyTrustEnabled(ResolvedCapability.unresolved());
    }

    private void resolveProfiles(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        String profile = AdapterUtils.getEnv(env, "SPRING_PROFILES_ACTIVE", "spring.profiles.active");
        if (profile != null && (profile.contains("dev") || profile.contains("development"))) {
            builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("SPRING_PROFILES_ACTIVE")));
            builder.debugDisabled(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("SPRING_PROFILES_ACTIVE")));
            return;
        }
        if (profile != null) {
            builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.environment("SPRING_PROFILES_ACTIVE")));
            builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.environment("SPRING_PROFILES_ACTIVE")));
            return;
        }
        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "application\\.properties")) {
                for (String line : AdapterUtils.readLines(file)) {
                    if (line.trim().startsWith("spring.profiles.active") && (line.contains("dev") || line.contains("development"))) {
                        builder.productionMode(ResolvedCapability.developmentOnly(false,
                                ConfigurationSource.configFile(Path.of(path).relativize(file).toString(), 0, "spring.profiles.active")));
                        builder.debugDisabled(ResolvedCapability.developmentOnly(false,
                                ConfigurationSource.configFile(Path.of(path).relativize(file).toString(), 0, "spring.profiles.active")));
                        return;
                    }
                }
            }
        }
        builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
    }

    private void resolveDatabase(ResolvedProductionRuntime.Builder builder, ResolvedDeploymentContract contract, Map<String, String> env, String path) {
        boolean dbActive = contract.getActiveDatabases() != null && !contract.getActiveDatabases().isEmpty();
        if (!dbActive) {
            builder.databaseEngine(ResolvedCapability.notApplicable());
            builder.databaseConnection(ResolvedCapability.notApplicable());
            return;
        }

        String engine = contract.getActiveDatabases().iterator().next().toLowerCase();

        com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiated = AdapterUtils.findNegotiatedDatabase(contract, engine);
        if (negotiated != null && negotiated.getConnectionUri() != null) {
            builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
            builder.databaseConnection(ResolvedCapability.resolved(negotiated.getConnectionUri(), ConfigurationSource.provider(negotiated.getProvider())));
            return;
        }

        String conn = AdapterUtils.getEnv(env, "SPRING_DATASOURCE_URL", "spring.datasource.url", "DATABASE_URL", "DB_URL");

        if (conn == null && path != null) {
            for (Path file : AdapterUtils.findFiles(path, "application\\.properties")) {
                for (String line : AdapterUtils.readLines(file)) {
                    String clean = line.trim();
                    if (clean.startsWith("spring.datasource.url")) {
                        int idx = clean.indexOf('=');
                        if (idx > 0) conn = clean.substring(idx + 1).trim();
                    }
                }
            }
        }

        builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
        if (conn != null && !AdapterUtils.isPlaceholder(conn)) {
            if (AdapterUtils.isLocalhostConnection(conn) && !conn.contains("${")) {
                builder.databaseConnection(ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("datasource.url")));
            } else {
                builder.databaseConnection(ResolvedCapability.resolved(conn, ConfigurationSource.environment("datasource.url")));
            }
        } else {
            builder.databaseConnection(ResolvedCapability.unresolved());
        }
    }

    private void resolveCors(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.corsConfigured(ResolvedCapability.notApplicable()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.java")) {
            String content = AdapterUtils.readContent(file);
            String relPath = Path.of(path).relativize(file).toString();
            if (relPath.contains("node_modules") || relPath.contains("target/")) continue;
            if (content.contains("CorsConfiguration") || content.contains("@CrossOrigin") || content.contains("CorsRegistry")) {
                builder.corsConfigured(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                if (content.contains("allowedOrigins(\"*\")") || content.contains("addAllowedOrigin(\"*\")")) {
                    builder.corsAllowedOrigins(ResolvedCapability.developmentOnly(List.of("*"), ConfigurationSource.code(relPath, 0)));
                }
                return;
            }
        }
        builder.corsConfigured(ResolvedCapability.notApplicable());
    }
}
