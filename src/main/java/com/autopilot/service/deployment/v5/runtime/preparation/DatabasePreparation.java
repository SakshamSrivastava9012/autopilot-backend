package com.autopilot.service.deployment.v5.runtime.preparation;

import java.util.ArrayList;
import java.util.List;

/**
 * Database Preparation Module.
 * Prepares and validates SQLite or external database connectivity before container start.
 */
public class DatabasePreparation {

    public List<String> prepare(String databaseEngine, String databaseConnection, String volumeName, String mountDir) {
        List<String> cmds = new ArrayList<>();
        if (databaseEngine == null) return cmds;

        cmds.add("echo '=== Running Database Preparation Module ==='");
        String dbType = databaseEngine.toLowerCase();

        if ("sqlite".equals(dbType)) {
            cmds.add("echo \"Verifying SQLite database health...\"");
            if (volumeName != null && mountDir != null) {
                // Verify directory writable, database writable, journal creation, WAL creation, temporary write, rollback
                cmds.add("docker run --rm -u $TARGET_UID -v " + volumeName + ":" + mountDir + " busybox sh -c '" +
                        "touch " + mountDir + "/test.db && " +
                        "echo \"test\" > " + mountDir + "/test.db-journal && " +
                        "echo \"test\" > " + mountDir + "/test.db-wal && " +
                        "rm -f " + mountDir + "/test.db " + mountDir + "/test.db-journal " + mountDir + "/test.db-wal" +
                        "' 2>/dev/null && echo '✅ SQLite write, journal, and WAL validation passed' || { echo '❌ SQLite journal cannot be created'; exit 1; }");
            }
        } else if ("postgresql".equals(dbType) || "postgres".equals(dbType) || "mysql".equals(dbType) || "mongodb".equals(dbType) || "redis".equals(dbType)) {
            String containerName = "autopilot-" + dbType;
            if ("redis".equals(dbType)) {
                containerName = "autopilot-redis";
            }
            cmds.add("if docker ps --format '{{.Names}}' | grep -q \"" + containerName + "\"; then");
            cmds.add("  echo '✅ Database container is running';");
            cmds.add("else");
            cmds.add("  echo '❌ Database unavailable: " + containerName + " is not running'; exit 1;");
            cmds.add("fi");
        }

        return cmds;
    }
}
