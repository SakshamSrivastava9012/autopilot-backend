package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates: Will the application function correctly behind a reverse proxy?
 */
@Component
public class ReverseProxyProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "reverse_proxy"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getProxyTrustEnabled().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<Boolean> proxy = runtime.getProxyTrustEnabled();

        if (proxy.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "Reverse proxy trust is not configured. The application will not correctly handle forwarded headers behind Nginx/Traefik.",
                    "unresolved",
                    "Proxy trust enabled",
                    "Enable proxy header forwarding in your application.",
                    proxy.getSource(),
                    "https://docs.deployrix.com/capabilities/reverse-proxy"
            ));
        }

        return report;
    }
}
