package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Validates: Can the deployed frontend communicate with the backend?
 */
@Component
public class CorsProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "cors"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getCorsConfigured().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();

        ResolvedCapability<List<String>> origins = runtime.getCorsAllowedOrigins();
        if (origins.isDevelopmentOnly() && runtime.isProductionDeployment()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "CORS is configured with wildcard origins in production.",
                    origins.getValue() != null ? origins.getValue().toString() : "*",
                    "Restricted list of production origins",
                    "Restrict CORS allowed origins to authorized production domains.",
                    origins.getSource(),
                    "https://docs.deployrix.com/capabilities/cors"
            ));
        }

        ResolvedCapability<Boolean> creds = runtime.getCorsAllowCredentials();
        if (creds.isDevelopmentOnly() && runtime.isProductionDeployment()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "CORS allows credentials with wildcard origins — this is a security vulnerability.",
                    "allow_credentials=true with origin=*",
                    "Specific origins with credentials",
                    "Replace wildcard origin with specific production domains when credentials are enabled.",
                    creds.getSource(),
                    "https://docs.deployrix.com/capabilities/cors"
            ));
        }

        return report;
    }
}
