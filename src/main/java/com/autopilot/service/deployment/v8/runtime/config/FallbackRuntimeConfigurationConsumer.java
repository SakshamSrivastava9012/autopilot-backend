package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class FallbackRuntimeConfigurationConsumer implements RuntimeConfigurationConsumer {

    protected final SSMDeployService ssmDeployService;

    @Override
    public boolean supports(String framework) {
        return "fallback".equalsIgnoreCase(framework) || "generic".equalsIgnoreCase(framework);
    }

    @Override
    public RuntimeConfigurationConsumptionSnapshot consume(
            String instanceId,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        Map<String, String> containerEnv = getContainerEnv(instanceId, containerName, region, credentials);

        // Host Validation
        List<String> hosts = new ArrayList<>();
        String allowedHosts = containerEnv.getOrDefault("ALLOWED_HOSTS", containerEnv.get("APP_URL"));
        if (allowedHosts != null && !allowedHosts.isBlank()) {
            for (String h : allowedHosts.split(",")) {
                hosts.add(h.trim());
            }
        }

        // Database
        String dbUrl = containerEnv.getOrDefault("DATABASE_URL",
                       containerEnv.getOrDefault("SPRING_DATASOURCE_URL",
                       containerEnv.getOrDefault("DB_HOST", "")));

        // Cache
        String cacheUrl = containerEnv.getOrDefault("REDIS_URL",
                          containerEnv.getOrDefault("CACHE_URL",
                          containerEnv.getOrDefault("REDIS_HOST", "")));

        // Secrets
        List<String> secrets = new ArrayList<>();
        for (String key : containerEnv.keySet()) {
            if (key.contains("SECRET") || key.contains("KEY") || key.contains("PASSWORD") || key.contains("TOKEN")) {
                secrets.add(key);
            }
        }

        // CORS
        List<String> cors = new ArrayList<>();
        String corsEnv = containerEnv.getOrDefault("CORS_ALLOWED_ORIGINS", containerEnv.get("CORS_ORIGIN"));
        if (corsEnv != null && !corsEnv.isBlank()) {
            for (String c : corsEnv.split(",")) {
                cors.add(c.trim());
            }
        }

        // CSRF
        List<String> csrf = new ArrayList<>();
        String csrfEnv = containerEnv.get("CSRF_TRUSTED_ORIGINS");
        if (csrfEnv != null && !csrfEnv.isBlank()) {
            for (String c : csrfEnv.split(",")) {
                csrf.add(c.trim());
            }
        }

        return RuntimeConfigurationConsumptionSnapshot.builder()
                .hostValidation(hosts)
                .databaseUrl(dbUrl)
                .cacheUrl(cacheUrl)
                .secrets(secrets)
                .cors(cors)
                .csrf(csrf)
                .storageUrl(containerEnv.get("STORAGE_URL"))
                .authentication(containerEnv.get("AUTH_METHOD"))
                .sessions(containerEnv.get("SESSION_DRIVER"))
                .cookies(containerEnv.get("COOKIE_SECURE"))
                .tls(containerEnv.containsKey("TLS_ENABLED") ? Boolean.parseBoolean(containerEnv.get("TLS_ENABLED")) : null)
                .logging(containerEnv.get("LOG_LEVEL"))
                .metrics(containerEnv.get("METRICS_ENABLED"))
                .tracing(containerEnv.get("TRACING_ENABLED"))
                .health(containerEnv.getOrDefault("HEALTH_ENDPOINT", "/health"))
                .reverseProxy(containerEnv.containsKey("TRUST_PROXY") || containerEnv.containsKey("SECURE_PROXY_SSL_HEADER"))
                .build();
    }

    protected Map<String, String> getContainerEnv(String instanceId, String containerName, String region, AwsCredentialsDto credentials) {
        Map<String, String> envMap = new HashMap<>();
        try {
            String output = ssmDeployService.runCommandAndGetOutput(instanceId,
                    "docker exec " + containerName + " env 2>/dev/null || docker exec " + containerName + " printenv 2>/dev/null || true",
                    region, credentials);
            if (output != null) {
                for (String line : output.split("\n")) {
                    int idx = line.indexOf('=');
                    if (idx > 0) {
                        String key = line.substring(0, idx).trim();
                        String value = line.substring(idx + 1).trim();
                        envMap.put(key, value);
                    }
                }
            }
        } catch (Exception ignored) {}
        return envMap;
    }
}
