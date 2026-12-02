package com.autopilot.service.deployment.validation;

import com.autopilot.service.deployment.configurer.ApplicationBlueprint;
import com.autopilot.service.deployment.configurer.DeploymentContext;
import com.autopilot.service.deployment.configurer.ImmutableEnvironmentContract;

/**
 * @deprecated This interface is retained only for backward compatibility with legacy
 * framework-specific validators. All new validation MUST use the
 * {@link com.autopilot.service.deployment.production.validator.ProductionReadinessValidator}
 * interface instead.
 */
@Deprecated
public interface DeploymentReadinessValidator {

    boolean supports(ApplicationBlueprint blueprint);

    ValidationReport validate(
        DeploymentContext context,
        ApplicationBlueprint blueprint,
        ImmutableEnvironmentContract environment,
        DependencyGraph dependencyGraph,
        ResolvedDeploymentContract resolvedContract
    );

    default boolean isAssociatedComponentPresent(
        DependencyGraph dependencyGraph,
        ResolvedDeploymentContract resolvedContract,
        ApplicationBlueprint blueprint
    ) {
        return true;
    }
}
