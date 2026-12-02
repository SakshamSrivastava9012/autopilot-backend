package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class FastApiDeploymentConfigurer implements FrameworkDeploymentConfigurer {
    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.FASTAPI;
    }

    @Override
    public Map<String, String> buildEnvironment(DeploymentContext context, ApplicationBlueprint blueprint) {
        Map<String, String> env = new HashMap<>();
        env.put("PYTHONUNBUFFERED", "1");

        if (blueprint.getUserEnvironment() != null) {
            env.putAll(blueprint.getUserEnvironment());
        }
        return env;
    }
}
