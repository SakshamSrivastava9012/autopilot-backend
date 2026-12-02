package com.autopilot.service.deployment.v5.runtime.compatibility;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryBehaviorDiscoveryEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void testDiscoverServerRenderedCapabilities() throws IOException {
        // Create mock server-rendered repository structure
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Files.writeString(templatesDir.resolve("index.html"), "<html><head><link rel=\"stylesheet\" href=\"{% static 'style.css' %}\"></head><body><form action=\"/login\"></form></body></html>");

        Path staticDir = tempDir.resolve("static");
        Files.createDirectories(staticDir);
        Files.writeString(staticDir.resolve("style.css"), "body { color: red; }");

        Path settingsFile = tempDir.resolve("settings.py");
        Files.writeString(settingsFile, "STATIC_URL = '/static/'\nFORCE_SCRIPT_NAME = '/app'\ncollectstatic\nstaticfiles_finders");

        RepositoryBehaviorDiscoveryEngine engine = new RepositoryBehaviorDiscoveryEngine();
        RuntimeCompatibilityContract contract = engine.discoverCapabilities(tempDir.toFile(), "test-dep-123", "/app-123");

        assertNotNull(contract);
        assertEquals("/app-123", contract.getBasePath());
        assertTrue(contract.getApplicationBehavior().isSupportsServerRendering());
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.SERVER_RENDERED, contract.getApplicationBehavior().getStyle());

        assertTrue(contract.getStaticBehavior().isRequiresStaticCollection());
        assertTrue(contract.getStaticBehavior().isHandlesStaticViaFinders());
        assertEquals("/app-123/static/", contract.getStaticBehavior().getStaticUrlPrefix());

        assertTrue(contract.getProxyBehavior().isRequiresScriptNameInject());
        assertTrue(contract.getTemplateBehavior().isContainsHardcodedRootPaths());
        assertTrue(contract.getTemplateBehavior().isContainsStaticTags());
    }

    @Test
    void testDiscoverApiOnlyCapabilities() throws IOException {
        Path apiFile = tempDir.resolve("api_controller.py");
        Files.writeString(apiFile, "def get_users(): return jsonify([])");

        RepositoryBehaviorDiscoveryEngine engine = new RepositoryBehaviorDiscoveryEngine();
        RuntimeCompatibilityContract contract = engine.discoverCapabilities(tempDir.toFile(), "test-dep-456", "/app-456");

        assertNotNull(contract);
        assertFalse(contract.getApplicationBehavior().isSupportsServerRendering());
        assertEquals(RuntimeCompatibilityContract.ApplicationStyle.API_ONLY, contract.getApplicationBehavior().getStyle());
    }
}
