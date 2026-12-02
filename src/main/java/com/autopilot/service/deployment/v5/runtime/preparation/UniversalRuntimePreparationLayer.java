package com.autopilot.service.deployment.v5.runtime.preparation;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Universal Runtime Preparation Layer.
 * Orchestrates prep modules based on resolved requirements before container startup.
 */
@Component
public class UniversalRuntimePreparationLayer {

    private final FilesystemPreparation filesystemPrep = new FilesystemPreparation();
    private final DatabasePreparation databasePrep = new DatabasePreparation();
    private final EnvironmentPreparation environmentPrep = new EnvironmentPreparation();
    private final HealthPreparation healthPrep = new HealthPreparation();
    private final SecurityPreparation securityPrep = new SecurityPreparation();
    private final RuntimePreparation runtimePrep = new RuntimePreparation();

    public List<String> prepareRuntime(
            String image,
            String containerName,
            String volumeName,
            String mountDir,
            String databaseEngine,
            String databaseConnection,
            List<String> envFlags,
            String framework,
            String healthPath,
            String protocol
    ) {
        List<String> cmds = new ArrayList<>();
        cmds.add("echo '🛡️ Running Deployrix Universal Runtime Preparation Layer 🛡️'");

        cmds.addAll(filesystemPrep.prepare(image, volumeName, mountDir, containerName));
        cmds.addAll(databasePrep.prepare(databaseEngine, databaseConnection, volumeName, mountDir));
        cmds.addAll(environmentPrep.prepare(envFlags));
        cmds.addAll(healthPrep.prepare(healthPath, protocol));
        cmds.addAll(securityPrep.prepare());
        cmds.addAll(runtimePrep.prepare(image, framework));

        cmds.add("echo '✅ Deployrix Universal Runtime Preparation completed successfully'");
        return cmds;
    }
}
