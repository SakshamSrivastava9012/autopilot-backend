package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;

/**
 * Validates the safety and configuration of filesystem directories.
 */
@Component
public class FilesystemValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "filesystem";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getStaticFilesRoot().isActive() || runtime.getMediaRoot().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();

        ResolvedCapability<String> staticRoot = runtime.getStaticFilesRoot();
        if (staticRoot.isResolved()) {
            String path = staticRoot.getValue();
            if (path != null && (path.equals("/") || path.equals("/app") || path.equals("/etc"))) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        "Static files root points to a critical system directory: " + path,
                        path,
                        "A dedicated sub-directory (e.g., /app/static)",
                        "Configure a separate static directory path to prevent system/source file overwrites.",
                        staticRoot.getSource(),
                        "https://docs.deployrix.com/capabilities/filesystem"
                ));
            }
        }

        ResolvedCapability<String> mediaRoot = runtime.getMediaRoot();
        if (mediaRoot.isResolved()) {
            String path = mediaRoot.getValue();
            if (path != null && (path.equals("/") || path.equals("/app") || path.equals("/etc"))) {
                report.addFinding(new ProductionFinding(
                        ProductionFinding.Severity.WARNING,
                        capability(),
                        "Media files root points to a critical system directory: " + path,
                        path,
                        "A dedicated sub-directory (e.g., /app/media)",
                        "Configure a separate media directory path to keep uploads isolated.",
                        mediaRoot.getSource(),
                        "https://docs.deployrix.com/capabilities/filesystem"
                ));
            }
        }

        return report;
    }
}
