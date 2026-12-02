package com.autopilot.service.deployment.configurer;

import java.util.Map;

public interface FrameworkDeploymentConfigurer {

    boolean supports(ApplicationBlueprint blueprint);

    Map<String,String> buildEnvironment(
            DeploymentContext context,
            ApplicationBlueprint blueprint);
}
