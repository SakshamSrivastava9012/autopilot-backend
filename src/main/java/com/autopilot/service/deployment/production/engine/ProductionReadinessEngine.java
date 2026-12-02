package com.autopilot.service.deployment.production.engine;

import com.autopilot.service.deployment.production.model.ResolvedProductionRuntime;
import com.autopilot.service.deployment.production.report.ProductionReadinessReport;
import com.autopilot.service.deployment.production.validator.ProductionReadinessValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Production Readiness Engine.
 *
 * <p>Runs all registered {@link ProductionReadinessValidator} instances
 * against a {@link ResolvedProductionRuntime}, executing only validators
 * whose capability is active.
 *
 * <p>Adding a new framework requires ZERO changes here.
 * Adding a new capability requires only adding a new validator.
 */
@Component
@RequiredArgsConstructor
public class ProductionReadinessEngine {

    private final List<ProductionReadinessValidator> validators;

    /**
     * Validate the resolved production runtime.
     */
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport aggregated = new ProductionReadinessReport();

        for (ProductionReadinessValidator validator : validators) {
            if (validator.shouldValidate(runtime)) {
                ProductionReadinessReport subReport = validator.validate(runtime);
                aggregated.addAll(subReport);
            }
        }

        return aggregated;
    }
}
