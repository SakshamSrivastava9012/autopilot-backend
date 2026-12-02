package com.autopilot.service.deployment.configurer;

public interface DeploymentContext {
    String getPublicIp();
    String getApplicationDomain();
    String getRoutePrefix();
    String getDeploymentMode();
}
