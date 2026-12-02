package com.deployrix.engine.v2.plugin;

public interface FrameworkPlugin {
    String getFrameworkId();
    FrameworkDetector getDetector();
    RuntimeResolver getRuntimeResolver();
    DockerGenerator getDockerGenerator();
    HealthCheckStrategy getHealthStrategy();
}
