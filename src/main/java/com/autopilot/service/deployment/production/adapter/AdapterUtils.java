package com.autopilot.service.deployment.production.adapter;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Shared utilities for framework configuration adapters.
 * Centralizes file scanning and value-detection helpers.
 */
public final class AdapterUtils {

    private AdapterUtils() {}

    public static List<Path> findFiles(String dirPath, String fileNamePattern) {
        List<Path> result = new ArrayList<>();
        if (dirPath == null) return result;
        Path root = Path.of(dirPath);
        if (!Files.exists(root)) return result;
        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.getFileName().toString().matches(fileNamePattern))
                  .forEach(result::add);
        } catch (IOException ignored) {}
        return result;
    }

    public static List<String> readLines(Path file) {
        try { return Files.readAllLines(file); }
        catch (IOException e) { return Collections.emptyList(); }
    }

    public static String readContent(Path file) {
        try { return Files.readString(file); }
        catch (IOException e) { return ""; }
    }

    /** Returns true if the value is an internal Deployrix placeholder that must not be validated. */
    public static boolean isPlaceholder(String val) {
        if (val == null || val.isBlank()) return false;
        String lower = val.toLowerCase();
        return lower.contains("placeholder") || lower.contains("autopilot_");
    }

    /** Returns true if the value looks like a development placeholder secret. */
    public static boolean isDevelopmentSecret(String val) {
        if (val == null) return false;
        String lower = val.toLowerCase();
        return lower.contains("changeme") || lower.contains("todo")
                || lower.contains("replace_me") || lower.contains("your_secret_here")
                || lower.contains("temp_secret") || lower.contains("insecure")
                || lower.equals("secret") || lower.equals("password");
    }

    /** Returns true if a connection string points to localhost. */
    public static boolean isLocalhostConnection(String conn) {
        if (conn == null) return false;
        return conn.contains("localhost") || conn.contains("127.0.0.1") || conn.contains("0.0.0.0");
    }

    /** Gets an environment value, skipping internal placeholders. */
    public static String getEnv(Map<String, String> env, String... keys) {
        for (String key : keys) {
            String val = env.get(key);
            if (val != null && !val.isBlank() && !isPlaceholder(val)) {
                return val;
            }
        }
        return null;
    }

    /**
     * Finds a negotiated database dependency from the deployment contract, if present.
     */
    public static com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor findNegotiatedDatabase(
            com.autopilot.service.deployment.validation.ResolvedDeploymentContract contract, String engine) {
        if (contract == null || contract.getDependencies() == null) return null;
        for (com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor dep : contract.getDependencies()) {
            if (dep.getType() != null && dep.getType().equalsIgnoreCase(engine)) {
                return dep;
            }
            if (engine != null && dep.getType() != null) {
                String depTypeLower = dep.getType().toLowerCase();
                String engineLower = engine.toLowerCase();
                if ((engineLower.contains("postgres") && depTypeLower.contains("postgres"))
                        || (engineLower.contains("mysql") && depTypeLower.contains("mysql"))
                        || (engineLower.contains("sqlite") && depTypeLower.contains("sqlite"))) {
                    return dep;
                }
            }
        }
        return null;
    }

    /**
     * Finds a negotiated cache dependency from the deployment contract, if present.
     */
    public static com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor findNegotiatedCache(
            com.autopilot.service.deployment.validation.ResolvedDeploymentContract contract, String engine) {
        if (contract == null || contract.getDependencies() == null) return null;
        for (com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor dep : contract.getDependencies()) {
            if (dep.getType() != null && dep.getType().equalsIgnoreCase(engine)) {
                return dep;
            }
            if (engine != null && dep.getType() != null) {
                String depTypeLower = dep.getType().toLowerCase();
                String engineLower = engine.toLowerCase();
                if (engineLower.contains("redis") && depTypeLower.contains("redis")) {
                    return dep;
                }
            }
        }
        return null;
    }
}
