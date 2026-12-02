package com.autopilot.service.deployment.production.validator;

import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.production.report.*;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Validates volume mapping permissions and access requirements.
 */
@Component
public class RuntimePermissionValidator implements ProductionReadinessValidator {

    @Override
    public String capability() {
        return "runtime_permissions";
    }

    @Override
    public boolean shouldValidate(ResolvedProductionRuntime runtime) {
        return runtime.getVolumes().isActive();
    }

    @Override
    public ProductionReadinessReport validate(ResolvedProductionRuntime runtime) {
        ProductionReadinessReport report = new ProductionReadinessReport();
        ResolvedCapability<List<String>> volumes = runtime.getVolumes();

        if (volumes.isResolved() && volumes.getValue() != null) {
            for (String volume : volumes.getValue()) {
                if (volume.contains(":/etc") || volume.contains(":/var/run") || volume.contains(":/root")) {
                    report.addFinding(new ProductionFinding(
                            ProductionFinding.Severity.WARNING,
                            capability(),
                            "Volume mapping exposes a sensitive system target directory: " + volume,
                            volume,
                            "User app data mount path (e.g. /app/data)",
                            "Ensure volumes mount to non-system directories under /app or dedicated storage locations.",
                            volumes.getSource(),
                            "https://docs.deployrix.com/capabilities/runtime-permissions"
                    ));
                }
            }
        }

        return report;
    }
}
