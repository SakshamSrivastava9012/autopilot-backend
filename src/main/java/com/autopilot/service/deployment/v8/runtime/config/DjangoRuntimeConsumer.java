package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DjangoRuntimeConsumer extends FallbackRuntimeConfigurationConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DjangoRuntimeConsumer(SSMDeployService ssmDeployService) {
        super(ssmDeployService);
    }

    @Override
    public boolean supports(String framework) {
        return "django".equalsIgnoreCase(framework);
    }

    @Override
    public RuntimeConfigurationConsumptionSnapshot consume(
            String instanceId,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        try {
            String cmd = "docker exec " + containerName + " python manage.py shell -c \"" +
                    "from django.conf import settings; import json; " +
                    "data = {'ALLOWED_HOSTS': list(settings.ALLOWED_HOSTS) if settings.ALLOWED_HOSTS else [], " +
                    "'DEBUG': settings.DEBUG, " +
                    "'CSRF_TRUSTED_ORIGINS': list(settings.CSRF_TRUSTED_ORIGINS) if hasattr(settings, 'CSRF_TRUSTED_ORIGINS') and settings.CSRF_TRUSTED_ORIGINS else []}; " +
                    "print('JSON_START' + json.dumps(data) + 'JSON_END')\" 2>/dev/null || true";

            String output = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, credentials);
            if (output != null && output.contains("JSON_START") && output.contains("JSON_END")) {
                int start = output.indexOf("JSON_START") + 10;
                int end = output.indexOf("JSON_END");
                String json = output.substring(start, end).trim();

                Map<String, Object> map = objectMapper.readValue(json, Map.class);
                List<String> hosts = (List<String>) map.get("ALLOWED_HOSTS");
                List<String> csrf = (List<String>) map.get("CSRF_TRUSTED_ORIGINS");
                Boolean debug = (Boolean) map.get("DEBUG");

                Map<String, String> containerEnv = getContainerEnv(instanceId, containerName, region, credentials);
                String dbUrl = containerEnv.getOrDefault("DATABASE_URL", "");
                String cacheUrl = containerEnv.getOrDefault("REDIS_URL", "");

                List<String> secrets = new ArrayList<>();
                if (debug != null) {
                    secrets.add("DEBUG=" + debug);
                }
                if (containerEnv.containsKey("SECRET_KEY")) {
                    secrets.add("SECRET_KEY");
                }

                return RuntimeConfigurationConsumptionSnapshot.builder()
                        .hostValidation(hosts)
                        .csrf(csrf)
                        .databaseUrl(dbUrl)
                        .cacheUrl(cacheUrl)
                        .secrets(secrets)
                        .health("/health")
                        .build();
            }
        } catch (Exception ignored) {}

        // Fallback
        RuntimeConfigurationConsumptionSnapshot fallback = super.consume(instanceId, containerName, region, credentials, injectedEnv);
        return fallback;
    }
}
