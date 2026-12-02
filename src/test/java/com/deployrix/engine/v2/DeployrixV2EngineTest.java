package com.deployrix.engine.v2;

import com.deployrix.engine.v2.model.*;
import com.deployrix.engine.v2.orchestrator.DeploymentPipelineOrchestrator;
import com.deployrix.engine.v2.orchestrator.PluginRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DeployrixV2EngineTest {

    private PluginRegistry registry;
    private DeploymentPipelineOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        registry = new PluginRegistry();
        orchestrator = new DeploymentPipelineOrchestrator(registry);
    }

    @Test
    void testReactPluginDetectionAndGeneration(@TempDir File tempDir) throws IOException {
        // Create mock React Vite workspace structure
        Files.writeString(new File(tempDir, "package.json").toPath(), "{\"dependencies\": {\"react\": \"^18.2.0\"}}");

        RepositoryContext context = new RepositoryContext("test-react-app", tempDir, Map.of());
        var result = orchestrator.executeDeployment(context);

        assertTrue(result.success());
        assertEquals("react-vite", result.frameworkId());
        assertEquals(RuntimeType.STATIC_ASSETS, result.spec().runtimeType());
        assertEquals(DockerStrategy.NGINX_SPA, result.spec().dockerStrategy());

        // Assert Dockerfile generation contains key React/Nginx layers
        String dockerfile = result.generatedDockerfile();
        assertTrue(dockerfile.contains("FROM node:20-alpine AS builder"));
        assertTrue(dockerfile.contains("COPY --from=builder /app/dist /usr/share/nginx/html/"));
    }

    @Test
    void testGoPluginDetectionAndGeneration(@TempDir File tempDir) throws IOException {
        // Create mock Go workspace structure
        Files.writeString(new File(tempDir, "go.mod").toPath(), "module github.com/user/project\n\ngo 1.22");

        RepositoryContext context = new RepositoryContext("test-go-app", tempDir, Map.of());
        var result = orchestrator.executeDeployment(context);

        assertTrue(result.success());
        assertEquals("go-native", result.frameworkId());
        assertEquals(RuntimeType.NATIVE_BINARY, result.spec().runtimeType());
        assertEquals(DockerStrategy.DISTROLESS, result.spec().dockerStrategy());

        // Assert Dockerfile generation contains key Go/Distroless layers
        String dockerfile = result.generatedDockerfile();
        assertTrue(dockerfile.contains("FROM golang:1.22-alpine AS builder"));
        assertTrue(dockerfile.contains("FROM gcr.io/distroless/static-debian12"));
    }
}
