package com.autopilot.service.deployment.production.model;

/**
 * A resolved secret — the framework-agnostic representation of any secret
 * the application requires at runtime.
 */
public final class ResolvedSecret {
    private final String purpose;         // "application_key", "session_key", "jwt_signing", "encryption", "api_key"
    private final boolean resolved;
    private final boolean placeholder;    // contains "changeme", "todo", etc.
    private final ConfigurationSource source;

    public ResolvedSecret(String purpose, boolean resolved, boolean placeholder, ConfigurationSource source) {
        this.purpose = purpose;
        this.resolved = resolved;
        this.placeholder = placeholder;
        this.source = source;
    }

    public String getPurpose() { return purpose; }
    public boolean isResolved() { return resolved; }
    public boolean isPlaceholder() { return placeholder; }
    public ConfigurationSource getSource() { return source; }

    @Override
    public String toString() {
        return "ResolvedSecret{purpose='" + purpose + "', resolved=" + resolved + ", placeholder=" + placeholder + '}';
    }
}
