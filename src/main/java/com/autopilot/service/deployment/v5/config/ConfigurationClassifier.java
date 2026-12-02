package com.autopilot.service.deployment.v5.config;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Universal, framework-independent configuration classifier.
 * Categorizes configuration items using universal naming conventions and patterns.
 * NO framework-specific logic (e.g. no "if framework == DJANGO").
 *
 * @since V5.10
 */
@Component("universalConfigurationClassifier")
public class ConfigurationClassifier {

    /** 1. USER_REQUIRED: External 3rd-party vendor keys that must be supplied by the user */
    private static final Pattern USER_REQUIRED_PATTERN = Pattern.compile(
            "(?i).*(google|openai|stripe|aws_access|aws_secret|azure|github|twilio|sendgrid|slack|facebook|" +
            "twitter|algolia|sentry|datadog|segment|intercom|firebase|auth0|okta|mailgun|smtp|mailchimp|" +
            "braintree|postmark|launchdarkly|newrelic|vendor|third_party).*"
    );

    /** 2. REQUIRED_SECRET: Internal runtime/framework secrets for signing, encryption, session, CSRF, JWT */
    private static final Pattern REQUIRED_SECRET_PATTERN = Pattern.compile(
            "(?i).*(secret|passwd|password|jwt[_-]?secret|session[_-]?secret|cookie[_-]?secret|" +
            "csrf[_-]?secret|signing[_-]?key|encryption[_-]?key|app[_-]?key|secret[_-]?key|" +
            "master[_-]?key|private[_-]?key|hash[_-]?salt|security[_-]?key|auth[_-]?secret|token[_-]?secret).*"
    );

    /** 3. GENERATED_DEFAULT: Platform-computed network/server defaults */
    private static final Pattern GENERATED_DEFAULT_PATTERN = Pattern.compile(
            "(?i)^(port|server_port|app_port|http_port|host|server_host|bind_address|listen_port)$"
    );

    /** 4. DISCOVERED: Database, cache, or infrastructure URL and connection settings */
    private static final Pattern DISCOVERED_PATTERN = Pattern.compile(
            "(?i).*(database_url|db_url|redis_url|mysql_url|postgres_url|pg_url|mongo_url|mongodb_uri|" +
            "sqlite_url|datasource_url|db_host|db_port|db_name|db_user|db_password|spring_datasource|cache_url).*"
    );

    /** 5. OPTIONAL: Optional tuning parameters, log levels, feature flags, debug mode */
    private static final Pattern OPTIONAL_PATTERN = Pattern.compile(
            "(?i).*(debug|log_level|log_style|cache_size|feature_flags|verbose|workers|timeout|" +
            "metrics_enabled|env_name|node_env|pythonenv|app_env|rack_env).*"
    );

    /**
     * Classifies a configuration key into a SecretClassification category.
     *
     * @param key Environment variable key name
     * @return Classified category
     */
    public SecretClassification classify(String key) {
        if (key == null || key.isBlank()) {
            return SecretClassification.OPTIONAL;
        }

        String normalizedKey = key.trim();

        // 1. GENERATED_DEFAULT (highest priority for network binds)
        if (GENERATED_DEFAULT_PATTERN.matcher(normalizedKey).matches()) {
            return SecretClassification.GENERATED_DEFAULT;
        }

        // 2. DISCOVERED (infrastructure connection strings)
        if (DISCOVERED_PATTERN.matcher(normalizedKey).matches()) {
            return SecretClassification.DISCOVERED;
        }

        // 3. USER_REQUIRED (external vendor API keys and client secrets)
        if (USER_REQUIRED_PATTERN.matcher(normalizedKey).matches()) {
            return SecretClassification.USER_REQUIRED;
        }

        // 4. REQUIRED_SECRET (internal application secrets, keys, and tokens)
        if (REQUIRED_SECRET_PATTERN.matcher(normalizedKey).matches()) {
            return SecretClassification.REQUIRED_SECRET;
        }

        // 5. OPTIONAL (explicit optional patterns)
        if (OPTIONAL_PATTERN.matcher(normalizedKey).matches()) {
            return SecretClassification.OPTIONAL;
        }

        // Fallback for unknown variables without values
        return SecretClassification.OPTIONAL;
    }
}
