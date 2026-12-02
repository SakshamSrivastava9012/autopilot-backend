package com.autopilot.service.deployment.strategies;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class LocalVolumeDatabaseStrategy implements DatabaseDeploymentStrategy {

    @Override
    public boolean supports(String provider, String dbType) {
        return "LOCAL_VOLUME".equalsIgnoreCase(provider) || "sqlite".equalsIgnoreCase(dbType);
    }

    @Override
    public void executeVerification(String host, int port, String database, List<String> preDeployCommands, String did) {
        System.out.println("💾 LocalVolumeDatabaseStrategy — Skipping TCP and executing local volume verification for deployment: " + did);

        String volumeName = "deployrix-db-" + did;

        preDeployCommands.add("echo '==================================================='");
        preDeployCommands.add("echo '🔍 VERIFYING SQLITE LOCAL VOLUME FOR DEPLOYMENT: " + did + "'");
        preDeployCommands.add("docker volume create --driver local " + volumeName + " 2>/dev/null || true");
        preDeployCommands.add("VOLUME_PATH=$(docker volume inspect --format '{{ .Mountpoint }}' " + volumeName + " 2>/dev/null || echo '')");
        preDeployCommands.add("if [ -n \"$VOLUME_PATH\" ]; then");
        preDeployCommands.add("  echo \"Volume path on host: $VOLUME_PATH\"");
        preDeployCommands.add("  mkdir -p \"$VOLUME_PATH\"");
        preDeployCommands.add("  if touch \"$VOLUME_PATH/write_test.db\" && rm \"$VOLUME_PATH/write_test.db\"; then");
        preDeployCommands.add("    echo '✅ SQLite volume is ready and writeable!'");
        preDeployCommands.add("  else");
        preDeployCommands.add("    echo '❌ ERROR: SQLite volume is not writeable!'");
        preDeployCommands.add("    exit 1");
        preDeployCommands.add("  fi");
        preDeployCommands.add("else");
        preDeployCommands.add("  echo '⚠️ Could not resolve volume mountpoint, proceeding...'");
        preDeployCommands.add("fi");
        preDeployCommands.add("echo '==================================================='");
    }
}
