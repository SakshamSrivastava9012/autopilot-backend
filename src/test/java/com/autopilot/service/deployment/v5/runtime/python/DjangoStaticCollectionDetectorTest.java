package com.autopilot.service.deployment.v5.runtime.python;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DjangoStaticCollectionDetectorTest {

    @Test
    @DisplayName("Returns true if STATIC_ROOT is present in environment variables")
    void supportsStaticCollection_whenInEnv_returnsTrue() {
        Map<String, String> env = Map.of("STATIC_ROOT", "/app/staticfiles");
        assertTrue(DjangoStaticCollectionDetector.supportsStaticCollection(null, env));
    }

    @Test
    @DisplayName("Returns true if settings.py defines STATIC_ROOT")
    void supportsStaticCollection_whenInSettingsFile_returnsTrue(@TempDir Path tempDir) throws IOException {
        Path settingsFile = tempDir.resolve("settings.py");
        Files.writeString(settingsFile, "import os\nSTATIC_ROOT = os.path.join(BASE_DIR, 'static')\n");

        assertTrue(DjangoStaticCollectionDetector.supportsStaticCollection(tempDir, Map.of()));
    }

    @Test
    @DisplayName("Returns false when STATIC_ROOT is missing from settings and env")
    void supportsStaticCollection_whenMissing_returnsFalse(@TempDir Path tempDir) throws IOException {
        Path settingsFile = tempDir.resolve("settings.py");
        Files.writeString(settingsFile, "SECRET_KEY = 'test'\nALLOWED_HOSTS = ['*']\n");

        assertFalse(DjangoStaticCollectionDetector.supportsStaticCollection(tempDir, Map.of()));
    }
}
