package com.autopilot.service.deployment.configurer;

public class DefaultDeploymentContext implements DeploymentContext {
    private final String publicIp;
    private final String applicationDomain;
    private final String routePrefix;
    private final String deploymentMode;

    public DefaultDeploymentContext(String publicIp, String applicationDomain, String routePrefix, String deploymentMode) {
        this.publicIp = publicIp;
        this.applicationDomain = applicationDomain;
        this.routePrefix = routePrefix;
        this.deploymentMode = deploymentMode;
    }

    @Override
    public String getPublicIp() {
        return publicIp;
    }

    @Override
    public String getApplicationDomain() {
        return applicationDomain;
    }

    @Override
    public String getRoutePrefix() {
        return routePrefix;
    }

    @Override
    public String getDeploymentMode() {
        return deploymentMode;
    }
}
