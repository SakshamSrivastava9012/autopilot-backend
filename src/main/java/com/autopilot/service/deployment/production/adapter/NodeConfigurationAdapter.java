package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class NodeConfigurationAdapter implements FrameworkConfigurationAdapter {

    private static final Set<FrameworkType> SUPPORTED = EnumSet.of(
            FrameworkType.EXPRESS, FrameworkType.NESTJS, FrameworkType.FASTIFY,
            FrameworkType.KOA, FrameworkType.HONO, FrameworkType.ADONIS
    );

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return SUPPORTED.contains(blueprint.getFramework());
    }

    @Override public int priority() { return 100; }

    @Override
    public void resolve(ResolvedProductionRuntime.Builder builder, DeploymentContext context,
                        ApplicationBlueprint blueprint, ImmutableEnvironmentContract environment,
                        ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();
        String path = blueprint.getPath();

        builder.port(ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port")));
        builder.trustedHosts(ResolvedCapability.notApplicable());

        // ── Reverse Proxy ────────────────────────────────────────────────
        resolveProxyTrust(builder, path);

        // ── Security ─────────────────────────────────────────────────────
        String nodeEnv = AdapterUtils.getEnv(env, "NODE_ENV");
        if ("development".equalsIgnoreCase(nodeEnv)) {
            builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("NODE_ENV")));
        } else {
            builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("NODE_ENV")));
        }
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));

        resolveSecureHeaders(builder, path);

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        builder.secrets(ResolvedCapability.resolved(List.of(), ConfigurationSource.runtimeDefault("none")));

        // ── CORS ─────────────────────────────────────────────────────────
        resolveCors(builder, path);
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.(js|ts)")) {
            String relPath = Path.of(path).relativize(file).toString();
            if (relPath.contains("node_modules")) continue;
            String content = AdapterUtils.readContent(file);
            if (content.contains("trust proxy") || content.contains("trustProxy")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                return;
            }
        }
        builder.proxyTrustEnabled(ResolvedCapability.unresolved());
    }

    private void resolveSecureHeaders(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.secureHeaders(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.(js|ts)")) {
            String relPath = Path.of(path).relativize(file).toString();
            if (relPath.contains("node_modules")) continue;
            String content = AdapterUtils.readContent(file);
            if (content.contains("helmet(") || content.contains("helmet.default(")) {
                builder.secureHeaders(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                return;
            }
        }
        builder.secureHeaders(ResolvedCapability.unresolved());
    }

    private void resolveDatabase(ResolvedProductionRuntime.Builder builder, ResolvedDeploymentContract contract, Map<String, String> env) {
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

        String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "DB_URL", "MONGO_URI", "MONGODB_URI");
        builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
        if (conn != null) {
            if (AdapterUtils.isLocalhostConnection(conn)) {
                builder.databaseConnection(ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("DATABASE_URL")));
            } else {
                builder.databaseConnection(ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL")));
            }
        } else {
            builder.databaseConnection(ResolvedCapability.unresolved());
        }
    }

    private void resolveCors(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.corsConfigured(ResolvedCapability.notApplicable()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.(js|ts)")) {
            String relPath = Path.of(path).relativize(file).toString();
            if (relPath.contains("node_modules")) continue;
            String content = AdapterUtils.readContent(file);
            if (content.contains("cors(") || content.contains("@nestjs/platform-express") || content.contains("enableCors")) {
                builder.corsConfigured(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                if (content.contains("origin: '*'") || content.contains("origin: \"*\"") || content.contains("origin:\"*\"")) {
                    builder.corsAllowedOrigins(ResolvedCapability.developmentOnly(List.of("*"), ConfigurationSource.code(relPath, 0)));
                }
                return;
            }
        }
        builder.corsConfigured(ResolvedCapability.notApplicable());
    }
}
