package com.autopilot.service.deployment.v5.runtime.python;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Universal Django Static Collection Compatibility Detector.
 * Determines whether a Django repository supports 'collectstatic' execution
 * based on presence of STATIC_ROOT, STATICFILES_STORAGE, or explicit configuration.
 *
 * @since V5.11
 */
public class DjangoStaticCollectionDetector {

    /**
     * Determines whether the Django project at projectRoot supports static collection.
     *
     * @param projectRoot Resolved root directory of the Django project
     * @param env Environment variables supplied to the project
     * @return true if static collection is supported; false if STATIC_ROOT is missing
     */
    public static boolean supportsStaticCollection(Path projectRoot, Map<String, String> env) {
        if (env != null) {
            String envStaticRoot = env.get("STATIC_ROOT");
            if (envStaticRoot == null) envStaticRoot = env.get("DJANGO_STATIC_ROOT");
            if (envStaticRoot != null && !envStaticRoot.isBlank() && !envStaticRoot.contains("placeholder")) {
                return true;
            }
        }

        if (projectRoot == null || !Files.exists(projectRoot)) {
            return true;
        }

        try (Stream<Path> stream = Files.walk(projectRoot, 6)) {
            List<Path> settingsFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals("settings.py") || p.getFileName().toString().endsWith("_settings.py"))
                    .filter(p -> !isIgnored(projectRoot, projectRoot.relativize(p)))
                    .toList();

            for (Path settingsFile : settingsFiles) {
                String content = Files.readString(settingsFile);
                if (content.contains("STATIC_ROOT")
                        || content.contains("STATICFILES_STORAGE")
                        || content.contains("STORAGES")
                        || content.contains("collectstatic")) {
                    return true;
                }
            }
        } catch (Exception ignored) {}

        return false;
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
