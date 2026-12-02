package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates configured runtime path write access and boundaries.
 */
@Component
public class WritablePathValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "writable_path";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getDatabaseStorage().isActive() || runtime.getStaticFilesRoot().isActive() || runtime.getMediaRoot().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();

        validatePath(runtime.getDatabaseStorage(), "Database storage path", report);
        validatePath(runtime.getStaticFilesRoot(), "Static files root path", report);
        validatePath(runtime.getMediaRoot(), "Media files root path", report);

        return report;
    }

    private void validatePath(ResolvedCapability<String> pathCap, String pathName, ProductionReadinessReport report) {
        if (pathCap.isResolved()) {
            String path = pathCap.getValue();
            if (path != null && !path.isBlank()) {
                if (path.startsWith("/usr") || path.startsWith("/var/log/") || path.startsWith("/opt") || path.startsWith("/root")) {
                    report.addFinding(new ProductionFinding(
                            ProductionFinding.Severity.WARNING,
                            capability(),
                            pathName + " points to a system directory: " + path,
                            path,
                            "A subpath under /app (e.g. /app/data, /app/static, /app/media)",
                            "Relocate path under the /app user directory to ensure adequate write permissions.",
                            pathCap.getSource(),
                            "https://docs.deployrix.com/capabilities/writable-path"
                    ));
                }
            }
        }
    }
}
