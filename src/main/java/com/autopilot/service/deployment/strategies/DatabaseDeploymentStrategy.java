package com.autopilot.service.deployment.strategies;

import java.util.List;

public interface DatabaseDeploymentStrategy {
    boolean supports(String provider, String dbType);
    void executeVerification(String host, int port, String database, List<String> preDeployCommands, String did);
}
