package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/** Validates: Is a valid port configured for the HTTP server? */
@Component
public class HttpProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "http_server"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getPort().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<Integer> port = runtime.getPort();

        if (port.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.ERROR,
                    capability(),
                    "Application port is not configured.",
                    "unresolved",
                    "A valid positive port",
                    "Configure a valid port for the HTTP server.",
                    port.getSource(),
                    "https://docs.deployrix.com/capabilities/http"
            ));
        } else if (port.isResolved() && port.getValue() != null && port.getValue() <= 0) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.ERROR,
                    capability(),
                    "Application port is invalid: " + port.getValue(),
                    String.valueOf(port.getValue()),
                    "A valid positive port (e.g. 8080, 3000)",
                    "Set a valid positive port for the HTTP server.",
                    port.getSource(),
                    "https://docs.deployrix.com/capabilities/http"
            ));
        }

        return report;
    }
}
