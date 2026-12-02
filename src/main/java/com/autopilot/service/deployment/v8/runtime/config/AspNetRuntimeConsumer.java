package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AspNetRuntimeConsumer extends FallbackRuntimeConfigurationConsumer {

    public AspNetRuntimeConsumer(SSMDeployService ssmDeployService) {
        super(ssmDeployService);
    }

    @Override
    public boolean supports(String framework) {
        if (framework == null) return false;
        String fw = framework.toLowerCase();
        return fw.contains("aspnet") || fw.contains("dotnet") || fw.contains("csharp") || fw.contains(".net");
    }

    @Override
    public RuntimeConfigurationConsumptionSnapshot consume(
            String instanceId,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        return super.consume(instanceId, containerName, region, credentials, injectedEnv);
    }
}
