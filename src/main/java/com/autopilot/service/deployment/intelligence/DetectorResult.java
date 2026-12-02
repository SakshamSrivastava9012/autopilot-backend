package com.autopilot.service.deployment.intelligence;

import java.util.List;

/**
 * Encapsulates a discovery made by a RepositoryScanner.
 * Enforces provenance tracking and confidence scoring.
 */
public class DetectorResult {
    private String category; // e.g., "CAPABILITY", "FRAMEWORK", "DATABASE", "ASSET_DIR"
    private String key;      // e.g., "REST_API", "SPRING_BOOT", "MONGODB"
    private String value;    // e.g., "true", "3.1.2", "mongodb://..."

    private double confidence; // 0.0 to 1.0
    private String source;     // e.g., "pom.xml" or "application.yml"
    private List<String> evidence; // e.g., ["Found Spring MVC annotations", "Found @RestController"]

    public DetectorResult() {}

    public DetectorResult(String category, String key, String value, double confidence, String source, List<String> evidence) {
        this.category = category;
        this.key = key;
        this.value = value;
        this.confidence = confidence;
        this.source = source;
        this.evidence = evidence;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public List<String> getEvidence() { return evidence; }
    public void setEvidence(List<String> evidence) { this.evidence = evidence; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String category;
        private String key;
        private String value;
        private double confidence;
        private String source;
        private List<String> evidence;

        public Builder category(String category) { this.category = category; return this; }
        public Builder key(String key) { this.key = key; return this; }
        public Builder value(String value) { this.value = value; return this; }
        public Builder confidence(double confidence) { this.confidence = confidence; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder evidence(List<String> evidence) { this.evidence = evidence; return this; }

        public DetectorResult build() {
            return new DetectorResult(category, key, value, confidence, source, evidence);
        }
    }
}
