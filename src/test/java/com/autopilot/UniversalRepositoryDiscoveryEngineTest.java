package com.autopilot;

import com.autopilot.analyzer.discovery.engine.RepositoryDiscoveryEngine;
import com.autopilot.analyzer.discovery.model.DiscoveryReport;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UniversalRepositoryDiscoveryEngineTest {

    @Autowired
    private RepositoryDiscoveryEngine discoveryEngine;

    @Test
    void testReactAndSpringBootArbitraryFolderNames(@TempDir Path tempDir) throws Exception {
        // Folders named arbitrarily: "random_ui_123" and "service_core_456"
        Path feDir = tempDir.resolve("random_ui_123");
        Path beDir = tempDir.resolve("service_core_456");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"react\": \"^18.0.0\", \"vite\": \"^4.0.0\"}}");
        Files.writeString(feDir.resolve("vite.config.js"), "export default {}");
        Files.writeString(beDir.resolve("pom.xml"), "<project><dependencies><dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency></dependencies></project>");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertNotNull(report);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().contains("react") && s.getRole().equals("frontend")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("spring_boot")));
    }

    @Test
    void testReactAndDjangoArbitraryFolderNames(@TempDir Path tempDir) throws Exception {
        // Folders named "client_app" and "server_api"
        Path feDir = tempDir.resolve("client_app");
        Path beDir = tempDir.resolve("server_api");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"react\": \"18.0.0\"}}");
        Files.writeString(beDir.resolve("manage.py"), "#!/usr/bin/env python");
        Files.writeString(beDir.resolve("requirements.txt"), "django==4.2.0\n");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().contains("react")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("django")));
    }

    @Test
    void testNextJsAndDjango(@TempDir Path tempDir) throws Exception {
        Path feDir = tempDir.resolve("packages/web_app");
        Path beDir = tempDir.resolve("packages/django_backend");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("next.config.js"), "module.exports = {}");
        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"next\": \"14.0.0\", \"react\": \"18.0.0\"}}");
        Files.writeString(beDir.resolve("manage.py"), "#!/usr/bin/env python");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("next")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("django")));
    }

    @Test
    void testFastApiAndVue(@TempDir Path tempDir) throws Exception {
        Path feDir = tempDir.resolve("apps/frontend_v2");
        Path beDir = tempDir.resolve("apps/fastapi_service");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"vue\": \"^3.0.0\"}}");
        Files.writeString(beDir.resolve("main.py"), "from fastapi import FastAPI");
        Files.writeString(beDir.resolve("requirements.txt"), "fastapi\nuvicorn\n");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("vue")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("fastapi")));
    }

    @Test
    void testGoAndReact(@TempDir Path tempDir) throws Exception {
        Path feDir = tempDir.resolve("ui");
        Path beDir = tempDir.resolve("microservices/go_api");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"react\": \"^18.0.0\"}}");
        Files.writeString(beDir.resolve("go.mod"), "module example.com/service\n\ngo 1.21\n");
        Files.writeString(beDir.resolve("main.go"), "package main\nfunc main() {}\n");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().contains("react")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("go")));
    }

    @Test
    void testRustAndReact(@TempDir Path tempDir) throws Exception {
        Path feDir = tempDir.resolve("dashboard");
        Path beDir = tempDir.resolve("core_engine");
        Files.createDirectories(feDir);
        Files.createDirectories(beDir);

        Files.writeString(feDir.resolve("package.json"), "{\"dependencies\": {\"react\": \"^18.0.0\"}}");
        Files.writeString(beDir.resolve("Cargo.toml"), "[package]\nname = \"core\"\nversion = \"0.1.0\"\n");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(2, report.getDetectedServices().size());

        List<ServiceCandidate> services = report.getDetectedServices();
        assertTrue(services.stream().anyMatch(s -> s.getFramework().contains("react")));
        assertTrue(services.stream().anyMatch(s -> s.getFramework().equals("rust")));
    }

    @Test
    void testSingleServiceDjango(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("manage.py"), "#!/usr/bin/env python");
        Files.writeString(tempDir.resolve("requirements.txt"), "django==4.2.0\n");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(1, report.getDetectedServices().size());
        assertEquals("django", report.getDetectedServices().get(0).getFramework());
    }

    @Test
    void testSingleServiceSpringBoot(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("pom.xml"), "<project><dependencies><dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-web</artifactId></dependency></dependencies></project>");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(1, report.getDetectedServices().size());
        assertEquals("spring_boot", report.getDetectedServices().get(0).getFramework());
    }

    @Test
    void testSingleServiceNextJs(@TempDir Path tempDir) throws Exception {
        Files.writeString(tempDir.resolve("next.config.js"), "module.exports = {}");
        Files.writeString(tempDir.resolve("package.json"), "{\"dependencies\": {\"next\": \"14.0.0\"}}");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(1, report.getDetectedServices().size());
        assertEquals("next", report.getDetectedServices().get(0).getFramework());
    }

    @Test
    void testConflictResolutionNextJsOverReact(@TempDir Path tempDir) throws Exception {
        // Next.js apps contain both next and react dependencies in package.json.
        // The engine must choose Next.js (higher confidence: 99%) over React (90%).
        Files.writeString(tempDir.resolve("next.config.js"), "module.exports = {}");
        Files.writeString(tempDir.resolve("package.json"), "{\"dependencies\": {\"next\": \"14.0.0\", \"react\": \"18.0.0\"}}");

        DiscoveryReport report = discoveryEngine.discover(tempDir);
        assertEquals(1, report.getDetectedServices().size());
        ServiceCandidate winner = report.getDetectedServices().get(0);
        assertEquals("next", winner.getFramework());
        assertEquals(99, winner.getConfidence());
    }
}
