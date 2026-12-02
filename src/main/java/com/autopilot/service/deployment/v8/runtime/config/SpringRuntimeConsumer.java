package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class SpringRuntimeConsumer extends FallbackRuntimeConfigurationConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public SpringRuntimeConsumer(SSMDeployService ssmDeployService) {
        super(ssmDeployService);
    }

    @Override
    public boolean supports(String framework) {
        if (framework == null) return false;
        String fw = framework.toLowerCase();
        return fw.contains("spring") || fw.contains("boot") || fw.contains("quarkus")
                || fw.contains("micronaut") || fw.contains("dropwizard")
                || fw.contains("javalin") || fw.contains("ktor");
    }

    @Override
    public RuntimeConfigurationConsumptionSnapshot consume(
            String instanceId,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        try {
            // Try querying actuator env endpoint inside the container
            String cmd = "docker exec " + containerName + " curl -s http://localhost:8080/actuator/env 2>/dev/null || true";
            String output = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, credentials);
            if (output != null && output.trim().startsWith("{")) {
                Map<String, Object> map = objectMapper.readValue(output, Map.class);

                Map<String, String> containerEnv = getContainerEnv(instanceId, containerName, region, credentials);
                String dbUrl = containerEnv.getOrDefault("SPRING_DATASOURCE_URL", "");
                String cacheUrl = containerEnv.getOrDefault("SPRING_DATA_REDIS_HOST", "");

                List<String> hosts = new ArrayList<>();
                if (containerEnv.containsKey("ALLOWED_HOSTS")) {
                    hosts.addAll(Arrays.asList(containerEnv.get("ALLOWED_HOSTS").split(",")));
                }

                return RuntimeConfigurationConsumptionSnapshot.builder()
                        .hostValidation(hosts)
                        .databaseUrl(dbUrl)
                        .cacheUrl(cacheUrl)
                        .health("/actuator/health")
                        .build();
            }
        } catch (Exception ignored) {}

        return super.consume(instanceId, containerName, region, credentials, injectedEnv);
    }
}
