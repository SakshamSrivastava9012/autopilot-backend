package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates: Is the application configured for production mode with debug disabled?
 */
@Component
public class SecurityProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "security"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.isProductionDeployment();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();

        // Production mode
        ResolvedCapability<Boolean> prodMode = runtime.getProductionMode();
        if (prodMode.isDevelopmentOnly()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "Application is configured in development mode for a production deployment.",
                    "development",
                    "production",
                    "Switch the application to production mode.",
                    prodMode.getSource(),
                    "https://docs.deployrix.com/capabilities/security"
            ));
        }

        // Debug disabled
        ResolvedCapability<Boolean> debug = runtime.getDebugDisabled();
        if (debug.isDevelopmentOnly()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "Debug mode is enabled for a production deployment.",
                    "debug=true",
                    "debug=false",
                    "Disable debug mode in production configuration.",
                    debug.getSource(),
                    "https://docs.deployrix.com/capabilities/security"
            ));
        }

        // HTTPS redirection
        ResolvedCapability<Boolean> https = runtime.getHttpsRedirection();
        if (https.isActive() && https.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "HTTPS redirection is not configured.",
                    "unresolved",
                    "HTTPS redirection enabled",
                    "Enable HTTPS redirection to enforce secure connections.",
                    https.getSource(),
                    "https://docs.deployrix.com/capabilities/security"
            ));
        }

        // Secure headers
        ResolvedCapability<Boolean> headers = runtime.getSecureHeaders();
        if (headers.isActive() && headers.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "Secure HTTP headers are not configured.",
                    "unresolved",
                    "Security headers enabled (e.g. Helmet, security middleware)",
                    "Enable secure HTTP headers middleware.",
                    headers.getSource(),
                    "https://docs.deployrix.com/capabilities/security"
            ));
        }

        return report;
    }
}
