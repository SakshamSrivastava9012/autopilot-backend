package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import java.util.Map;

public interface ApplicationBlueprint {
    FrameworkType getFramework();
    int getPort();

    Map<String, String> getFrameworkDefaults();
    Map<String, String> getDeploymentEnvironment();
    Map<String, String> getUserOverrides();

    default String getPath() {
        return null;
    }

    @Deprecated
    default Map<String, String> getUserEnvironment() {
        return getUserOverrides();
    }
}
