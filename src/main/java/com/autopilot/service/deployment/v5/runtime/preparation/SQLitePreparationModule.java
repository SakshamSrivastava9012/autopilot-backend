package com.autopilot.service.deployment.v5.runtime.preparation;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import org.springframework.stereotype.Component;

@Component
public class SQLitePreparationModule implements PreparationModule {

    @Override
    public boolean supports(RuntimeExecutionContract contract, String sqlitePath) {
        return sqlitePath != null && !sqlitePath.isBlank();
    }

    @Override
    public void appendPrepareCommands(StringBuilder script, RuntimeExecutionContract contract, String sqlitePath) {
        if (sqlitePath == null || sqlitePath.isBlank()) {
            return;
        }

        String appRoot = (contract != null && contract.getApplicationRoot() != null) ? contract.getApplicationRoot() : "/app/src";
        if (appRoot.isBlank()) {
            appRoot = "/app/src";
        }

        script.append("# --- SQLite Database & Volume Preparation Module ---\n");
        script.append("RUNNING_UID=$(id -u appuser 2>/dev/null || id -u node 2>/dev/null || id -u 1000 2>/dev/null || echo 999)\n");
        script.append("RUNNING_GID=$(id -g appuser 2>/dev/null || id -g node 2>/dev/null || id -g 1000 2>/dev/null || echo 999)\n");

        script.append("mkdir -p /app/data\n");
        script.append("chown -R \"$RUNNING_UID:$RUNNING_GID\" /app/data 2>/dev/null || true\n");
        script.append("chmod 775 /app/data\n");

        script.append("WD=\"").append(appRoot).append("\"\n");
        script.append("if [ ! -d \"$WD\" ]; then\n");
        script.append("  WD=\"/app\"\n");
        script.append("fi\n");

        script.append("DB_FILE=\"").append(sqlitePath).append("\"\n");
        script.append("if [ -n \"$DB_FILE\" ]; then\n");
        script.append("  FILENAME=$(basename \"$DB_FILE\")\n");
        script.append("  TARGET=\"/app/data/$FILENAME\"\n");
        script.append("  DB_PATH=\"$WD/$DB_FILE\"\n");

        script.append("  if [ -f \"$DB_PATH\" ] && [ ! -L \"$DB_PATH\" ]; then\n");
        script.append("    if [ ! -f \"$TARGET\" ]; then\n");
        script.append("      cp \"$DB_PATH\" \"$TARGET\"\n");
        script.append("    fi\n");
        script.append("    rm -f \"$DB_PATH\"\n");
        script.append("  fi\n");

        script.append("  if [ ! -f \"$TARGET\" ]; then\n");
        script.append("    touch \"$TARGET\"\n");
        script.append("  fi\n");

        script.append("  chown \"$RUNNING_UID:$RUNNING_GID\" \"$TARGET\" 2>/dev/null || true\n");
        script.append("  chmod 664 \"$TARGET\" 2>/dev/null || true\n");
        script.append("  mkdir -p \"$(dirname \"$DB_PATH\")\" 2>/dev/null || true\n");
        script.append("  ln -sf \"$TARGET\" \"$DB_PATH\"\n");
        script.append("  chown -h \"$RUNNING_UID:$RUNNING_GID\" \"$DB_PATH\" 2>/dev/null || true\n");
        script.append("fi\n\n");
    }
}
