package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class LaravelConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.LARAVEL || blueprint.getFramework() == FrameworkType.SYMFONY;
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

        // ── Production / Debug ───────────────────────────────────────────
        resolveProductionMode(builder, env, path);

        // ── Reverse Proxy ────────────────────────────────────────────────
        resolveProxyTrust(builder, path);

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        resolveSecrets(builder, env);

        // ── Public URL ───────────────────────────────────────────────────
        resolvePublicUrl(builder, env);
    }

    private void resolveProductionMode(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        String appEnv = AdapterUtils.getEnv(env, "APP_ENV");
        if (appEnv != null && !appEnv.contains("production") && !appEnv.contains("prod")) {
            builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("APP_ENV")));
        } else {
            builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        }

        String appDebug = AdapterUtils.getEnv(env, "APP_DEBUG");
        if ("true".equalsIgnoreCase(appDebug)) {
            builder.debugDisabled(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("APP_DEBUG")));
        } else {
            builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        }
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.php")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("TrustProxies") || content.contains("Middleware\\TrustProxies")) {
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

    private void resolveSecrets(ResolvedProductionRuntime.Builder builder, Map<String, String> env) {
        List<ResolvedSecret> secrets = new ArrayList<>();
        String appKey = AdapterUtils.getEnv(env, "APP_KEY");
        if (appKey == null) {
            secrets.add(new ResolvedSecret("application_key", false, false, null));
        } else {
            secrets.add(new ResolvedSecret("application_key", true, AdapterUtils.isDevelopmentSecret(appKey),
                    ConfigurationSource.environment("APP_KEY")));
        }
        builder.secrets(ResolvedCapability.resolved(secrets, ConfigurationSource.runtimeDefault("secrets")));
    }

    private void resolvePublicUrl(ResolvedProductionRuntime.Builder builder, Map<String, String> env) {
        String url = AdapterUtils.getEnv(env, "APP_URL");
        if (url != null) {
            if (AdapterUtils.isLocalhostConnection(url)) {
                builder.publicUrl(ResolvedCapability.developmentOnly(url, ConfigurationSource.environment("APP_URL")));
            } else {
                builder.publicUrl(ResolvedCapability.resolved(url, ConfigurationSource.environment("APP_URL")));
            }
        } else {
            builder.publicUrl(ResolvedCapability.unresolved());
        }
    }
}
