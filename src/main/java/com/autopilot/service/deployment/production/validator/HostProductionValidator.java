package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Validates: Can this application safely accept requests from the deployment domain?
 * Never checks ALLOWED_HOSTS, config.hosts, AllowedHosts, etc. by name.
 */
@Component
public class HostProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "host_validation"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getTrustedHosts().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<List<String>> hosts = runtime.getTrustedHosts();

        if (hosts.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.ERROR,
                    capability(),
                    "Host validation is required but not configured.",
                    "unresolved",
                    "List of trusted hosts including the deployment domain",
                    "Configure the host validation mechanism in your application to accept requests from " + runtime.getPublicIp() + ".",
                    hosts.getSource(),
                    "https://docs.deployrix.com/capabilities/host-validation"
            ));
        } else if (hosts.isDevelopmentOnly()) {
            List<String> val = hosts.getValue();
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.ERROR,
                    capability(),
                    "Host validation is configured with an empty or development-only value.",
                    val != null ? val.toString() : "empty",
                    "Non-empty list including " + runtime.getPublicIp(),
                    "Configure trusted hosts to include your deployment domain.",
                    hosts.getSource(),
                    "https://docs.deployrix.com/capabilities/host-validation"
            ));
        }

        return report;
    }
}
