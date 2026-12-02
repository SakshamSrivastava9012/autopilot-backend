package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import java.util.Map;

public interface RuntimeConfigurationConsumer {
    boolean supports(String framework);

    RuntimeConfigurationConsumptionSnapshot consume(
        String instanceId,
        String containerName,
        String region,
        AwsCredentialsDto credentials,
        Map<String, String> injectedEnv
    );
}
