package com.autopilot.service.deployment.v5.config;

import java.util.List;

/**
 * Thrown when deployment configuration validation fails (e.g. missing USER_REQUIRED variables).
 */
public class ConfigurationValidationException extends RuntimeException {

    private final List<String> missingVariables;

    public ConfigurationValidationException(String message, List<String> missingVariables) {
        super(message);
        this.missingVariables = missingVariables != null ? List.copyOf(missingVariables) : List.of();
    }

    public ConfigurationValidationException(String message) {
        this(message, List.of());
    }

    public List<String> getMissingVariables() {
        return missingVariables;
    }
}
