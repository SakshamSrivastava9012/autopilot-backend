package com.autopilot.service.deployment.production.engine;

import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.adapter.FrameworkConfigurationAdapter;
import com.autopilot.service.deployment.production.model.ResolvedProductionRuntime;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Universal Configuration Resolution Engine.
 *
 * <p>Discovers where every runtime capability is configured by selecting
 * the appropriate {@link FrameworkConfigurationAdapter} and merging all
 * configuration sources into one immutable {@link ResolvedProductionRuntime}.
 *
 * <p>Adding a new framework requires ONLY creating a new adapter.
 * This engine requires ZERO changes.
 */
@Component
@RequiredArgsConstructor
public class UniversalConfigurationResolutionEngine {

    private final List<FrameworkConfigurationAdapter> adapters;

    /**
     * Resolve the production runtime for a single service.
     */
    public ResolvedProductionRuntime resolve(
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            ResolvedDeploymentContract resolvedContract) {

        // Select the highest-priority adapter that supports this blueprint
        FrameworkConfigurationAdapter adapter = adapters.stream()
                .filter(a -> a.supports(blueprint))
                .max(Comparator.comparingInt(FrameworkConfigurationAdapter::priority))
                .orElseThrow(() -> new IllegalStateException(
                        "No FrameworkConfigurationAdapter supports framework: " + blueprint.getFramework()));

        // Build the runtime
        ResolvedProductionRuntime.Builder builder = ResolvedProductionRuntime.builder()
                .deploymentMode(context.getDeploymentMode())
                .publicIp(context.getPublicIp())
                .applicationDomain(context.getApplicationDomain())
                .routePrefix(context.getRoutePrefix())
                .repositoryPath(blueprint.getPath());

        // Let the adapter resolve framework-specific configuration into capabilities
        adapter.resolve(builder, context, blueprint, environment, resolvedContract);

        return builder.build();
    }
}
