package com.autopilot.service.deployment.v5.config;

import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Universal Environment Variable Alias Resolver.
 * Maps equivalent configuration variable names across ecosystem conventions.
 * Framework-independent, pure data-driven alias resolution.
 *
 * @since V5.10
 */
@Component("universalAliasResolver")
public class UniversalAliasResolver {

    /** Grouping of equivalent variable names across ecosystems */
    private static final List<Set<String>> ALIAS_GROUPS = List.of(
            Set.of("DEBUG", "DJANGO_DEBUG", "APP_DEBUG", "REACT_APP_DEBUG", "VITE_DEBUG", "NODE_DEBUG", "FLASK_DEBUG"),
            Set.of("SECRET_KEY", "DJANGO_SECRET_KEY", "APP_KEY", "SECRET_KEY_BASE", "SESSION_SECRET", "JWT_SECRET", "COOKIE_SECRET", "CSRF_SECRET", "RAILS_MASTER_KEY", "SECURITY_KEY", "AUTH_SECRET"),
            Set.of("PORT", "SERVER_PORT", "APP_PORT", "HTTP_PORT", "LISTEN_PORT"),
            Set.of("HOST", "SERVER_HOST", "BIND_ADDRESS"),
            Set.of("DATABASE_URL", "DB_URL", "MYSQL_URL", "POSTGRES_URL", "PG_URL", "SPRING_DATASOURCE_URL", "SQLITE_URL", "SQLITE_DB_PATH", "SQLITE_DATABASE", "DATABASE_FILE", "MONGODB_URI"),
            Set.of("REDIS_URL", "CACHE_URL", "REDIS_HOST", "SPRING_DATA_REDIS_HOST"),
            Set.of("ENVIRONMENT", "NODE_ENV", "ENV", "APP_ENV", "FLASK_ENV", "SPRING_PROFILES_ACTIVE", "RAILS_ENV"),
            Set.of("ALLOWED_HOSTS", "DJANGO_ALLOWED_HOSTS"),
            Set.of("USE_X_FORWARDED_HOST", "DJANGO_USE_X_FORWARDED_HOST"),
            Set.of("SECURE_PROXY_SSL_HEADER", "DJANGO_SECURE_PROXY_SSL_HEADER"),
            Set.of("CSRF_TRUSTED_ORIGINS", "DJANGO_CSRF_TRUSTED_ORIGINS"),
            Set.of("FORCE_SCRIPT_NAME", "DJANGO_FORCE_SCRIPT_NAME", "SCRIPT_NAME")
    );

    /**
     * Resolves an equivalent value for a requested variable key from existing environment variables.
     *
     * @param targetKey Requested variable key (e.g. "DJANGO_DEBUG")
     * @param existingEnv Environment map already containing known values
     * @return Resolved equivalent value, or null if no alias value exists
     */
    public String resolveEquivalentValue(String targetKey, Map<String, String> existingEnv) {
        if (targetKey == null || existingEnv == null || existingEnv.isEmpty()) {
            return null;
        }

        String upperTarget = targetKey.toUpperCase().trim();

        for (Set<String> group : ALIAS_GROUPS) {
            if (group.contains(upperTarget)) {
                for (String alias : group) {
                    if (existingEnv.containsKey(alias)) {
                        String val = existingEnv.get(alias);
                        if (val != null && !val.isBlank() && !val.equals("\"\"") && !val.equals("''") && !val.contains("placeholder")) {
                            return val.trim();
                        }
                    }
                }
            }
        }

        return null;
    }

    /**
     * Propagates equivalent alias values across all known alias keys in the environment map.
     *
     * @param envMap Environment map to enrich with resolved alias equivalents
     */
    public void propagateAliases(Map<String, String> envMap) {
        if (envMap == null || envMap.isEmpty()) return;

        Map<String, String> additions = new LinkedHashMap<>();

        for (Set<String> group : ALIAS_GROUPS) {
            String knownVal = null;
            for (String key : group) {
                if (envMap.containsKey(key)) {
                    String val = envMap.get(key);
                    if (val != null && !val.isBlank() && !val.equals("\"\"") && !val.equals("''") && !val.contains("placeholder")) {
                        knownVal = val.trim();
                        break;
                    }
                }
            }

            if (knownVal != null) {
                for (String key : group) {
                    String current = envMap.get(key);
                    if (current == null || current.isBlank() || current.equals("\"\"") || current.equals("''") || current.contains("placeholder")) {
                        additions.put(key, knownVal);
                    }
                }
            }
        }

        envMap.putAll(additions);
    }
}
