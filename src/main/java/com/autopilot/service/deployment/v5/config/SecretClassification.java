package com.autopilot.service.deployment.v5.config;

/**
 * Universal classification model for configuration items.
 * Framework-independent classification categories.
 *
 * @since V5.10
 */
public enum SecretClassification {
    /**
     * Internal framework or application secrets required for signing, encryption, sessions, CSRF, JWT.
     * Examples: DJANGO_SECRET_KEY, APP_KEY, SECRET_KEY_BASE, JWT_SECRET, SESSION_SECRET.
     * Action if missing: Automatically generate a cryptographically secure secret.
     */
    REQUIRED_SECRET,

    /**
     * Optional settings tuning logging, caching, debug mode, feature flags.
     * Examples: DEBUG, LOG_LEVEL, CACHE_SIZE, FEATURE_FLAGS.
     * Action if missing: Do NOT inject empty string; omit key entirely.
     */
    OPTIONAL,

    /**
     * Computed platform defaults.
     * Examples: PORT, SERVER_PORT, HOST.
     * Action if missing: Compute default value and inject.
     */
    GENERATED_DEFAULT,

    /**
     * Obtained from repository analysis or infrastructure provisioning.
     * Examples: DATABASE_URL, REDIS_URL, MYSQL_URL, POSTGRES_URL.
     * Action if missing: Inject if provisioned by infrastructure, otherwise omit if missing.
     */
    DISCOVERED,

    /**
     * External third-party credentials that the user must explicitly supply.
     * Examples: GOOGLE_CLIENT_SECRET, OPENAI_API_KEY, AWS_ACCESS_KEY, AZURE_CLIENT_SECRET, STRIPE_SECRET_KEY.
     * Action if missing: Deployment fails with clear validation message.
     */
    USER_REQUIRED
}
