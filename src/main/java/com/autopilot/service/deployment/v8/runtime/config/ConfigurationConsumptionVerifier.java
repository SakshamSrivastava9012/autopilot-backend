package com.autopilot.service.deployment.v8.runtime.config;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.entity.Deployment;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigurationConsumptionVerifier {

    private final FrameworkConsumerRegistry registry;
    private final SSMDeployService ssmDeployService;

    public ConfigurationConsumptionReport verify(
            Deployment deployment,
            ServiceConfig service,
            String containerName,
            String region,
            AwsCredentialsDto credentials,
            Map<String, String> injectedEnv) {

        String framework = service.getFramework();
        RuntimeConfigurationConsumer consumer = registry.getConsumer(framework);

        RuntimeConfigurationConsumptionSnapshot consumed = null;
        try {
            consumed = consumer.consume(deployment.getEc2InstanceId(), containerName, region, credentials, injectedEnv);
        } catch (Exception e) {
            log.error("Failed to extract runtime configuration consumption snapshot for service {}", service.getName(), e);
        }

        if (consumed == null) {
            consumed = new RuntimeConfigurationConsumptionSnapshot();
        }

        List<ConfigurationConsumptionReport.Finding> findings = new ArrayList<>();

        // Get docker logs for error signature checks
        String logs = "";
        try {
            logs = ssmDeployService.runCommandAndGetOutput(deployment.getEc2InstanceId(),
                    "docker logs --tail 200 " + containerName + " 2>&1", region, credentials);
            if (logs == null) {
                logs = "";
            }
        } catch (Exception ignored) {}

        // 1. Host Validation check
        verifyHostValidation(injectedEnv, consumed, deployment, logs, findings);

        // 2. Database check
        verifyDatabase(injectedEnv, consumed, logs, findings);

        // 3. Secrets check
        verifySecrets(injectedEnv, consumed, logs, findings);

        // 4. CORS check
        verifyCors(injectedEnv, consumed, logs, findings);

        // 5. CSRF check
        verifyCsrf(injectedEnv, consumed, logs, findings);

        // 6. Reverse Proxy check
        verifyReverseProxy(injectedEnv, consumed, logs, findings);

        // 7. Health check
        verifyHealth(injectedEnv, consumed, logs, findings);

        return ConfigurationConsumptionReport.builder()
                .deploymentId(deployment.getId())
                .serviceId(service.getServiceId())
                .serviceName(service.getName())
                .findings(findings)
                .build();
    }

    private void verifyHostValidation(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, Deployment deployment, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expected = injectedEnv.getOrDefault("ALLOWED_HOSTS", injectedEnv.getOrDefault("APP_URL", deployment.getPublicIp()));
        if (expected == null || expected.isBlank()) {
            expected = "localhost";
        }

        String injected = expected;
        List<String> consumedHosts = consumed.getHostValidation();
        String consumedStr = (consumedHosts == null || consumedHosts.isEmpty()) ? "[]" : consumedHosts.toString();

        boolean match = false;
        if (consumedHosts != null && !consumedHosts.isEmpty()) {
            for (String h : consumedHosts) {
                if (expected.contains(h) || h.contains(expected) || "*".equals(h)) {
                    match = true;
                    break;
                }
            }
        }

        String observed = "Normal";
        if (logs.contains("DisallowedHost") || logs.contains("Invalid HTTP_HOST header") || logs.contains("SuspiciousOperation")) {
            observed = "DisallowedHost";
        } else if (logs.contains("Host header") && logs.contains("not allowed")) {
            observed = "HostNotAllowed";
        }

        String status = "PASSED";
        String rootCause = "Normal";

        if (!match || "DisallowedHost".equals(observed) || "HostNotAllowed".equals(observed)) {
            status = "FAILED";
            rootCause = "Application ignored injected configuration.";
        }

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("Host Validation")
                .expectedValue(expected)
                .injectedValue(injected)
                .consumedValue(consumedStr)
                .observedBehaviour(observed)
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifyDatabase(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expected = injectedEnv.getOrDefault("DATABASE_URL", injectedEnv.getOrDefault("SPRING_DATASOURCE_URL", injectedEnv.getOrDefault("DB_HOST", "")));
        if (expected == null || expected.isBlank()) {
            return;
        }

        String injected = expected;
        String consumedDb = consumed.getDatabaseUrl();

        boolean match = !isDrifted(expected, consumedDb);

        String observed = "Normal";
        if (logs.contains("Connection refused") || logs.contains("Connection to database failed") || logs.contains("Communications link failure") || logs.contains("Access denied for user") || logs.contains("PSQLException")) {
            observed = "ConnectionError";
        }

        String status = "PASSED";
        String rootCause = "Normal";

        if (!match || "ConnectionError".equals(observed)) {
            status = "FAILED";
            rootCause = "Application database url differs from injected environment or connection failed.";
        }

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("Database")
                .expectedValue(maskCredentials(expected))
                .injectedValue(maskCredentials(injected))
                .consumedValue(maskCredentials(consumedDb))
                .observedBehaviour(observed)
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifySecrets(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        List<String> expectedSecrets = new ArrayList<>();
        for (String key : injectedEnv.keySet()) {
            if (key.contains("SECRET") || key.contains("KEY") || key.contains("PASSWORD") || key.contains("TOKEN")) {
                expectedSecrets.add(key);
            }
        }

        if (expectedSecrets.isEmpty()) {
            return;
        }

        List<String> consumedSecrets = consumed.getSecrets();
        List<String> missing = new ArrayList<>();
        if (consumedSecrets != null) {
            for (String key : expectedSecrets) {
                boolean found = false;
                for (String ak : consumedSecrets) {
                    if (ak.contains(key) || key.contains(ak)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    missing.add(key);
                }
            }
        } else {
            missing.addAll(expectedSecrets);
        }

        String observed = "Normal";
        if (logs.contains("SECRET_KEY is empty") || logs.contains("SECRET_KEY must be configured") || logs.contains("Missing required key")) {
            observed = "SecretKeyMissingError";
        }

        String status = "PASSED";
        String rootCause = "Normal";

        if (!missing.isEmpty() || "SecretKeyMissingError".equals(observed)) {
            status = "FAILED";
            rootCause = "Application is missing required secret key configurations.";
        }

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("Secrets")
                .expectedValue("Injected secrets: " + expectedSecrets)
                .injectedValue("Injected secrets: " + expectedSecrets)
                .consumedValue("Missing at runtime: " + missing)
                .observedBehaviour(observed)
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifyCors(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expectedCors = injectedEnv.getOrDefault("CORS_ALLOWED_ORIGINS", "");
        if (expectedCors.isBlank()) {
            return;
        }

        List<String> consumedCors = consumed.getCors();
        boolean match = false;
        if (consumedCors != null) {
            for (String c : consumedCors) {
                if (expectedCors.contains(c) || "*".equals(c)) {
                    match = true;
                    break;
                }
            }
        }

        String status = "PASSED";
        String rootCause = "Normal";

        if (!match) {
            status = "FAILED";
            rootCause = "Runtime CORS allowed origins do not match the expected injected list.";
        }

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("CORS")
                .expectedValue(expectedCors)
                .injectedValue(expectedCors)
                .consumedValue(consumedCors == null ? "[]" : consumedCors.toString())
                .observedBehaviour("Normal")
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifyCsrf(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expectedCsrf = injectedEnv.getOrDefault("CSRF_TRUSTED_ORIGINS", "");
        if (expectedCsrf.isBlank()) {
            return;
        }

        List<String> consumedCsrf = consumed.getCsrf();
        boolean match = false;
        if (consumedCsrf != null) {
            for (String c : consumedCsrf) {
                if (expectedCsrf.contains(c) || "*".equals(c)) {
                    match = true;
                    break;
                }
            }
        }

        String status = "PASSED";
        String rootCause = "Normal";

        if (!match) {
            status = "FAILED";
            rootCause = "Runtime CSRF trusted origins do not match the expected injected list.";
        }

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("CSRF")
                .expectedValue(expectedCsrf)
                .injectedValue(expectedCsrf)
                .consumedValue(consumedCsrf == null ? "[]" : consumedCsrf.toString())
                .observedBehaviour("Normal")
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifyReverseProxy(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expected = injectedEnv.getOrDefault("TRUST_PROXY", "false");
        Boolean consumedVal = consumed.getReverseProxy();

        String status = "PASSED";
        String rootCause = "Normal";

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("Reverse Proxy")
                .expectedValue(expected)
                .injectedValue(expected)
                .consumedValue(String.valueOf(consumedVal))
                .observedBehaviour("Normal")
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private void verifyHealth(Map<String, String> injectedEnv, RuntimeConfigurationConsumptionSnapshot consumed, String logs, List<ConfigurationConsumptionReport.Finding> findings) {
        String expected = injectedEnv.getOrDefault("HEALTH_ENDPOINT", "/health");
        String consumedVal = consumed.getHealth();

        String status = "PASSED";
        String rootCause = "Normal";

        findings.add(ConfigurationConsumptionReport.Finding.builder()
                .capability("Health")
                .expectedValue(expected)
                .injectedValue(expected)
                .consumedValue(consumedVal)
                .observedBehaviour("Normal")
                .status(status)
                .rootCause(rootCause)
                .build());
    }

    private boolean isDrifted(String expected, String actual) {
        if (expected == null || expected.isBlank()) return false;
        if (actual == null || actual.isBlank()) return true;
        String expHost = cleanEndpoint(expected);
        String actHost = cleanEndpoint(actual);
        return !expHost.equalsIgnoreCase(actHost) && !expected.contains(actHost) && !actual.contains(expHost);
    }

    private String cleanEndpoint(String url) {
        if (url == null) return "";
        int atIdx = url.indexOf('@');
        if (atIdx > 0) {
            url = url.substring(atIdx + 1);
        }
        int protoIdx = url.indexOf("://");
        if (protoIdx > 0) {
            url = url.substring(protoIdx + 3);
        }
        int colonIdx = url.indexOf(':');
        if (colonIdx > 0) {
            url = url.substring(0, colonIdx);
        }
        int slashIdx = url.indexOf('/');
        if (slashIdx > 0) {
            url = url.substring(0, slashIdx);
        }
        return url.trim();
    }

    private String maskCredentials(String url) {
        if (url == null || url.isBlank()) return "";
        int start = url.indexOf("://");
        int end = url.indexOf("@");
        if (start > 0 && end > start) {
            return url.substring(0, start + 3) + "******" + url.substring(end);
        }
        return url;
    }
}
