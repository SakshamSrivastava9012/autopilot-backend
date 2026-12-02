package com.autopilot.service.deployment.configurer;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Immutable value object that computes the set of hosts a deployment
 * <em>must</em> contain in its ALLOWED_HOSTS (or equivalent) configuration.
 *
 * <p>The set is derived exclusively from the {@link DeploymentContext}:
 * <ul>
 *   <li>Public IP — always required</li>
 *   <li>{@code localhost} — always required</li>
 *   <li>{@code 127.0.0.1} — always required</li>
 *   <li>Application domain — required <strong>only when assigned</strong></li>
 * </ul>
 *
 * <p>Null, blank, and duplicate values are silently ignored during construction.
 * All comparisons are case-insensitive and whitespace-trimmed.
 *
 * <p>This class is framework-agnostic and can be reused by any
 * {@link FrameworkDeploymentConfigurer} (Django, Laravel, Rails, etc.).
 */
public final class RequiredHostSet {

    private final Set<String> hosts;

    private RequiredHostSet(Set<String> hosts) {
        this.hosts = Collections.unmodifiableSet(hosts);
    }

    /**
     * Builds the required host set from a {@link DeploymentContext}.
     *
     * <p>Only non-null, non-blank context values are included.
     * {@code localhost} and {@code 127.0.0.1} are always present.
     */
    public static RequiredHostSet from(DeploymentContext context) {
        Set<String> required = new LinkedHashSet<>();
        addIfPresent(required, context.getPublicIp());
        required.add("localhost");
        required.add("127.0.0.1");
        addIfPresent(required, context.getApplicationDomain());
        return new RequiredHostSet(required);
    }

    /**
     * Validates that the given collection of allowed hosts contains
     * every entry in this required set.
     *
     * @param allowedHosts the parsed ALLOWED_HOSTS entries
     * @throws DeploymentInvariantViolationException if any required
     *         host is missing from {@code allowedHosts}
     */
    public void validate(Collection<String> allowedHosts) {
        Set<String> normalized = allowedHosts.stream()
                .map(h -> h.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<String> missing = new ArrayList<>();
        for (String required : hosts) {
            if (!normalized.contains(required.toLowerCase(Locale.ROOT))) {
                missing.add(required);
            }
        }

        if (!missing.isEmpty()) {
            throw new DeploymentInvariantViolationException(
                    "ALLOWED_HOSTS is missing required entries: " + missing);
        }
    }

    /**
     * Returns a comma-separated string suitable for direct injection
     * into an environment variable (e.g. {@code ALLOWED_HOSTS}).
     */
    public String toCommaSeparated() {
        return String.join(",", hosts);
    }

    /**
     * Returns the immutable set of required hosts.
     */
    public Set<String> getHosts() {
        return hosts;
    }

    /**
     * Prints structured diagnostics for deployment logging.
     */
    public void printDiagnostics(String publicIp, String domain, String generatedAllowedHosts) {
        System.out.println("===== Django Environment Validation =====");
        System.out.println();
        System.out.println("Public IP:");
        System.out.println(publicIp);
        System.out.println();
        System.out.println("Deployment Domain:");
        System.out.println(domain != null && !domain.isBlank() ? domain : "<none>");
        System.out.println();
        System.out.println("Generated ALLOWED_HOSTS:");
        for (String h : generatedAllowedHosts.split(",")) {
            System.out.println(h.trim());
        }
        System.out.println();
        System.out.println("Required Hosts:");
        for (String h : hosts) {
            System.out.println(h);
        }
        System.out.println();
    }

    private static void addIfPresent(Set<String> set, String value) {
        if (value != null && !value.isBlank()) {
            set.add(value.trim());
        }
    }
}
