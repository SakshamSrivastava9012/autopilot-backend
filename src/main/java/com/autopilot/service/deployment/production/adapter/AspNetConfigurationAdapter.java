package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class AspNetConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.DOTNET;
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
        resolveHttpsRedirection(builder, path);
        String aspEnv = AdapterUtils.getEnv(env, "ASPNETCORE_ENVIRONMENT");
        if ("Development".equalsIgnoreCase(aspEnv)) {
            builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("ASPNETCORE_ENVIRONMENT")));
        } else {
            builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        }
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        builder.secrets(ResolvedCapability.resolved(List.of(), ConfigurationSource.runtimeDefault("none")));
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.cs")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("UseForwardedHeaders")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true,
                        ConfigurationSource.code(Path.of(path).relativize(file).toString(), 0)));
                return;
            }
        }
        builder.proxyTrustEnabled(ResolvedCapability.unresolved());
    }

    private void resolveHttpsRedirection(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.httpsRedirection(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.cs")) {
            String content = AdapterUtils.readContent(file);
            if (content.contains("UseHttpsRedirection")) {
                builder.httpsRedirection(ResolvedCapability.resolved(true,
                        ConfigurationSource.code(Path.of(path).relativize(file).toString(), 0)));
                return;
            }
        }
        builder.httpsRedirection(ResolvedCapability.unresolved());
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

        String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "ConnectionStrings__DefaultConnection");
        builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
        builder.databaseConnection(conn != null
                ? (AdapterUtils.isLocalhostConnection(conn)
                    ? ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("ConnectionStrings"))
                    : ResolvedCapability.resolved(conn, ConfigurationSource.environment("ConnectionStrings")))
                : ResolvedCapability.unresolved());
    }
}
