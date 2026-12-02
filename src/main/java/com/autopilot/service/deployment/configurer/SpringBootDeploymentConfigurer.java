package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class SpringBootDeploymentConfigurer implements FrameworkDeploymentConfigurer {
    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.SPRING_BOOT;
    }

    @Override
    public Map<String, String> buildEnvironment(DeploymentContext context, ApplicationBlueprint blueprint) {
        Map<String, String> env = new HashMap<>();
        env.put("SPRING_PROFILES_ACTIVE", "prod");

        if (blueprint.getUserEnvironment() != null) {
            env.putAll(blueprint.getUserEnvironment());
        }
        return env;
    }
}
