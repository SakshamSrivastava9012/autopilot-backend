package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates: Does the application have a valid production database?
 * Never checks DATABASE_URL, SPRING_DATASOURCE_URL, etc.
 */
@Component
public class DatabaseProductionValidator implements ProductionReadinessValidator {

    @Override public String capability() { return "database"; }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getDatabaseEngine().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<String> conn = runtime.getDatabaseConnection();

        if (conn.isDevelopmentOnly() && runtime.isProductionDeployment()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.ERROR,
                    capability(),
                    "Database connection points to a development-only resource in production mode.",
                    conn.getValue(),
                    "Production database connection",
                    "Configure a non-localhost, production-grade database connection.",
                    conn.getSource(),
                    "https://docs.deployrix.com/capabilities/database"
            ));
        }

        // Unresolved connection for an active database is a warning (provider may inject it later)
        if (conn.isUnresolved()) {
            report.addFinding(new ProductionFinding(
                    ProductionFinding.Severity.WARNING,
                    capability(),
                    "Database engine is active (" + runtime.getDatabaseEngine().getValue() + ") but connection could not be resolved.",
                    "unresolved",
                    "Valid " + runtime.getDatabaseEngine().getValue() + " connection",
                    "Ensure the database connection is provided via environment, config, or provider contract.",
                    conn.getSource(),
                    "https://docs.deployrix.com/capabilities/database"
            ));
        }

        return report;
    }
}
