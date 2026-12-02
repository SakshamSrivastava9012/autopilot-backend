package com.autopilot.service.deployment.v5.config;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Universal, cryptographically secure secret generator.
 * Framework-independent secret creation supporting Base64, Hex, and URL-safe formats.
 *
 * @since V5.10
 */
@Service
public class SecretGenerator {

    private final SecureRandom secureRandom = new SecureRandom();

    public enum Format {
        URL_SAFE,
        BASE64,
        BASE64_PREFIXED,
        HEX
    }

    /**
     * Generates an appropriate secure secret based on key conventions.
     *
     * @param key Variable key name (e.g. "APP_KEY", "DJANGO_SECRET_KEY", "JWT_SECRET")
     * @return Cryptographically secure secret string
     */
    public String generateSecret(String key) {
        if (key == null || key.isBlank()) {
            return generateUrlSafeSecret(50);
        }

        String upper = key.toUpperCase();

        // Laravel convention or explicit base64 demand
        if (upper.equals("APP_KEY") || upper.startsWith("BASE64_")) {
            return generateBase64PrefixedSecret(32);
        }

        // Rails master key or hex secrets
        if (upper.contains("MASTER_KEY") || upper.contains("HEX_KEY")) {
            return generateHexSecret(32); // 64 hex chars
        }

        // Default: 50-character URL-safe printable alphanumeric secret for Django, Node, Flask, FastAPI, Rails, Spring, etc.
        return generateUrlSafeSecret(50);
    }

    /**
     * Generates a secret using a specific format and byte/char length.
     */
    public String generateSecret(Format format, int length) {
        return switch (format) {
            case BASE64 -> generateBase64Secret(length);
            case BASE64_PREFIXED -> generateBase64PrefixedSecret(length);
            case HEX -> generateHexSecret(length);
            case URL_SAFE -> generateUrlSafeSecret(length);
        };
    }

    /**
     * Generates a URL-safe alphanumeric secret string.
     */
    public String generateUrlSafeSecret(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int idx = secureRandom.nextInt(chars.length());
            sb.append(chars.charAt(idx));
        }
        return sb.toString();
    }

    /**
     * Generates a Base64-encoded secret string from random bytes.
     */
    public String generateBase64Secret(int byteLength) {
        byte[] bytes = new byte[byteLength];
        secureRandom.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * Generates a Laravel-compatible base64: prefixed secret.
     */
    public String generateBase64PrefixedSecret(int byteLength) {
        return "base64:" + generateBase64Secret(byteLength);
    }

    /**
     * Generates a Hex-encoded secret string.
     */
    public String generateHexSecret(int byteLength) {
        byte[] bytes = new byte[byteLength];
        secureRandom.nextBytes(bytes);
        StringBuilder sb = new StringBuilder(byteLength * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
