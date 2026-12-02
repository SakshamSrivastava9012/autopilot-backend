package com.autopilot.service.deployment.validation;

import com.autopilot.service.deployment.configurer.ApplicationBlueprint;
import com.autopilot.service.deployment.configurer.DeploymentContext;
import com.autopilot.service.deployment.configurer.ImmutableEnvironmentContract;
import org.springframework.stereotype.Component;

/**
 * @deprecated Legacy generic validator. Retained for backward compatibility
 * with the Spring DI container. All validation logic has been migrated to
 * the production readiness engine. This validator is a no-op.
 */
@Deprecated
@Component
public class GenericReadinessValidator implements DeploymentReadinessValidator {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return true;
    }

    @Override
    public boolean isAssociatedComponentPresent(
            DependencyGraph dependencyGraph,
            ResolvedDeploymentContract resolvedContract,
            ApplicationBlueprint blueprint) {
        return true;
    }

    @Override
    public ValidationReport validate(
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            DependencyGraph dependencyGraph,
            ResolvedDeploymentContract resolvedContract) {
        // No-op: all validation is now handled by ProductionReadinessEngine
        return new ValidationReport();
    }
}
