package com.autopilot.service.deployment.v5.runtime.startup;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validates that framework identity always originates from immutable framework detection.
 *
 * <p>Framework identity must be a canonical framework name (django, spring_boot, express, etc.).
 * It must NEVER be:
 * <ul>
 *   <li>A UUID or deployment ID</li>
 *   <li>A container name (e.g., autopilot-xxx-api)</li>
 *   <li>An image name (e.g., 123456.dkr.ecr.us-east-1.amazonaws.com/repo:tag)</li>
 *   <li>A service name containing deployment identifiers</li>
 * </ul>
 */
public final class FrameworkIdentityValidator {

    /** Canonical framework names that are always allowed. */
    private static final Set<String> CANONICAL_FRAMEWORKS = Set.of(
            "django", "spring_boot", "spring-boot", "spring", "express", "react_vite",
            "react", "nextjs", "next", "fastapi", "flask", "go", "rust", "laravel",
            "rails", "ruby", "node", "angular", "vue", "nuxt", "dotnet", "php",
            "python", "java", "generic", "docker", "quarkus", "micronaut", "nestjs"
    );

    /** Pattern matching full UUID (8-4-4-4-12 hex) */
    private static final Pattern UUID_PATTERN = Pattern.compile(
            ".*[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}.*");

    /** Pattern matching partial UUID fragment (4+ hex digits separated by hyphen) — catches service/deployment IDs like 5afe-4c5d */
    private static final Pattern PARTIAL_UUID_PATTERN = Pattern.compile(
            ".*[0-9a-f]{4,}-[0-9a-f]{4,}.*");

    /** Pattern matching container/docker IDs (12-64 hex chars only) */
    private static final Pattern CONTAINER_ID_PATTERN = Pattern.compile(
            "^[0-9a-f]{12,64}$");

    /** Pattern matching image references containing registry URLs */
    private static final Pattern IMAGE_NAME_PATTERN = Pattern.compile(
            ".*[/:].*");

    /** Keywords that indicate deployment artifacts, not framework identities */
    private static final Set<String> FORBIDDEN_KEYWORDS = Set.of(
            "container", "service", "image", "deployment", "generated", "autopilot"
    );

    /**
     * Verifies that all framework identity parameters are consistent and represent
     * a canonical framework identity — never a UUID, container name, or deployment artifact.
     */
    public static void verifyFrameworkIdentity(String detected, String context, String negotiation, String verification, String diagnostics) {
        if (detected == null || context == null || negotiation == null || verification == null || diagnostics == null) {
            throw new FrameworkIdentityViolationException("Framework identity components cannot be null. "
                + "Detected: " + detected + ", Context: " + context + ", Negotiation: " + negotiation
                + ", Verification: " + verification + ", Diagnostics: " + diagnostics);
        }

        // Validate each individual identity value is canonical
        validateSingleIdentity(detected, "detected");
        validateSingleIdentity(context, "context");
        validateSingleIdentity(negotiation, "negotiation");
        validateSingleIdentity(verification, "verification");
        validateSingleIdentity(diagnostics, "diagnostics");

        String d = normalize(detected);
        String c = normalize(context);
        String n = normalize(negotiation);
        String v = normalize(verification);
        String diag = normalize(diagnostics);

        if (!d.equals(c) || !d.equals(n) || !d.equals(v) || !d.equals(diag)) {
            throw new FrameworkIdentityViolationException(
                String.format("Framework identity mismatch detected! "
                    + "Detected: %s, Context: %s, Negotiation: %s, Verification: %s, Diagnostics: %s",
                    detected, context, negotiation, verification, diagnostics)
            );
        }
    }

    /**
     * Validates a single framework identity value is canonical and not a deployment artifact.
     *
     * @param value the framework identity value to validate
     * @param label the label for error messages
     * @throws FrameworkIdentityViolationException if the value is not a canonical framework name
     */
    public static void validateSingleIdentity(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' cannot be null or empty");
        }

        String lower = value.trim().toLowerCase();

        // Check against canonical names first — fast path
        if (CANONICAL_FRAMEWORKS.contains(lower)) {
            return;
        }

        // Reject UUIDs
        if (UUID_PATTERN.matcher(lower).matches()) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' cannot be a UUID: " + value);
        }

        // Reject partial UUIDs (service IDs like 5afe-4c5d-a178-bfb6a623d690-api)
        if (PARTIAL_UUID_PATTERN.matcher(lower).matches()) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' cannot contain deployment/service identifiers: " + value);
        }

        // Reject container IDs (12-64 hex characters)
        if (CONTAINER_ID_PATTERN.matcher(lower).matches()) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' cannot be a container ID: " + value);
        }

        // Reject image names (containing / or :)
        if (IMAGE_NAME_PATTERN.matcher(lower).matches()) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' cannot be an image name: " + value);
        }

        // Reject forbidden keywords
        boolean isAllowedDb = lower.equals("mongodb") || lower.equals("mariadb")
                || lower.equals("cockroachdb") || lower.equals("dynamodb") || lower.equals("db2");
        for (String keyword : FORBIDDEN_KEYWORDS) {
            if (lower.contains(keyword)) {
                if (keyword.equals("service") && lower.equals("generic")) continue;
                if (keyword.equals("container") && isAllowedDb) continue;
                throw new FrameworkIdentityViolationException(
                        "Framework identity '" + label + "' contains forbidden keyword '" + keyword + "': " + value);
            }
        }

        // Reject if it contains "db" but is not a known database framework
        if (lower.contains("db") && !isAllowedDb) {
            throw new FrameworkIdentityViolationException(
                    "Framework identity '" + label + "' contains 'db' but is not a known database framework: " + value);
        }
    }

    /**
     * Checks if a value is a canonical framework name.
     *
     * @param value the value to check
     * @return true if the value is a recognized canonical framework name
     */
    public static boolean isCanonicalFramework(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        return CANONICAL_FRAMEWORKS.contains(value.trim().toLowerCase());
    }

    private static String normalize(String framework) {
        if (framework == null) {
            return "";
        }
        String normalized = framework.trim().toLowerCase();
        // Standardize common frameworks/variants
        if (normalized.contains("spring")) {
            return "spring_boot";
        }
        if (normalized.contains("react") || normalized.contains("vite")) {
            return "react";
        }
        if (normalized.contains("fastapi")) {
            return "fastapi";
        }
        if (normalized.contains("django")) {
            return "django";
        }
        if (normalized.contains("express") || normalized.contains("node")) {
            return "express";
        }
        return normalized;
    }
}
