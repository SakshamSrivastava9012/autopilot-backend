package com.autopilot.analyzer.identity;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Canonical Service Identity System (CSIS) — Identity Generator.
 * Generates immutable, deterministic, unique service IDs based on repository metadata.
 *
 * Identity pattern: svc_<6-8 hex chars>
 *
 * @since CSIS V5.4
 */
@Component
public class CanonicalServiceIdGenerator {

    /**
     * Generates a deterministic unique service ID for a service inside a repository.
     *
     * @param repositoryRoot Absolute path of the repository root
     * @param relativePath Relative path of the service directory from repository root
     * @param framework Detected framework (e.g. spring_boot, django, react_vite)
     * @param language Programming language (e.g. java, python, javascript)
     * @param entrypoint Start command or entrypoint
     * @return Deterministic serviceId in format "svc_<hex>"
     */
    public String generateServiceId(String repositoryRoot, String relativePath, String framework, String language, String entrypoint) {
        String repoNorm = repositoryRoot != null ? repositoryRoot.trim() : "";
        String pathNorm = relativePath != null ? relativePath.replace('\\', '/').trim() : ".";
        if (pathNorm.startsWith("./")) {
            pathNorm = pathNorm.substring(2);
        }
        String fwNorm = framework != null ? framework.toLowerCase().trim() : "";
        String langNorm = language != null ? language.toLowerCase().trim() : "";
        String epNorm = entrypoint != null ? entrypoint.trim() : "";

        String seed = repoNorm + "::" + pathNorm + "::" + fwNorm + "::" + langNorm + "::" + epNorm;

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(seed.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < 4; i++) { // 4 bytes = 8 hex characters
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return "svc_" + hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            int hash = Math.abs(seed.hashCode());
            return "svc_" + String.format("%06x", hash);
        }
    }
}
