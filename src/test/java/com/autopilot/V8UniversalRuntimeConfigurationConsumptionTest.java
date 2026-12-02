package com.autopilot;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.entity.Deployment;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v8.runtime.config.*;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class V8UniversalRuntimeConfigurationConsumptionTest {

    private SSMDeployService ssmDeployService;
    private FrameworkConsumerRegistry registry;
    private ConfigurationConsumptionVerifier verifier;

    @BeforeEach
    public void setup() {
        ssmDeployService = Mockito.mock(SSMDeployService.class);

        FallbackRuntimeConfigurationConsumer fallback = new FallbackRuntimeConfigurationConsumer(ssmDeployService);
        DjangoRuntimeConsumer django = new DjangoRuntimeConsumer(ssmDeployService);
        SpringRuntimeConsumer spring = new SpringRuntimeConsumer(ssmDeployService);
        LaravelRuntimeConsumer laravel = new LaravelRuntimeConsumer(ssmDeployService);
        RailsRuntimeConsumer rails = new RailsRuntimeConsumer(ssmDeployService);
        FastApiRuntimeConsumer python = new FastApiRuntimeConsumer(ssmDeployService);
        ExpressRuntimeConsumer node = new ExpressRuntimeConsumer(ssmDeployService);
        AspNetRuntimeConsumer aspnet = new AspNetRuntimeConsumer(ssmDeployService);
        GoRuntimeConsumer go = new GoRuntimeConsumer(ssmDeployService);
        RustRuntimeConsumer rust = new RustRuntimeConsumer(ssmDeployService);
        PhoenixRuntimeConsumer phoenix = new PhoenixRuntimeConsumer(ssmDeployService);

        List<RuntimeConfigurationConsumer> consumers = Arrays.asList(
                fallback, django, spring, laravel, rails, python, node, aspnet, go, rust, phoenix
        );

        registry = new FrameworkConsumerRegistry(consumers);
        verifier = new ConfigurationConsumptionVerifier(registry, ssmDeployService);
    }

    @Test
    public void testConsumerSelection() {
        assertTrue(registry.getConsumer("django") instanceof DjangoRuntimeConsumer);
        assertTrue(registry.getConsumer("SPRING_BOOT") instanceof SpringRuntimeConsumer);
        assertTrue(registry.getConsumer("laravel") instanceof LaravelRuntimeConsumer);
        assertTrue(registry.getConsumer("rails") instanceof RailsRuntimeConsumer);
        assertTrue(registry.getConsumer("fastapi") instanceof FastApiRuntimeConsumer);
        assertTrue(registry.getConsumer("express") instanceof ExpressRuntimeConsumer);
        assertTrue(registry.getConsumer("aspnet") instanceof AspNetRuntimeConsumer);
        assertTrue(registry.getConsumer("go") instanceof GoRuntimeConsumer);
        assertTrue(registry.getConsumer("rust") instanceof RustRuntimeConsumer);
        assertTrue(registry.getConsumer("phoenix") instanceof PhoenixRuntimeConsumer);
        assertTrue(registry.getConsumer("unknown_framework") instanceof FallbackRuntimeConfigurationConsumer);
    }

    @Test
    public void testDjangoIntrospectionSuccess() {
        String jsonOutput = "JSON_START{\"ALLOWED_HOSTS\": [\"65.0.184.206\", \"localhost\"], \"DEBUG\": false, \"CSRF_TRUSTED_ORIGINS\": [\"http://localhost\"]}JSON_END";
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("python manage.py shell"), anyString(), any()))
                .thenReturn(jsonOutput);

        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("env"), anyString(), any()))
                .thenReturn("DATABASE_URL=postgres://db.example.com\nSECRET_KEY=supersecret");

        RuntimeConfigurationConsumer djangoConsumer = registry.getConsumer("django");
        RuntimeConfigurationConsumptionSnapshot snapshot = djangoConsumer.consume(
                "i-12345", "test-django-container", "us-east-1", new AwsCredentialsDto(), new HashMap<>()
        );

        assertNotNull(snapshot);
        assertEquals(List.of("65.0.184.206", "localhost"), snapshot.getHostValidation());
        assertEquals(List.of("http://localhost"), snapshot.getCsrf());
        assertEquals("postgres://db.example.com", snapshot.getDatabaseUrl());
        assertTrue(snapshot.getSecrets().contains("SECRET_KEY"));
        assertTrue(snapshot.getSecrets().contains("DEBUG=false"));
    }

    @Test
    public void testDjangoIntrospectionFallback() {
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("python manage.py shell"), anyString(), any()))
                .thenReturn("Error: Python not found");

        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("env"), anyString(), any()))
                .thenReturn("ALLOWED_HOSTS=1.2.3.4,localhost\nDATABASE_URL=mysql://db.host\nREDIS_URL=redis://cache.host");

        RuntimeConfigurationConsumer djangoConsumer = registry.getConsumer("django");
        RuntimeConfigurationConsumptionSnapshot snapshot = djangoConsumer.consume(
                "i-12345", "test-django-container", "us-east-1", new AwsCredentialsDto(), new HashMap<>()
        );

        assertNotNull(snapshot);
        assertEquals(List.of("1.2.3.4", "localhost"), snapshot.getHostValidation());
        assertEquals("mysql://db.host", snapshot.getDatabaseUrl());
        assertEquals("redis://cache.host", snapshot.getCacheUrl());
    }

    @Test
    public void testConsumptionVerificationFailed() {
        Deployment deployment = new Deployment();
        deployment.setId("dep-123");
        deployment.setEc2InstanceId("i-12345");
        deployment.setPublicIp("13.126.199.111");

        ServiceConfig service = new ServiceConfig();
        service.setServiceId("svc-django");
        service.setName("Backend API");
        service.setFramework("django");

        String jsonOutput = "JSON_START{\"ALLOWED_HOSTS\": [], \"DEBUG\": false, \"CSRF_TRUSTED_ORIGINS\": []}JSON_END";
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("python manage.py shell"), anyString(), any()))
                .thenReturn(jsonOutput);
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("env"), anyString(), any()))
                .thenReturn("DATABASE_URL=postgres://db.actual.host");
        when(ssmDeployService.runCommandAndGetOutput(anyString(), contains("docker logs"), anyString(), any()))
                .thenReturn("Invalid HTTP_HOST header: '13.126.199.111'. You may need to add '13.126.199.111' to ALLOWED_HOSTS.\nDisallowedHost: Invalid HTTP_HOST");

        Map<String, String> injectedEnv = new HashMap<>();
        injectedEnv.put("ALLOWED_HOSTS", "13.126.199.111");
        injectedEnv.put("DATABASE_URL", "postgres://db.expected.host");

        ConfigurationConsumptionReport report = verifier.verify(
                deployment, service, "test-container", "us-east-1", new AwsCredentialsDto(), injectedEnv
        );

        assertNotNull(report);
        assertEquals("dep-123", report.getDeploymentId());
        assertEquals("svc-django", report.getServiceId());

        Optional<ConfigurationConsumptionReport.Finding> hostFinding = report.getFindings().stream()
                .filter(f -> "Host Validation".equals(f.getCapability()))
                .findFirst();
        assertTrue(hostFinding.isPresent());
        assertEquals("FAILED", hostFinding.get().getStatus());
        assertEquals("13.126.199.111", hostFinding.get().getExpectedValue());
        assertEquals("[]", hostFinding.get().getConsumedValue());
        assertEquals("DisallowedHost", hostFinding.get().getObservedBehaviour());
        assertEquals("Application ignored injected configuration.", hostFinding.get().getRootCause());

        Optional<ConfigurationConsumptionReport.Finding> dbFinding = report.getFindings().stream()
                .filter(f -> "Database".equals(f.getCapability()))
                .findFirst();
        assertTrue(dbFinding.isPresent());
        assertEquals("FAILED", dbFinding.get().getStatus());
        assertEquals("postgres://db.expected.host", dbFinding.get().getExpectedValue());
        assertEquals("postgres://db.actual.host", dbFinding.get().getConsumedValue());
    }
}
