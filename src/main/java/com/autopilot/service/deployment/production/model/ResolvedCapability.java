package com.autopilot.service.deployment.production.model;

/**
 * A single resolved capability with its status, value, and source provenance.
 *
 * <p>Validators consume these objects. They never need to know which framework
 * produced the value or what environment variable name was used.
 *
 * @param <T> The type of the resolved value
 */
public final class ResolvedCapability<T> {
    private final CapabilityStatus status;
    private final T value;
    private final ConfigurationSource source;

    private ResolvedCapability(CapabilityStatus status, T value, ConfigurationSource source) {
        this.status = status;
        this.value = value;
        this.source = source;
    }

    /** The capability was resolved successfully. */
    public static <T> ResolvedCapability<T> resolved(T value, ConfigurationSource source) {
        return new ResolvedCapability<>(CapabilityStatus.RESOLVED, value, source);
    }

    /** The capability is required but could not be resolved. */
    public static <T> ResolvedCapability<T> unresolved() {
        return new ResolvedCapability<>(CapabilityStatus.UNRESOLVED, null, null);
    }

    /** The capability is not applicable to this deployment. */
    public static <T> ResolvedCapability<T> notApplicable() {
        return new ResolvedCapability<>(CapabilityStatus.NOT_APPLICABLE, null, null);
    }

    /** The capability was resolved but contains a development-only value. */
    public static <T> ResolvedCapability<T> developmentOnly(T value, ConfigurationSource source) {
        return new ResolvedCapability<>(CapabilityStatus.DEVELOPMENT_ONLY, value, source);
    }

    public CapabilityStatus getStatus() { return status; }
    public T getValue() { return value; }
    public ConfigurationSource getSource() { return source; }

    public boolean isResolved() { return status == CapabilityStatus.RESOLVED; }
    public boolean isUnresolved() { return status == CapabilityStatus.UNRESOLVED; }
    public boolean isNotApplicable() { return status == CapabilityStatus.NOT_APPLICABLE; }
    public boolean isDevelopmentOnly() { return status == CapabilityStatus.DEVELOPMENT_ONLY; }
    public boolean isActive() { return status != CapabilityStatus.NOT_APPLICABLE; }

    @Override
    public String toString() {
        return "ResolvedCapability{status=" + status + ", value=" + value + ", source=" + source + '}';
    }
}
