package com.autopilot;

import com.autopilot.service.deployment.v7.uce.model.*;
import com.autopilot.service.deployment.v7.uce.ConnectivityGraphBuilder;
import com.autopilot.service.deployment.v7.uce.adapters.FrameworkAdapterRegistry;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

public class V7UniversalConnectivityRegressionTest {

    @Test
    public void testSpringBootConnectivityGraph() {
        File repoDir = new File("/tmp/mock-repo");
        ConnectivityGraph graph = ConnectivityGraphBuilder.build(
            "http://12.34.56.78",
            "/api",
            8080,
            8080,
            "java",
            "spring-boot",
            "http",
            repoDir
        );

        assertNotNull(graph);
        assertEquals("/actuator/health", graph.getHealthEndpoint());
        assertEquals("", graph.getApiPrefix());
        assertEquals("http://12.34.56.78", graph.getPublicUrl());
        assertNotNull(FrameworkAdapterRegistry.getAdapter("spring-boot"));
    }

    @Test
    public void testDjangoReactConnectivityGraph() {
        File repoDir = new File("/tmp/mock-repo");
        ConnectivityGraph backend = ConnectivityGraphBuilder.build(
            "http://12.34.56.78",
            "/api",
            8000,
            8000,
            "python",
            "django",
            "http",
            repoDir
        );

        assertEquals("/health", backend.getHealthEndpoint());
        assertEquals("/api", backend.getApiPrefix());
    }

    @Test
    public void testFastApiConnectivityGraph() {
        File repoDir = new File("/tmp/mock-repo");
        ConnectivityGraph backend = ConnectivityGraphBuilder.build(
            "http://12.34.56.78",
            "/api",
            8000,
            8000,
            "python",
            "fastapi",
            "http",
            repoDir
        );

        assertEquals("/health", backend.getHealthEndpoint());
        assertEquals("", backend.getApiPrefix());
    }

    @Test
    public void testExpressReactConnectivityGraph() {
        File repoDir = new File("/tmp/mock-repo");
        ConnectivityGraph backend = ConnectivityGraphBuilder.build(
            "http://12.34.56.78",
            "/api",
            3000,
            3000,
            "node",
            "express",
            "http",
            repoDir
        );

        assertEquals("/health", backend.getHealthEndpoint());
        assertEquals("", backend.getApiPrefix());
    }

    @Test
    public void testLaravelConnectivityGraph() {
        File repoDir = new File("/tmp/mock-repo");
        ConnectivityGraph backend = ConnectivityGraphBuilder.build(
            "http://12.34.56.78",
            "/api",
            80,
            80,
            "php",
            "laravel",
            "http",
            repoDir
        );

        assertEquals("/up", backend.getHealthEndpoint());
        assertEquals("/api", backend.getApiPrefix());
    }
}
