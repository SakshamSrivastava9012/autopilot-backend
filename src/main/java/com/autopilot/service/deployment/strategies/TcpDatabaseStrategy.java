package com.autopilot.service.deployment.strategies;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class TcpDatabaseStrategy implements DatabaseDeploymentStrategy {

    @Override
    public boolean supports(String provider, String dbType) {
        // Fallback for standard network databases
        return !"LOCAL_VOLUME".equalsIgnoreCase(provider) && !"sqlite".equalsIgnoreCase(dbType);
    }

    @Override
    public void executeVerification(String host, int port, String database, List<String> preDeployCommands, String did) {
        System.out.println("🔗 TcpDatabaseStrategy — Injecting TCP connectivity verification to " + host + ":" + port);

        preDeployCommands.add("echo '==================================================='");
        preDeployCommands.add("echo '🔍 VERIFYING DATABASE CONNECTIVITY TO: " + host + ":" + port + "'");
        preDeployCommands.add("for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15; do");
        preDeployCommands.add("  if command -v nc >/dev/null 2>&1; then");
        preDeployCommands.add("    nc -z -w 5 " + host + " " + port + " >/dev/null 2>&1");
        preDeployCommands.add("  else");
        preDeployCommands.add("    timeout 5 bash -c 'cat < /dev/null > /dev/tcp/" + host + "/" + port + "' 2>/dev/null");
        preDeployCommands.add("  fi");
        preDeployCommands.add("  if [ $? -eq 0 ]; then");
        preDeployCommands.add("    echo '✅ Database connectivity verified successfully!'");
        preDeployCommands.add("    break");
        preDeployCommands.add("  fi");
        preDeployCommands.add("  if [ $i -eq 15 ]; then");
        preDeployCommands.add("    echo '❌ ERROR: Database at " + host + ":" + port + " is not reachable from this EC2 instance.'");
        preDeployCommands.add("    exit 1");
        preDeployCommands.add("  fi");
        preDeployCommands.add("  echo 'Waiting for database connectivity... ('$i'/15)'");
        preDeployCommands.add("  sleep 10");
        preDeployCommands.add("done");
        preDeployCommands.add("echo '==================================================='");
    }
}
