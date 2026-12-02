package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.ResolvedProductionRuntime;
import com.autopilot.service.deployment.production.report.ProductionReadinessReport;

/**
 * Production Readiness Validator interface.
 *
 * <p>Validators consume ONLY the {@link ResolvedProductionRuntime}.
 * They have ZERO knowledge of frameworks.
 * They never inspect environment variable names, configuration file names,
 * or any other framework implementation detail.
 *
 * <p>Each validator targets a single deployment capability.
 */
public interface ProductionReadinessValidator {

    /**
     * Returns the capability name this validator targets.
     * Used for execution planning and reporting.
     */
    String capability();

    /**
     * Returns true if this validator should execute for the given runtime.
     * Validators whose capability is NOT_APPLICABLE are automatically skipped.
     */
    boolean shouldValidate(ResolvedProductionRuntime runtime);

    /**
     * Validate the resolved production runtime and return findings.
     */
    ProductionReadinessReport validate(ResolvedProductionRuntime runtime);
}
