package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

/** Covers Flask and FastAPI. */
@Component
public class PythonConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.FLASK || blueprint.getFramework() == FrameworkType.FASTAPI;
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
        String flaskEnv = AdapterUtils.getEnv(env, "FLASK_ENV");
        if ("development".equalsIgnoreCase(flaskEnv)) {
            builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("FLASK_ENV")));
        } else {
            builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        }
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        resolveSecrets(builder, env, path);

        // ── CORS ─────────────────────────────────────────────────────────
        resolveCors(builder, path);
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.py")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("ProxyFix") || content.contains("ProxyHeadersMiddleware")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true,
                        ConfigurationSource.code(Path.of(path).relativize(file).toString(), 0)));
                return;
            }
        }
        builder.proxyTrustEnabled(ResolvedCapability.unresolved());
    }

    private void resolveDatabase(ResolvedProductionRuntime.Builder builder, ResolvedDeploymentContract contract, Map<String, String> env) {
        boolean dbActive = contract.getActiveDatabases() != null && !contract.getActiveDatabases().isEmpty();
        if (!dbActive) { builder.databaseEngine(ResolvedCapability.notApplicable()); builder.databaseConnection(ResolvedCapability.notApplicable()); return; }
        String engine = contract.getActiveDatabases().iterator().next().toLowerCase();

        com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiated = AdapterUtils.findNegotiatedDatabase(contract, engine);
        if (negotiated != null && negotiated.getConnectionUri() != null) {
            builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
            builder.databaseConnection(ResolvedCapability.resolved(negotiated.getConnectionUri(), ConfigurationSource.provider(negotiated.getProvider())));
            return;
        }

        String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "DB_URL");
        builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
        builder.databaseConnection(conn != null
                ? (AdapterUtils.isLocalhostConnection(conn)
                    ? ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("DATABASE_URL"))
                    : ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL")))
                : ResolvedCapability.unresolved());
    }

    private void resolveSecrets(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        List<ResolvedSecret> secrets = new ArrayList<>();
        String sk = AdapterUtils.getEnv(env, "SECRET_KEY", "JWT_SECRET", "APP_SECRET");

        boolean referencesSecret = false;
        if (sk != null) {
            referencesSecret = true;
        } else if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, ".*\\.py")) {
                String content = AdapterUtils.readContent(file);
                if (content.contains("SECRET_KEY") || content.contains("secret_key") || content.contains("jwt") || content.contains("JWT")) {
                    referencesSecret = true;
                    break;
                }
            }
        }

        if (referencesSecret) {
            if (sk == null) {
                secrets.add(new ResolvedSecret("application_key", false, false, null));
            } else {
                secrets.add(new ResolvedSecret("application_key", true, AdapterUtils.isDevelopmentSecret(sk),
                        ConfigurationSource.environment("SECRET_KEY")));
            }
        }
        builder.secrets(ResolvedCapability.resolved(secrets, ConfigurationSource.runtimeDefault("secrets")));
    }

    private void resolveCors(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.corsConfigured(ResolvedCapability.notApplicable()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.py")) {
            String content = AdapterUtils.readContent(file);
            String relPath = Path.of(path).relativize(file).toString();
            if (content.contains("CORSMiddleware") || content.contains("Flask-Cors") || content.contains("CORS(")) {
                builder.corsConfigured(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                if (content.contains("allow_origins") && content.contains("*")) {
                    boolean hasCreds = content.contains("allow_credentials=True") || content.contains("allow_credentials = True");
                    if (hasCreds) {
                        builder.corsAllowedOrigins(ResolvedCapability.developmentOnly(List.of("*"), ConfigurationSource.code(relPath, 0)));
                        builder.corsAllowCredentials(ResolvedCapability.developmentOnly(true, ConfigurationSource.code(relPath, 0)));
                    }
                }
                return;
            }
        }
        builder.corsConfigured(ResolvedCapability.notApplicable());
    }
}
