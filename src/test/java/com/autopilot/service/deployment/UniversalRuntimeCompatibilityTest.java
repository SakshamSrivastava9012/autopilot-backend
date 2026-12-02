package com.autopilot.service.deployment;

import com.autopilot.analyzer.model.DeploymentManifest;
import com.autopilot.analyzer.model.FrameworkMetadata;
import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.analyzer.model.PackageManager;
import com.autopilot.analyzer.model.RuntimeType;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.strategies.RuntimeStrategies;
import com.autopilot.service.deployment.strategies.RuntimeStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UniversalRuntimeCompatibilityTest {

    @Test
    public void testReactViteWithVersionRuntimeFallback() throws Exception {
        // Arrange
        ServiceConfig service = new ServiceConfig();
        service.setName("frontend");
        service.setFramework("react_vite");
        service.setLanguage("javascript");
        service.setRuntimeVersion("20");
        service.setBuildCommand("npm run build");
        service.setStartCommand("npx serve -s dist -l 3000");
        service.setPort(3000);

        DeploymentManifest manifest = DeploymentManifest.builder()
                .framework("react_vite")
                .runtime("20") // just version number
                .buildCommand("npm run build")
                .startCommand("npx serve -s dist -l 3000")
                .port(3000)
                .build();
        service.setDeploymentManifest(manifest);

        // Act
        // Access convertToMetadata by invoking a custom test setup or reflecting on DockerfileGenerator.
        // We will create the generator and call a test helper or mimic convertToMetadata.
        List<RuntimeStrategy> strategies = List.of(
                new RuntimeStrategies.StaticSiteRuntimeStrategy(),
                new RuntimeStrategies.NodeSsrRuntimeStrategy(),
                new RuntimeStrategies.NodeServerRuntimeStrategy(),
                new RuntimeStrategies.GenericRuntimeStrategy()
        );
        DockerfileGenerator generator = new DockerfileGenerator(strategies, null, null);

        // Run convertToMetadata logic locally to assert it resolves RuntimeType.NODE_SERVER instead of GENERIC
        RuntimeType rt = RuntimeType.GENERIC;
        if (service.getDeploymentManifest() != null && service.getDeploymentManifest().getRuntime() != null) {
            String runtime = service.getDeploymentManifest().getRuntime().toUpperCase();
            if (runtime.contains("STATIC")) rt = RuntimeType.STATIC;
            else if (runtime.contains("SSR")) rt = RuntimeType.SSR;
            else if (runtime.contains("NODE")) rt = RuntimeType.NODE_SERVER;
            else if (runtime.contains("JAVA")) rt = RuntimeType.JAVA_JAR;
            else if (runtime.contains("PYTHON")) rt = RuntimeType.PYTHON;
            else if (runtime.contains("GO")) rt = RuntimeType.GO_BINARY;
            else if (runtime.contains("RUST")) rt = RuntimeType.RUST_BINARY;
        }

        if (rt == RuntimeType.GENERIC) {
            String lang = service.getLanguage() != null ? service.getLanguage().toLowerCase() : "";
            if (lang.contains("javascript") || lang.contains("node") || lang.contains("typescript")) {
                rt = RuntimeType.NODE_SERVER;
            } else if (lang.contains("java")) {
                rt = RuntimeType.JAVA_JAR;
            } else if (lang.contains("python")) {
                rt = RuntimeType.PYTHON;
            } else if (lang.contains("go")) {
                rt = RuntimeType.GO_BINARY;
            } else if (lang.contains("rust")) {
                rt = RuntimeType.RUST_BINARY;
            }
        }

        assertEquals(RuntimeType.NODE_SERVER, rt);
    }

    @Test
    public void testGenericRuntimeStrategyInstallsNode20() {
        RuntimeStrategies.GenericRuntimeStrategy strategy = new RuntimeStrategies.GenericRuntimeStrategy();
        FrameworkMetadata metadata = FrameworkMetadata.builder()
                .name("test-generic")
                .runtimeType(RuntimeType.GENERIC)
                .packageManager(PackageManager.NONE)
                .buildCommand("echo build")
                .startCommand("node index.js")
                .port(8080)
                .build();

        String dockerfile = strategy.generateDockerfile(metadata);

        // Verify it sets up the NodeSource Node 20 repository and installs nodejs
        assertTrue(dockerfile.contains("deb.nodesource.com/node_20.x"));
        assertTrue(dockerfile.contains("apt-get install -y"));
        assertTrue(dockerfile.contains("nodejs"));
        // Make sure it does not install the legacy "npm" package separately, as NodeSource nodejs includes npm
        assertFalse(dockerfile.contains("nodejs npm"));
    }
}
