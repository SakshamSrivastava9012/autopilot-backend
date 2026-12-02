package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates container runtime user configuration.
 */
@Component
public class RuntimeUserValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "runtime_user";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getContainerRuntime().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<String> user = runtime.getContainerRuntime();

        if (user.isResolved()) {
            String runtimeUserVal = user.getValue();
            if (runtimeUserVal != null && (runtimeUserVal.toLowerCase().contains("root") || runtimeUserVal.equals("0"))) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        "Container is configured to run as root user.",
                        runtimeUserVal,
                        "Non-root runtime user (e.g. appuser, node, django)",
                        "Configure a non-root runtime user in Dockerfile or deployment blueprint for enhanced security.",
                        user.getSource(),
                        "https://docs.deployrix.com/capabilities/runtime-user"
                ));
            }
        }

        return report;
    }
}
