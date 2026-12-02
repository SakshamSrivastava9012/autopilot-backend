package com.autopilot.service.deployment.v5.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class UniversalConfigurationEngineTest {

    private ConfigurationClassifier classifier;
    private SecretGenerator secretGenerator;
    private UniversalAliasResolver aliasResolver;
    private UniversalConfigurationEngine engine;

    @BeforeEach
    void setUp() {
        classifier = new ConfigurationClassifier();
        secretGenerator = new SecretGenerator();
        aliasResolver = new UniversalAliasResolver();
        engine = new UniversalConfigurationEngine(classifier, secretGenerator, aliasResolver);
    }

    @Test
    void testConfigurationClassifier() {
        assertEquals(SecretClassification.REQUIRED_SECRET, classifier.classify("DJANGO_SECRET_KEY"));
        assertEquals(SecretClassification.REQUIRED_SECRET, classifier.classify("APP_KEY"));
        assertEquals(SecretClassification.REQUIRED_SECRET, classifier.classify("SECRET_KEY_BASE"));
        assertEquals(SecretClassification.REQUIRED_SECRET, classifier.classify("JWT_SECRET"));
        assertEquals(SecretClassification.REQUIRED_SECRET, classifier.classify("SESSION_SECRET"));

        assertEquals(SecretClassification.OPTIONAL, classifier.classify("DEBUG"));
        assertEquals(SecretClassification.OPTIONAL, classifier.classify("LOG_LEVEL"));
        assertEquals(SecretClassification.OPTIONAL, classifier.classify("FEATURE_FLAGS"));

        assertEquals(SecretClassification.GENERATED_DEFAULT, classifier.classify("PORT"));
        assertEquals(SecretClassification.GENERATED_DEFAULT, classifier.classify("SERVER_PORT"));

        assertEquals(SecretClassification.DISCOVERED, classifier.classify("DATABASE_URL"));
        assertEquals(SecretClassification.DISCOVERED, classifier.classify("REDIS_URL"));

        assertEquals(SecretClassification.USER_REQUIRED, classifier.classify("GOOGLE_CLIENT_SECRET"));
        assertEquals(SecretClassification.USER_REQUIRED, classifier.classify("OPENAI_API_KEY"));
        assertEquals(SecretClassification.USER_REQUIRED, classifier.classify("STRIPE_SECRET_KEY"));
    }

    @Test
    void testSecretGeneratorFormats() {
        String appKey = secretGenerator.generateSecret("APP_KEY");
        assertTrue(appKey.startsWith("base64:"), "APP_KEY should generate base64: prefixed secret");

        String masterKey = secretGenerator.generateSecret("RAILS_MASTER_KEY");
        assertEquals(64, masterKey.length(), "MASTER_KEY should generate 64 hex characters");

        String secretKey = secretGenerator.generateSecret("DJANGO_SECRET_KEY");
        assertEquals(50, secretKey.length(), "DJANGO_SECRET_KEY should generate 50 character URL-safe secret");
    }

    @Test
    void testUniversalAliasResolver_EquivalentValueResolution() {
        Map<String, String> input = new HashMap<>();
        input.put("DEBUG", "false");
        input.put("DJANGO_DEBUG", ""); // Application requests DJANGO_DEBUG
        input.put("DATABASE_URL", "postgresql://user:pass@localhost:5432/mydb");
        input.put("SPRING_DATASOURCE_URL", ""); // Application requests SPRING_DATASOURCE_URL

        Map<String, String> result = engine.processAndValidateEnvironment(input);

        assertEquals("false", result.get("DJANGO_DEBUG"), "DJANGO_DEBUG should resolve equivalent value from DEBUG");
        assertEquals("postgresql://user:pass@localhost:5432/mydb", result.get("SPRING_DATASOURCE_URL"), "SPRING_DATASOURCE_URL should resolve equivalent value from DATABASE_URL");
    }

    @Test
    void testProcessAndValidateEnvironment_RequiredSecretGeneration() {
        Map<String, String> input = new HashMap<>();
        input.put("SECRET_KEY", ""); // Empty required secret
        input.put("DEBUG", ""); // Empty optional
        input.put("PORT", ""); // Empty generated default

        Map<String, String> result = engine.processAndValidateEnvironment(input);

        // Required secret must be generated
        assertTrue(result.containsKey("SECRET_KEY"));
        assertNotNull(result.get("SECRET_KEY"));
        assertFalse(result.get("SECRET_KEY").isBlank());

        // Optional empty variable must NOT be injected
        assertFalse(result.containsKey("DEBUG"));

        // Generated default must be set
        assertEquals("8080", result.get("PORT"));
    }

    @Test
    void testProcessAndValidateEnvironment_PreservesExistingValues() {
        Map<String, String> input = new HashMap<>();
        input.put("SECRET_KEY", "custom-user-secret-12345");
        input.put("DEBUG", "true");
        input.put("PORT", "3000");

        Map<String, String> result = engine.processAndValidateEnvironment(input);

        assertEquals("custom-user-secret-12345", result.get("SECRET_KEY"));
        assertEquals("true", result.get("DEBUG"));
        assertEquals("3000", result.get("PORT"));
    }

    @Test
    void testProcessAndValidateEnvironment_UserRequiredMissing_FailsValidation() {
        Map<String, String> input = new HashMap<>();
        input.put("GOOGLE_CLIENT_SECRET", "");
        input.put("OPENAI_API_KEY", "");

        ConfigurationValidationException ex = assertThrows(
                ConfigurationValidationException.class,
                () -> engine.processAndValidateEnvironment(input)
        );

        assertTrue(ex.getMessage().contains("Required user configuration variable(s) missing"));
        assertTrue(ex.getMissingVariables().contains("GOOGLE_CLIENT_SECRET"));
        assertTrue(ex.getMissingVariables().contains("OPENAI_API_KEY"));
    }
}
