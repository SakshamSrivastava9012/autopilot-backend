package com.deployrix.engine.v2.plugin;

import com.deployrix.engine.v2.model.RuntimeSpec;
import java.util.List;

public interface HealthCheckStrategy {
    List<String> getHealthCommand(RuntimeSpec spec);
    List<Integer> getExpectedStatusCodes();
    int getInitialDelaySeconds();
    int getPeriodSeconds();
}
