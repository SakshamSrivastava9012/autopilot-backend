package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates SQLite configurations and write paths.
 */
@Component
public class SQLiteValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "sqlite";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getDatabaseEngine().isActive() &&
               "sqlite".equalsIgnoreCase(runtime.getDatabaseEngine().getValue());
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<String> storage = runtime.getDatabaseStorage();
        ResolvedCapability<String> connection = runtime.getDatabaseConnection();

        if (storage.isResolved()) {
            String path = storage.getValue();
            if (path == null || path.isBlank()) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        "SQLite database storage path is empty or not configured.",
                        "empty",
                        "A writable directory subpath (e.g., /app/data/db.sqlite)",
                        "Configure a database storage path to persist SQLite data.",
                        storage.getSource(),
                        "https://docs.deployrix.com/capabilities/sqlite"
                ));
            } else if (path.equals("/") || path.equals("/app") || path.equals("/var/lib")) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.ERROR,
                        capability(),
                        "SQLite database storage directory points to a sensitive system root path: " + path,
                        path,
                        "A dedicated subpath like /app/data/db.sqlite",
                        "Change the SQLite database storage path to a dedicated subpath to avoid file permission issues.",
                        storage.getSource(),
                        "https://docs.deployrix.com/capabilities/sqlite"
                ));
            }
        }

        if (connection.isResolved()) {
            String connStr = connection.getValue();
            if (connStr != null && !connStr.contains("sqlite") && !connStr.contains(".db") && !connStr.contains(".sqlite")) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        "SQLite connection string does not specify a standard sqlite format.",
                        connStr,
                        "sqlite:///app/data/db.sqlite3",
                        "Ensure the SQLite connection string starts with sqlite:/// or jdbc:sqlite:.",
                        connection.getSource(),
                        "https://docs.deployrix.com/capabilities/sqlite"
                ));
            }
        }

        return report;
    }
}
