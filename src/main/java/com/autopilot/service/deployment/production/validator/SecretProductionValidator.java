package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Validates: Are all required secrets present and production-safe?
 * Never searches for SECRET_KEY, JWT_SECRET, APP_SECRET by name.
 */
@Component
public class SecretProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "secrets"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getSecrets().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<List<ResolvedSecret>> cap = runtime.getSecrets();
        if (!cap.isResolved() || cap.getValue() == null) return report;

        for (ResolvedSecret secret : cap.getValue()) {
            if (!secret.isResolved()) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.ERROR,
                        capability(),
                        "Required secret for '" + secret.getPurpose() + "' is not configured.",
                        "missing",
                        "A strong, randomly generated production secret",
                        "Provide a production-safe value for the " + secret.getPurpose() + " secret.",
                        secret.getSource(),
                        "https://docs.deployrix.com/capabilities/secrets"
                ));
            } else if (secret.isPlaceholder()) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.ERROR,
                        capability(),
                        "Secret for '" + secret.getPurpose() + "' contains a development placeholder.",
                        "placeholder",
                        "A strong, randomly generated production secret",
                        "Replace the placeholder value with a cryptographically secure production secret.",
                        secret.getSource(),
                        "https://docs.deployrix.com/capabilities/secrets"
                ));
            }
        }

        return report;
    }
}
