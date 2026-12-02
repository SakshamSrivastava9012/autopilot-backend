package com.autopilot.service.deployment.v5.config;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Universal Configuration Engine.
 *
 * <p>Implements Deployrix's universal configuration pipeline:
 * <pre>
 * Repository Analysis / Discovery
 *         ↓
 * Secret Classification
 *         ↓
 * Default Resolution
 *         ↓
 * Secret Generation
 *         ↓
 * Validation
 *         ↓
 * Environment Injection
 * </pre>
 *
 * Enforces the invariant:
 * - NO empty string values (`KEY=` or `KEY=""`) are ever injected into container runtimes.
 * - Framework-independent, zero framework-specific code.
 *
 * @since V5.10
 */
@Service
@RequiredArgsConstructor
public class UniversalConfigurationEngine {

    private final ConfigurationClassifier classifier;
    private final SecretGenerator secretGenerator;
    private final UniversalAliasResolver aliasResolver;

    /**
     * Process and validate a map of environment variables prior to deployment.
     *
     * @param inputEnv Environment variables collected from discovery, configs, user inputs, and defaults
     * @return Fully resolved, non-empty environment map ready for container injection
     * @throws ConfigurationValidationException if missing any USER_REQUIRED variables
     */
    public Map<String, String> processAndValidateEnvironment(Map<String, String> inputEnv) {
        if (inputEnv == null) {
            inputEnv = Collections.emptyMap();
        }

        Map<String, String> resolvedEnv = new LinkedHashMap<>();
        List<String> missingUserRequiredKeys = new ArrayList<>();

        for (Map.Entry<String, String> entry : inputEnv.entrySet()) {
            String key = entry.getKey();
            if (key == null || key.isBlank()) continue;

            String val = entry.getValue();
            boolean hasValue = val != null && !val.trim().isEmpty() && !val.trim().equals("\"\"") && !val.trim().equals("''");

            if (hasValue) {
                // If value exists, inject it as-is (preserves .env files, Vault secrets, user overrides)
                resolvedEnv.put(key, val.trim());
            } else {
                // Check if an equivalent alias variable has a non-empty value in inputEnv
                String aliasValue = aliasResolver.resolveEquivalentValue(key, inputEnv);
                if (aliasValue != null) {
                    resolvedEnv.put(key, aliasValue);
                    System.out.println("🔄 UniversalConfigurationEngine: Resolved alias equivalent for [" + key + "] -> [" + aliasValue + "]");
                    continue;
                }

                // Value is empty/missing — classify and apply universal rules
                SecretClassification category = classifier.classify(key);

                switch (category) {
                    case REQUIRED_SECRET:
                        // Generate secure secret
                        String generatedSecret = secretGenerator.generateSecret(key);
                        resolvedEnv.put(key, generatedSecret);
                        System.out.println("🛡️ UniversalConfigurationEngine: Generated secure secret for [" + key + "]");
                        break;

                    case GENERATED_DEFAULT:
                        // Compute default values
                        if (key.equalsIgnoreCase("PORT") || key.equalsIgnoreCase("SERVER_PORT") || key.equalsIgnoreCase("APP_PORT")) {
                            resolvedEnv.put(key, "8080");
                        } else if (key.equalsIgnoreCase("HOST") || key.equalsIgnoreCase("SERVER_HOST")) {
                            resolvedEnv.put(key, "0.0.0.0");
                        }
                        break;

                    case USER_REQUIRED:
                        // User must provide this variable — record missing key
                        missingUserRequiredKeys.add(key);
                        break;

                    case DISCOVERED:
                    case OPTIONAL:
                    default:
                        // Omit empty optional/discovered variables from injection
                        // Never inject KEY= or KEY=""
                        break;
                }
            }
        }

        // Validate USER_REQUIRED variables
        if (!missingUserRequiredKeys.isEmpty()) {
            throw new ConfigurationValidationException(
                    "Deployment Failed: Required user configuration variable(s) missing: " +
                    missingUserRequiredKeys + ". Please provide these environment variables in your deployment configuration.",
                    missingUserRequiredKeys
            );
        }

        // Propagate known alias values to all equivalent alias keys across the environment
        aliasResolver.propagateAliases(resolvedEnv);

        // Validation Check: Verify NO empty or null values exist in resolvedEnv
        for (Map.Entry<String, String> entry : resolvedEnv.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalStateException("Invariant Failure: Empty environment variable value detected for key: " + entry.getKey());
            }
        }

        return resolvedEnv;
    }
}
