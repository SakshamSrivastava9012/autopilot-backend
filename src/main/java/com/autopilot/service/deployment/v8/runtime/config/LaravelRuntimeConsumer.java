package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class LaravelRuntimeConsumer extends FallbackRuntimeConfigurationConsumer {

    public LaravelRuntimeConsumer(SSMDeployService ssmDeployService) {
        super(ssmDeployService);
    }

    @Override
    public boolean supports(String framework) {
        if (framework == null) return false;
        String fw = framework.toLowerCase();
        return fw.contains("laravel") || fw.contains("php") || fw.contains("symfony");
    }

    @Override
    public RuntimeConfigurationConsumptionSnapshot consume(
            String instanceId,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        try {
            // Try artisan config query
            String cmd = "docker exec " + containerName + " php artisan config:show app --json 2>/dev/null || true";
            String output = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, credentials);
            if (output != null && output.trim().startsWith("{")) {
                Map<String, String> containerEnv = getContainerEnv(instanceId, containerName, region, credentials);
                List<String> hosts = new ArrayList<>();
                if (containerEnv.containsKey("APP_URL")) {
                    hosts.add(containerEnv.get("APP_URL"));
                }
                return RuntimeConfigurationConsumptionSnapshot.builder()
                        .hostValidation(hosts)
                        .databaseUrl(containerEnv.getOrDefault("DB_HOST", ""))
                        .cacheUrl(containerEnv.getOrDefault("REDIS_HOST", ""))
                        .health("/api/health")
                        .build();
            }
        } catch (Exception ignored) {}

        return super.consume(instanceId, containerName, region, credentials, injectedEnv);
    }
}
