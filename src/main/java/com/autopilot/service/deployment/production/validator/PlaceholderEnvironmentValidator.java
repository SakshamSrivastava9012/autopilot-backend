package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Validates environment secrets and flags placeholder credentials.
 */
@Component
public class PlaceholderEnvironmentValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "placeholder_environment";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getSecrets().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<List<ResolvedSecret>> secretsCap = runtime.getSecrets();

        if (secretsCap.isResolved() && secretsCap.getValue() != null) {
            for (ResolvedSecret secret : secretsCap.getValue()) {
                if (secret.isPlaceholder()) {
                    report.addFinding(new ProductionFinding(
                            ProductionFinding.Severity.ERROR,
                            capability(),
                            "Environment secret for '" + secret.getPurpose() + "' contains a placeholder value.",
                            "placeholder",
                            "Real secure production value",
                            "Replace the placeholder secret '" + secret.getPurpose() + "' with a real production-grade credential.",
                            secret.getSource(),
                            "https://docs.deployrix.com/capabilities/placeholder-environment"
                    ));
                } else if (!secret.isResolved()) {
                    report.addFinding(new ProductionFinding(
                            ProductionFinding.Severity.WARNING,
                            capability(),
                            "Environment secret for '" + secret.getPurpose() + "' is unresolved.",
                            "unresolved",
                            "Valid production credential",
                            "Inject the secret key '" + secret.getPurpose() + "' into the container environment variables.",
                            secret.getSource(),
                            "https://docs.deployrix.com/capabilities/placeholder-environment"
                    ));
                }
            }
        }

        return report;
    }
}
