package com.autopilot.service.deployment.production.adapter;

import com.autopilot.service.deployment.configurer.ApplicationBlueprint;
import com.autopilot.service.deployment.configurer.DeploymentContext;
import com.autopilot.service.deployment.configurer.ImmutableEnvironmentContract;
import com.autopilot.service.deployment.production.model.ResolvedProductionRuntime;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;

/**
 * Framework Configuration Adapter.
 *
 * <p>Each supported framework contributes exactly ONE adapter.
 * The adapter's ONLY responsibility is:
 * <ol>
 *   <li>Extract configuration from framework-specific sources</li>
 *   <li>Resolve those values against the deployment context</li>
 *   <li>Produce framework-agnostic capabilities on the {@link ResolvedProductionRuntime.Builder}</li>
 * </ol>
 *
 * <p>Adapters DO NOT validate. They only normalize.
 */
public interface FrameworkConfigurationAdapter {

    /**
     * Returns true if this adapter should handle the given blueprint.
     */
    boolean supports(ApplicationBlueprint blueprint);

    /**
     * Priority for adapter selection. Higher values take precedence when
     * multiple adapters match (e.g. a generic fallback vs. a specific adapter).
     */
    default int priority() { return 0; }

    /**
     * Resolve framework-specific configuration into the production runtime builder.
     * The adapter reads from whatever sources it needs (files, env, code, etc.)
     * and sets resolved capabilities on the builder.
     *
     * @param builder    The runtime builder to populate
     * @param context    Deployment context (public IP, domain, mode, etc.)
     * @param blueprint  Application blueprint (framework, port, path, env maps)
     * @param environment The frozen environment contract
     * @param resolvedContract The resolved deployment contract (active databases, caches, etc.)
     */
    void resolve(
            ResolvedProductionRuntime.Builder builder,
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            ResolvedDeploymentContract resolvedContract
    );
}
