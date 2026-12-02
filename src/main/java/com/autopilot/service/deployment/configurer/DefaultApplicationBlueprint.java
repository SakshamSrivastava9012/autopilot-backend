package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import java.util.Map;
import java.util.HashMap;

public class DefaultApplicationBlueprint implements ApplicationBlueprint {
    private final FrameworkType framework;
    private final int port;
    private final Map<String, String> frameworkDefaults;
    private final Map<String, String> deploymentEnvironment;
    private final Map<String, String> userOverrides;
    private final String path;

    public DefaultApplicationBlueprint(FrameworkType framework, int port, Map<String, String> userEnvironment) {
        this(framework, port, null, null, userEnvironment, null);
    }

    public DefaultApplicationBlueprint(
            FrameworkType framework,
            int port,
            Map<String, String> frameworkDefaults,
            Map<String, String> deploymentEnvironment,
            Map<String, String> userOverrides) {
        this(framework, port, frameworkDefaults, deploymentEnvironment, userOverrides, null);
    }

    public DefaultApplicationBlueprint(
            FrameworkType framework,
            int port,
            Map<String, String> frameworkDefaults,
            Map<String, String> deploymentEnvironment,
            Map<String, String> userOverrides,
            String path) {
        this.framework = framework;
        this.port = port;
        this.frameworkDefaults = frameworkDefaults != null ? frameworkDefaults : new HashMap<>();
        this.deploymentEnvironment = deploymentEnvironment != null ? deploymentEnvironment : new HashMap<>();
        this.userOverrides = userOverrides != null ? userOverrides : new HashMap<>();
        this.path = path;
    }

    @Override
    public FrameworkType getFramework() {
        return framework;
    }

    public int getPort() {
        return port;
    }

    @Override
    public Map<String, String> getFrameworkDefaults() {
        return frameworkDefaults;
    }

    @Override
    public Map<String, String> getDeploymentEnvironment() {
        return deploymentEnvironment;
    }

    @Override
    public Map<String, String> getUserOverrides() {
        return userOverrides;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public Map<String, String> getUserEnvironment() {
        return userOverrides;
    }
}
