package com.autopilot.service.deployment.intelligence.v5.model;

import java.util.List;

/**
 * Describes a detected runtime dependency (database, cache, queue, search, storage).
 * Detection only — never provisions or connects.
 *
 * @since V5
 */
public class DependencyDefinition {
    private String type;             // PostgreSQL, MongoDB, Redis, Kafka, etc.
    private String name;             // Identifier (e.g. "primary-db", "session-cache")
    private boolean required;
    private String detectedVersion;
    private String detectedProvider; // e.g. "mongo_atlas", "aws_rds", "docker", "local"
    private String connectionHint;   // e.g. "${MONGO_URI}" — a reference, never a real credential
    private String source;           // Where this was detected (e.g. "application.yml:14")
    private List<String> evidence;
    private double confidence;

    public DependencyDefinition() {}

    public DependencyDefinition(String type, String name, boolean required, String detectedVersion,
                                String detectedProvider, String connectionHint, String source,
                                List<String> evidence, double confidence) {
        this.type = type;
        this.name = name;
        this.required = required;
        this.detectedVersion = detectedVersion;
        this.detectedProvider = detectedProvider;
        this.connectionHint = connectionHint;
        this.source = source;
        this.evidence = evidence;
        this.confidence = confidence;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }

    public String getDetectedVersion() { return detectedVersion; }
    public void setDetectedVersion(String detectedVersion) { this.detectedVersion = detectedVersion; }

    public String getDetectedProvider() { return detectedProvider; }
    public void setDetectedProvider(String detectedProvider) { this.detectedProvider = detectedProvider; }

    public String getConnectionHint() { return connectionHint; }
    public void setConnectionHint(String connectionHint) { this.connectionHint = connectionHint; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public List<String> getEvidence() { return evidence; }
    public void setEvidence(List<String> evidence) { this.evidence = evidence; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String type;
        private String name;
        private boolean required;
        private String detectedVersion;
        private String detectedProvider;
        private String connectionHint;
        private String source;
        private List<String> evidence;
        private double confidence;

        public Builder type(String type) { this.type = type; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder required(boolean required) { this.required = required; return this; }
        public Builder detectedVersion(String detectedVersion) { this.detectedVersion = detectedVersion; return this; }
        public Builder detectedProvider(String detectedProvider) { this.detectedProvider = detectedProvider; return this; }
        public Builder connectionHint(String connectionHint) { this.connectionHint = connectionHint; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder evidence(List<String> evidence) { this.evidence = evidence; return this; }
        public Builder confidence(double confidence) { this.confidence = confidence; return this; }

        public DependencyDefinition build() {
            return new DependencyDefinition(type, name, required, detectedVersion, detectedProvider, connectionHint, source, evidence, confidence);
        }
    }
}
