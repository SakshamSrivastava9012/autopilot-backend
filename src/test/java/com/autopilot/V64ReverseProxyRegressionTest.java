package com.autopilot;

import com.autopilot.dto.RouteDescriptor;
import com.autopilot.service.deployment.v6.proxy.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

public class V64ReverseProxyRegressionTest {

    private NginxConfigGenerator nginxConfigGenerator;
    private ReverseProxyGenerator reverseProxyGenerator;
    private Stage8Verification stage8Verification;

    @BeforeEach
    public void setUp() {
        nginxConfigGenerator = new NginxConfigGenerator();
        reverseProxyGenerator = new ReverseProxyGenerator(nginxConfigGenerator);
        stage8Verification = new Stage8Verification(nginxConfigGenerator);
    }

    @Test
    public void testReactAndDjango() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/my-app")
                .serviceId("react-fe-id")
                .targetService("react-fe-id")
                .container("autopilot-react-fe")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be = RouteDescriptor.builder()
                .path("/my-app-api")
                .serviceId("django-be-id")
                .targetService("django-be-id")
                .container("autopilot-django-be")
                .internalPort(8000)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("react-fe-id", fe);
        registry.register("django-be-id", be);

        registry.validateConstraints(true);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /my-app/"));
        assertTrue(config.contains("location /my-app-api/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testReactAndSpringBoot() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/react-boot")
                .serviceId("react-fe")
                .targetService("react-fe")
                .container("react-container")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be = RouteDescriptor.builder()
                .path("/react-boot-api")
                .serviceId("springboot-be")
                .targetService("springboot-be")
                .container("springboot-container")
                .internalPort(8080)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("react-fe", fe);
        registry.register("springboot-be", be);

        registry.validateConstraints(true);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /react-boot/"));
        assertTrue(config.contains("location /react-boot-api/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testVueAndLaravel() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/vue-laravel")
                .serviceId("vue-fe")
                .targetService("vue-fe")
                .container("vue-container")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be = RouteDescriptor.builder()
                .path("/vue-laravel-api")
                .serviceId("laravel-be")
                .targetService("laravel-be")
                .container("laravel-container")
                .internalPort(8000)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("vue-fe", fe);
        registry.register("laravel-be", be);

        registry.validateConstraints(true);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /vue-laravel/"));
        assertTrue(config.contains("location /vue-laravel-api/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testAngularAndFastApi() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/angular-fastapi")
                .serviceId("angular-fe")
                .targetService("angular-fe")
                .container("angular-container")
                .internalPort(4200)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be = RouteDescriptor.builder()
                .path("/angular-fastapi-api")
                .serviceId("fastapi-be")
                .targetService("fastapi-be")
                .container("fastapi-container")
                .internalPort(8000)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("angular-fe", fe);
        registry.register("fastapi-be", be);

        registry.validateConstraints(true);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /angular-fastapi/"));
        assertTrue(config.contains("location /angular-fastapi-api/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testMultipleBackendServices() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/multi-be")
                .serviceId("fe-id")
                .targetService("fe-id")
                .container("fe-container")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be1 = RouteDescriptor.builder()
                .path("/multi-be-api1")
                .serviceId("be-id1")
                .targetService("be-id1")
                .container("be-container1")
                .internalPort(8081)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        RouteDescriptor be2 = RouteDescriptor.builder()
                .path("/multi-be-api2")
                .serviceId("be-id2")
                .targetService("be-id2")
                .container("be-container2")
                .internalPort(8082)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("fe-id", fe);
        registry.register("be-id1", be1);
        registry.register("be-id2", be2);

        registry.validateConstraints(false);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /multi-be/"));
        assertTrue(config.contains("location /multi-be-api1/"));
        assertTrue(config.contains("location /multi-be-api2/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testBackendOnly() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor be = RouteDescriptor.builder()
                .path("/only-be-api")
                .serviceId("be-only")
                .targetService("be-only")
                .container("be-only-container")
                .internalPort(8080)
                .stripPrefix(true)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("be-only", be);

        registry.validateConstraints(false);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /only-be-api/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testFrontendOnly() {
        RouteRegistry registry = new RouteRegistry();

        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/only-fe")
                .serviceId("fe-only")
                .targetService("fe-only")
                .container("fe-only-container")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();

        registry.register("fe-only", fe);

        registry.validateConstraints(false);

        String config = reverseProxyGenerator.generateConfig(registry);
        assertNotNull(config);

        assertTrue(config.contains("location /only-fe/"));

        stage8Verification.verify(registry, config);
    }

    @Test
    public void testMissingLocationInvariantThrowsException() {
        RouteRegistry registry = new RouteRegistry();
        RouteDescriptor fe = RouteDescriptor.builder()
                .path("/fail-invar")
                .serviceId("fe")
                .targetService("fe")
                .container("fe-container")
                .internalPort(3000)
                .stripPrefix(false)
                .protocol("HTTP")
                .websocket(false)
                .build();
        registry.register("fe", fe);

        NginxConfigGenerator badGenerator = new NginxConfigGenerator() {
            @Override
            public String generate(RouteRegistry reg) {
                return "server { listen 80; }";
            }
        };

        ReverseProxyGenerator badProxy = new ReverseProxyGenerator(badGenerator);

        assertThrows(IllegalStateException.class, () -> {
            badProxy.generateConfig(registry);
        });
    }
}
