package com.autopilot.service.deployment.v5.runtime.python;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Capability-Based Django Repository Detector.
 * Dynamically analyzes Django repositories to determine their architecture capability type:
 * - DJANGO_REST_API: Pure API backend (DRF, Ninja, serializers, no HTML templates)
 * - DJANGO_SERVER_RENDERED: Monolithic server-rendered app (templates, HTML forms, static assets)
 * - DJANGO_HYBRID: Combined REST API and HTML template rendering
 * - DJANGO_REACT_VUE: Django API paired with decoupled/embedded React or Vue SPA
 * - DJANGO_HTMX: Monolithic server-rendered app with HTMX dynamic attributes
 *
 * @since V5.12
 */
public class DjangoCapabilityDetector {

    public enum DjangoCapability {
        DJANGO_REST_API,
        DJANGO_SERVER_RENDERED,
        DJANGO_HYBRID,
        DJANGO_REACT_VUE,
        DJANGO_HTMX
    }

    /**
     * Detects the Django project capability from project root directory and environment.
     *
     * @param projectRoot Root path of the Django repository
     * @param env Supplied environment variables
     * @return DjangoCapability classification
     */
    public static DjangoCapability detectCapability(Path projectRoot, Map<String, String> env) {
        if (projectRoot == null || !Files.exists(projectRoot)) {
            return DjangoCapability.DJANGO_SERVER_RENDERED; // Safe fallback for virtual/mock contexts
        }

        boolean hasTemplates = false;
        boolean hasRestFramework = false;
        boolean hasHtmx = false;
        boolean hasReactVue = false;
        boolean hasHtmlViews = false;

        // 1. Check folder structure
        try {
            Path templatesDir = projectRoot.resolve("templates");
            if (Files.exists(templatesDir) && Files.isDirectory(templatesDir)) {
                hasTemplates = true;
            }
            Path frontendDir = projectRoot.resolve("frontend");
            if (Files.exists(frontendDir) && (Files.exists(frontendDir.resolve("package.json")) || Files.exists(frontendDir.resolve("src")))) {
                hasReactVue = true;
            }
        } catch (Exception ignored) {}

        // 2. Scan Python & HTML source files for capability evidence
        try (Stream<Path> stream = Files.walk(projectRoot, 6)) {
            List<Path> files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> !isIgnored(projectRoot, projectRoot.relativize(p)))
                    .toList();

            for (Path p : files) {
                String fileName = p.getFileName().toString().toLowerCase();

                if (fileName.endsWith(".html")) {
                    hasTemplates = true;
                    try {
                        String content = Files.readString(p);
                        if (content.contains("hx-get") || content.contains("hx-post") || content.contains("hx-target") || content.contains("django-htmx")) {
                            hasHtmx = true;
                        }
                    } catch (Exception ignored) {}
                } else if (fileName.endsWith(".py")) {
                    try {
                        String content = Files.readString(p);
                        if (content.contains("rest_framework") || content.contains("serializers.ModelSerializer") || content.contains("ninja")) {
                            hasRestFramework = true;
                        }
                        if (content.contains("django-htmx") || content.contains("HtmxMiddleware")) {
                            hasHtmx = true;
                        }
                        if (content.contains("render(request") || content.contains("TemplateView") || content.contains("render_to_response")) {
                            hasHtmlViews = true;
                        }
                    } catch (Exception ignored) {}
                } else if (fileName.equals("package.json")) {
                    try {
                        String content = Files.readString(p);
                        if (content.contains("react") || content.contains("vue") || content.contains("vite") || content.contains("next")) {
                            hasReactVue = true;
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}

        // 3. Capability Resolution Matrix
        if (hasReactVue && hasRestFramework) {
            return DjangoCapability.DJANGO_REACT_VUE;
        }
        if (hasHtmx) {
            return DjangoCapability.DJANGO_HTMX;
        }
        if (hasRestFramework && (hasTemplates || hasHtmlViews)) {
            return DjangoCapability.DJANGO_HYBRID;
        }
        if (hasRestFramework && !hasTemplates && !hasHtmlViews) {
            return DjangoCapability.DJANGO_REST_API;
        }
        if (hasTemplates || hasHtmlViews) {
            return DjangoCapability.DJANGO_SERVER_RENDERED;
        }

        // Default for standard monolithic Django apps
        return DjangoCapability.DJANGO_SERVER_RENDERED;
    }

    private static boolean isIgnored(Path root, Path relative) {
        for (Path part : relative) {
            String n = part.toString();
            if (n.equals(".git") || n.equals("venv") || n.equals(".venv") || n.equals("__pycache__") ||
                    n.equals("site-packages") || n.equals("node_modules") || n.equals("target") || n.equals("build")) {
                return true;
            }
        }
        return false;
    }
}
