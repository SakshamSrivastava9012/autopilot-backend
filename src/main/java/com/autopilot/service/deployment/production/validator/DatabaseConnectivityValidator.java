package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates database connectivity credentials and URI format.
 */
@Component
public class DatabaseConnectivityValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "database_connectivity";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getDatabaseConnection().isActive() && runtime.getDatabaseEngine().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<String> connection = runtime.getDatabaseConnection();

        if (connection.isResolved()) {
            String connVal = connection.getValue();
            if (connVal != null) {
                if (connVal.contains("placeholder") || connVal.contains("changeme") || connVal.contains("YOUR_PASSWORD")) {
                    report.addFinding(new ProductionFinding(
                            ProductionFinding.Severity.ERROR,
                            capability(),
                            "Database connection URL contains placeholder credentials.",
                            connVal,
                            "Production database connection URI with valid credentials",
                            "Update your database connection string/credentials with correct production parameters.",
                            connection.getSource(),
                            "https://docs.deployrix.com/capabilities/database-connectivity"
                    ));
                }

                if (runtime.isProductionDeployment() && (connVal.contains("localhost") || connVal.contains("127.0.0.1"))) {
                    // Check if it's SQLite (which is local and allowed)
                    String engine = runtime.getDatabaseEngine().getValue();
                    if (engine != null && !"sqlite".equalsIgnoreCase(engine)) {
                        report.addFinding(new ProductionFinding(
                                ProductionFinding.Severity.WARNING,
                                capability(),
                                "Non-SQLite database connection URL points to localhost in production mode.",
                                connVal,
                                "External database host URI (e.g., RDS endpoint or container network host)",
                                "Verify database connection configuration; external databases should point to non-localhost addresses.",
                                connection.getSource(),
                                "https://docs.deployrix.com/capabilities/database-connectivity"
                        ));
                    }
                }
            }
        }

        return report;
    }
}
