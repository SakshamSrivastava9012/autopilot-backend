package com.autopilot.service.deployment.intelligence.v5.detector;

import java.util.List;
import java.util.Map;

/**
 * The standardized output of every V5 detector.
 * Every discovery must include evidence and confidence — nothing is inferred without proof.
 *
 * @since V5
 */
public class DetectorResultV5 {
    private String detectorName;
    private String category;         // LANGUAGE, FRAMEWORK, CAPABILITY, DEPENDENCY, ASSET, ROUTE, SECRET, ENV, SERVICE
    private String key;              // e.g. "REST_API", "SPRING_BOOT", "PostgreSQL"
    private String value;            // e.g. "3.3.5", "/actuator/health", "true"
    private double confidence;       // 0.0 to 1.0
    private String provenance;       // e.g. "pom.xml:42"
    private List<String> evidence;   // e.g. ["Found spring-boot-starter-web", "@RestController"]
    private Map<String, String> metadata;

    public DetectorResultV5() {}

    public DetectorResultV5(String detectorName, String category, String key, String value,
                            double confidence, String provenance, List<String> evidence,
                            Map<String, String> metadata) {
        this.detectorName = detectorName;
        this.category = category;
        this.key = key;
        this.value = value;
        this.confidence = confidence;
        this.provenance = provenance;
        this.evidence = evidence;
        this.metadata = metadata;
    }

    public String getDetectorName() { return detectorName; }
    public void setDetectorName(String detectorName) { this.detectorName = detectorName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getProvenance() { return provenance; }
    public void setProvenance(String provenance) { this.provenance = provenance; }

    public List<String> getEvidence() { return evidence; }
    public void setEvidence(List<String> evidence) { this.evidence = evidence; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String detectorName;
        private String category;
        private String key;
        private String value;
        private double confidence;
        private String provenance;
        private List<String> evidence;
        private Map<String, String> metadata;

        public Builder detectorName(String detectorName) { this.detectorName = detectorName; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder key(String key) { this.key = key; return this; }
        public Builder value(String value) { this.value = value; return this; }
        public Builder confidence(double confidence) { this.confidence = confidence; return this; }
        public Builder provenance(String provenance) { this.provenance = provenance; return this; }
        public Builder evidence(List<String> evidence) { this.evidence = evidence; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        public DetectorResultV5 build() {
            return new DetectorResultV5(detectorName, category, key, value, confidence, provenance, evidence, metadata);
        }
    }
}
