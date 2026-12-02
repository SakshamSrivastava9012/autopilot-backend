package com.autopilot.service.deployment.production.model;

/**
 * Tracks the origin of a resolved configuration value.
 * Used in validation reports to tell the user WHERE the value came from.
 */
public final class ConfigurationSource {
    private final String origin;     // "environment", "config_file", "provider", "code", "runtime_default", "deployment_override", "secrets_manager"
    private final String file;       // e.g. "settings.py", "application.properties", null if not file-based
    private final Integer line;      // line number, null if not applicable
    private final String key;        // the framework-specific key that was read (for reporting only)

    public ConfigurationSource(String origin, String file, Integer line, String key) {
        this.origin = origin;
        this.file = file;
        this.line = line;
        this.key = key;
    }

    public static ConfigurationSource environment(String key) {
        return new ConfigurationSource("environment", null, null, key);
    }

    public static ConfigurationSource configFile(String file, int line, String key) {
        return new ConfigurationSource("config_file", file, line, key);
    }

    public static ConfigurationSource provider(String key) {
        return new ConfigurationSource("provider", null, null, key);
    }

    public static ConfigurationSource code(String file, int line) {
        return new ConfigurationSource("code", file, line, null);
    }

    public static ConfigurationSource runtimeDefault(String key) {
        return new ConfigurationSource("runtime_default", null, null, key);
    }

    public static ConfigurationSource deploymentOverride(String key) {
        return new ConfigurationSource("deployment_override", null, null, key);
    }

    public static ConfigurationSource secretsManager(String key) {
        return new ConfigurationSource("secrets_manager", null, null, key);
    }

    public String getOrigin() { return origin; }
    public String getFile() { return file; }
    public Integer getLine() { return line; }
    public String getKey() { return key; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(origin);
        if (file != null) sb.append(" [").append(file);
        if (line != null) sb.append(":").append(line);
        if (file != null) sb.append("]");
        if (key != null) sb.append(" (").append(key).append(")");
        return sb.toString();
    }
}
