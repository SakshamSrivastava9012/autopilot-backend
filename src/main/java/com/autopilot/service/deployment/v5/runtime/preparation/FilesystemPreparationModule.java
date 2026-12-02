package com.autopilot.service.deployment.v5.runtime.preparation;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import org.springframework.stereotype.Component;

@Component
public class FilesystemPreparationModule implements PreparationModule {

    @Override
    public boolean supports(RuntimeExecutionContract contract, String sqlitePath) {
        return true;
    }

    @Override
    public void appendPrepareCommands(StringBuilder script, RuntimeExecutionContract contract, String sqlitePath) {
        String appRoot = (contract != null && contract.getApplicationRoot() != null) ? contract.getApplicationRoot() : "/app/src";
        if (appRoot.isBlank()) {
            appRoot = "/app/src";
        }

        script.append("# --- Filesystem & Permissions Preparation Module ---\n");
        script.append("RUNNING_UID=$(id -u appuser 2>/dev/null || id -u node 2>/dev/null || id -u 1000 2>/dev/null || echo 999)\n");
        script.append("RUNNING_GID=$(id -g appuser 2>/dev/null || id -g node 2>/dev/null || id -g 1000 2>/dev/null || echo 999)\n");
        script.append("WD=\"").append(appRoot).append("\"\n");
        script.append("if [ ! -d \"$WD\" ]; then\n");
        script.append("  WD=\"/app\"\n");
        script.append("fi\n");
        script.append("chown -R \"$RUNNING_UID:$RUNNING_GID\" \"$WD\" 2>/dev/null || true\n\n");
    }
}
