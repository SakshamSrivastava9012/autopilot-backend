package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.util.*;

/** Covers Go and Rust frameworks — binary-compiled, minimal configuration surface. */
@Component
public class CompiledBinaryConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.GO || blueprint.getFramework() == FrameworkType.RUST;
    }

    @Override public int priority() { return 100; }

    @Override
    public void resolve(ResolvedProductionRuntime.Builder builder, DeploymentContext context,
                        ApplicationBlueprint blueprint, ImmutableEnvironmentContract environment,
                        ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();

        builder.port(ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port")));
        builder.trustedHosts(ResolvedCapability.notApplicable());
        builder.proxyTrustEnabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("binary_default")));
        builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));
        builder.secrets(ResolvedCapability.resolved(List.of(), ConfigurationSource.runtimeDefault("none")));

        // ── Database ─────────────────────────────────────────────────────
        boolean dbActive = resolvedContract.getActiveDatabases() != null && !resolvedContract.getActiveDatabases().isEmpty();
        if (dbActive) {
            String engine = resolvedContract.getActiveDatabases().iterator().next().toLowerCase();
            com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiated = AdapterUtils.findNegotiatedDatabase(resolvedContract, engine);
            if (negotiated != null && negotiated.getConnectionUri() != null) {
                builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
                builder.databaseConnection(ResolvedCapability.resolved(negotiated.getConnectionUri(), ConfigurationSource.provider(negotiated.getProvider())));
            } else {
                String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "DB_URL");
                builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
                builder.databaseConnection(conn != null
                        ? (AdapterUtils.isLocalhostConnection(conn)
                            ? ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("DATABASE_URL"))
                            : ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL")))
                        : ResolvedCapability.unresolved());
            }
        } else {
            builder.databaseEngine(ResolvedCapability.notApplicable());
            builder.databaseConnection(ResolvedCapability.notApplicable());
        }
    }
}
