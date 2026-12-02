package com.autopilot.service.deployment;

import com.autopilot.dto.AssetManifestEntry;
import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.RouteDescriptor;
import com.autopilot.dto.ServiceDescriptor;
import com.autopilot.dto.ServiceRole;
import com.autopilot.service.deployment.validation.DeploymentContractViolationException;
import com.autopilot.analyzer.model.ServiceConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DeploymentManifestValidationTest {

    @Autowired
    private DeploymentPipelineService deploymentPipelineService;

    @Test
    public void testBuilderWithoutDeploymentIdFails() {
        assertThrows(DeploymentContractViolationException.class, () -> {
            DeploymentManifest.builder()
                    .application("test-app")
                    .services(List.of(ServiceDescriptor.builder()
                            .serviceId("svc-1")
                            .displayName("svc-1")
                            .role(ServiceRole.API)
                            .build()))
                    .routes(List.of())
                    .volumes(List.of())
                    .networks(List.of())
                    .assets(List.of())
                    .buildValidated();
        });
    }

    @Test
    public void testBuilderWithoutServicesFails() {
        assertThrows(DeploymentContractViolationException.class, () -> {
            DeploymentManifest.builder()
                    .deploymentId("test-dep")
                    .application("test-app")
                    .routes(List.of())
                    .volumes(List.of())
                    .networks(List.of())
                    .assets(List.of())
                    .buildValidated();
        });
    }

    @Test
    public void testBuilderWithoutRoutesFails() {
        assertThrows(DeploymentContractViolationException.class, () -> {
            DeploymentManifest.builder()
                    .deploymentId("test-dep")
                    .application("test-app")
                    .services(List.of(ServiceDescriptor.builder()
                            .serviceId("svc-1")
                            .displayName("svc-1")
                            .role(ServiceRole.API)
                            .build()))
                    .volumes(List.of())
                    .networks(List.of())
                    .assets(List.of())
                    .buildValidated();
        });
    }

    @Test
    public void testBuilderWithoutApplicationFails() {
        assertThrows(DeploymentContractViolationException.class, () -> {
            DeploymentManifest.builder()
                    .deploymentId("test-dep")
                    .services(List.of(ServiceDescriptor.builder()
                            .serviceId("svc-1")
                            .displayName("svc-1")
                            .role(ServiceRole.API)
                            .build()))
                    .routes(List.of())
                    .volumes(List.of())
                    .networks(List.of())
                    .assets(List.of())
                    .buildValidated();
        });
    }

    @Test
    public void testValidManifestSucceeds() {
        DeploymentManifest manifest = assertDoesNotThrow(() -> {
            return DeploymentManifest.builder()
                    .deploymentId("test-dep")
                    .application("test-app")
                    .services(List.of(ServiceDescriptor.builder()
                            .serviceId("svc-1")
                            .displayName("svc-1")
                            .role(ServiceRole.API)
                            .build()))
                    .routes(List.of(RouteDescriptor.builder()
                            .path("/")
                            .serviceId("svc-1")
                            .container("test-container")
                            .build()))
                    .volumes(List.of())
                    .networks(List.of())
                    .assets(List.of())
                    .buildValidated();
        });
        assertNotNull(manifest);
        assertEquals("test-dep", manifest.getDeploymentId());
        assertEquals("test-app", manifest.getApplication());
        assertEquals(1, manifest.getServices().size());
        assertEquals(1, manifest.getRoutes().size());
    }

    @Test
    public void testDeploymentPipelineServiceProducesPassingManifest() throws Exception {
        assertNotNull(deploymentPipelineService, "DeploymentPipelineService must not be null");

        // Prepare parameters to invoke buildDeploymentManifest via reflection
        ServiceConfig primary = new ServiceConfig();
        primary.setName("primary-service");
        primary.setServiceId("svc_primary");
        primary.setDisplayName("primary-service");
        primary.setFramework("spring_boot");
        primary.setLanguage("java");
        primary.setStartCommand("java -jar app.jar");
        primary.setServiceRoot("/app");
        primary.setPath("/app");
        primary.setBasePath("/app");

        List<ServiceConfig> allServices = List.of(primary);
        Map<ServiceConfig, Integer> svcHostPorts = Map.of(primary, 8080);
        Map<ServiceConfig, String> svcBasePaths = Map.of(primary, "/");
        Map<ServiceConfig, String> serviceImageUris = Map.of(primary, "primary-image:latest");
        String did = "d-12345";
        String publicIp = "127.0.0.1";
        String basePath = "/";
        String rdsEndpoint = null;
        String redisEndpoint = null;
        List<com.autopilot.dto.DeployedService> deployedServices = new ArrayList<>();
        List<AssetManifestEntry> assets = new ArrayList<>();

        Map<String, Object> preDeployResolvedObjects = new HashMap<>();

        Method method = DeploymentPipelineService.class.getDeclaredMethod(
                "buildDeploymentManifest",
                List.class, ServiceConfig.class, Map.class, Map.class, Map.class,
                String.class, String.class, String.class, String.class, String.class,
                List.class, List.class, Map.class
        );
        method.setAccessible(true);

        DeploymentManifest manifest = (DeploymentManifest) method.invoke(
                deploymentPipelineService,
                allServices, primary, svcHostPorts, svcBasePaths, serviceImageUris,
                did, publicIp, basePath, rdsEndpoint, redisEndpoint,
                deployedServices, assets, preDeployResolvedObjects
        );

        assertNotNull(manifest, "Manifest must not be null");
        assertEquals("d-12345", manifest.getDeploymentId(), "deploymentId must match");
        assertEquals("primary-service", manifest.getApplication(), "application must match");
        assertNotNull(manifest.getServices(), "services must not be null");
        assertFalse(manifest.getServices().isEmpty(), "services must not be empty");
        assertNotNull(manifest.getRoutes(), "routes must not be null");
        assertNotNull(manifest.getVolumes(), "volumes must not be null");
        assertNotNull(manifest.getNetworks(), "networks must not be null");
        assertNotNull(manifest.getAssets(), "assets must not be null");
    }
}
