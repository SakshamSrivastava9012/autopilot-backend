package com.autopilot.service.deployment.v5.runtime.python;

import com.autopilot.service.deployment.v5.runtime.python.DjangoCapabilityDetector.DjangoCapability;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DjangoCapabilityDetectorTest {

    @Test
    @DisplayName("Detects pure DJANGO_REST_API when rest_framework is present without templates")
    void detect_restApi(@TempDir Path tempDir) throws IOException {
        Path viewsFile = tempDir.resolve("views.py");
        Files.writeString(viewsFile, "from rest_framework.views import APIView\nclass UserView(APIView):\n    pass\n");

        DjangoCapability cap = DjangoCapabilityDetector.detectCapability(tempDir, Map.of());
        assertEquals(DjangoCapability.DJANGO_REST_API, cap);
    }

    @Test
    @DisplayName("Detects DJANGO_SERVER_RENDERED when templates directory or HTML templates are present")
    void detect_serverRendered(@TempDir Path tempDir) throws IOException {
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Files.writeString(templatesDir.resolve("index.html"), "<h1>Welcome</h1>");

        DjangoCapability cap = DjangoCapabilityDetector.detectCapability(tempDir, Map.of());
        assertEquals(DjangoCapability.DJANGO_SERVER_RENDERED, cap);
    }

    @Test
    @DisplayName("Detects DJANGO_HTMX when HTMX template attributes or middleware are present")
    void detect_htmx(@TempDir Path tempDir) throws IOException {
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Files.writeString(templatesDir.resolve("index.html"), "<div hx-get='/api/data'></div>");

        DjangoCapability cap = DjangoCapabilityDetector.detectCapability(tempDir, Map.of());
        assertEquals(DjangoCapability.DJANGO_HTMX, cap);
    }

    @Test
    @DisplayName("Detects DJANGO_HYBRID when both rest_framework and HTML templates are present")
    void detect_hybrid(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("views.py"), "from rest_framework import serializers\n");
        Path templatesDir = tempDir.resolve("templates");
        Files.createDirectories(templatesDir);
        Files.writeString(templatesDir.resolve("home.html"), "<p>Home</p>");

        DjangoCapability cap = DjangoCapabilityDetector.detectCapability(tempDir, Map.of());
        assertEquals(DjangoCapability.DJANGO_HYBRID, cap);
    }
}
