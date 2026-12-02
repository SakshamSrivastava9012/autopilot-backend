package com.autopilot.service.deployment.production.adapter;

import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Fallback adapter for any framework not covered by a specific adapter.
 * Provides minimal resolution from environment and provider contracts.
 * Priority is lowest so a specific adapter always wins.
 */
@Component
public class GenericConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return true; // matches everything
    }

    @Override public int priority() { return -1; } // lowest priority

    @Override
    public void resolve(
            ResolvedProductionRuntime.Builder builder,
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();

        builder.port(blueprint.getPort() > 0
                ? ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port"))
                : ResolvedCapability.unresolved());
        builder.trustedHosts(ResolvedCapability.notApplicable());
        builder.proxyTrustEnabled(ResolvedCapability.notApplicable());
        builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // Resolve generic secrets from environment
        List<ResolvedSecret> secrets = new ArrayList<>();
        String secretKey = AdapterUtils.getEnv(env, "SECRET_KEY", "JWT_SECRET", "APP_SECRET", "API_KEY");
        if (secretKey != null) {
            secrets.add(new ResolvedSecret("application_key", true, AdapterUtils.isDevelopmentSecret(secretKey),
                    ConfigurationSource.environment("SECRET_KEY")));
        }
        builder.secrets(ResolvedCapability.resolved(secrets, ConfigurationSource.runtimeDefault("secrets")));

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

        boolean cacheActive = resolvedContract.getActiveCaches() != null && !resolvedContract.getActiveCaches().isEmpty();
        if (cacheActive) {
            String cacheEngine = resolvedContract.getActiveCaches().iterator().next().toLowerCase();
            com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiatedCache = AdapterUtils.findNegotiatedCache(resolvedContract, cacheEngine);
            if (negotiatedCache != null && negotiatedCache.getConnectionUri() != null) {
                builder.cacheEngine(ResolvedCapability.resolved(cacheEngine, ConfigurationSource.provider("active_caches")));
                builder.cacheConnection(ResolvedCapability.resolved(negotiatedCache.getConnectionUri(), ConfigurationSource.provider(negotiatedCache.getProvider())));
            } else {
                String cacheConn = AdapterUtils.getEnv(env, "REDIS_URL", "CACHE_URL");
                builder.cacheEngine(ResolvedCapability.resolved(cacheEngine, ConfigurationSource.provider("active_caches")));
                builder.cacheConnection(cacheConn != null
                        ? ResolvedCapability.resolved(cacheConn, ConfigurationSource.environment("REDIS_URL"))
                        : ResolvedCapability.unresolved());
            }
        }
    }
}
