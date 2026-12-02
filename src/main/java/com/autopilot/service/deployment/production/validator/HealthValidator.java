package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates target health check routes and adaptive configurations.
 */
@Component
public class HealthValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "health";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getHealthEndpoint().isActive() || runtime.getReadinessEndpoint().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();

        validateEndpoint(runtime.getHealthEndpoint(), "Health probe endpoint", report);
        validateEndpoint(runtime.getReadinessEndpoint(), "Readiness probe endpoint", report);

        return report;
    }

    private void validateEndpoint(ResolvedCapability<String> endpointCap, String endpointName, ProductionReadinessReport report) {
        if (endpointCap.isResolved()) {
            String val = endpointCap.getValue();
            if (val == null || val.isBlank()) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        endpointName + " is empty or not configured.",
                        "empty",
                        "A valid path like /health or /",
                        "Configure a valid health or readiness probe route.",
                        endpointCap.getSource(),
                        "https://docs.deployrix.com/capabilities/health"
                    ));
            } else if (!val.startsWith("/") && !val.contains(":") && !val.equalsIgnoreCase("tcp")) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        endpointName + " does not start with a leading slash: " + val,
                        val,
                        "Route path starting with slash (e.g. /" + val + ")",
                        "Add a leading slash to the health/readiness probe path definition.",
                        endpointCap.getSource(),
                        "https://docs.deployrix.com/capabilities/health"
                    ));
            }
        }
    }
}
