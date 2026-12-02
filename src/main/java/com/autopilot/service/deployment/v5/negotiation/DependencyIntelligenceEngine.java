package com.autopilot.service.deployment.v5.negotiation;

import com.autopilot.service.deployment.intelligence.v5.model.DependencyDefinition;
import com.autopilot.service.deployment.intelligence.v5.model.RepositoryModelV5;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Interprets dependency observations from RepositoryModelV5 into structured intelligence.
 * Pure data transformation — no network I/O, no provisioning.
 *
 * @since V5.2
 */
@Service
public class DependencyIntelligenceEngine {

    private final ConfigurationClassifier classifier;

    public DependencyIntelligenceEngine(ConfigurationClassifier classifier) {
        this.classifier = classifier;
    }

    /**
     * Analyze all dependencies from the RepositoryModelV5 and produce classified intelligence.
     * No filesystem access. No provisioning.
     */
    public List<DependencyIntelligence> analyze(RepositoryModelV5 model) {
        System.out.println("🧠 Dependency Intelligence Engine — Analyzing " + model.getDependencies().size() + " dependencies...");

        List<DependencyIntelligence> results = new ArrayList<>();

        for (DependencyDefinition dep : model.getDependencies()) {
            EndpointClassification classification = classifier.classify(dep.getConnectionHint());
            boolean isDev = classifier.isDevelopmentEndpoint(classification);
            boolean isProd = classifier.isProductionEndpoint(classification);

            results.add(DependencyIntelligence.builder()
                    .type(dep.getType())
                    .name(dep.getName())
                    .connectionHint(dep.getConnectionHint())
                    .endpointClassification(classification)
                    .isDevelopmentEndpoint(isDev)
                    .isProductionEndpoint(isProd)
                    .detectedProvider(dep.getDetectedProvider())
                    .detectedVersion(dep.getDetectedVersion())
                    .confidence(dep.getConfidence())
                    .source(dep.getSource())
                    .build());
        }

        return results;
    }

    public static class DependencyIntelligence {
        private final String type;
        private final String name;
        private final String connectionHint;
        private final EndpointClassification endpointClassification;
        private final boolean isDevelopmentEndpoint;
        private final boolean isProductionEndpoint;
        private final String detectedProvider;
        private final String detectedVersion;
        private final double confidence;
        private final String source;

        public DependencyIntelligence(String type, String name, String connectionHint,
                                      EndpointClassification endpointClassification, boolean isDevelopmentEndpoint,
                                      boolean isProductionEndpoint, String detectedProvider, String detectedVersion,
                                      double confidence, String source) {
            this.type = type;
            this.name = name;
            this.connectionHint = connectionHint;
            this.endpointClassification = endpointClassification;
            this.isDevelopmentEndpoint = isDevelopmentEndpoint;
            this.isProductionEndpoint = isProductionEndpoint;
            this.detectedProvider = detectedProvider;
            this.detectedVersion = detectedVersion;
            this.confidence = confidence;
            this.source = source;
        }

        public String getType() { return type; }
        public String getName() { return name; }
        public String getConnectionHint() { return connectionHint; }
        public EndpointClassification getEndpointClassification() { return endpointClassification; }
        public boolean isDevelopmentEndpoint() { return isDevelopmentEndpoint; }
        public boolean isProductionEndpoint() { return isProductionEndpoint; }
        public String getDetectedProvider() { return detectedProvider; }
        public String getDetectedVersion() { return detectedVersion; }
        public double getConfidence() { return confidence; }
        public String getSource() { return source; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String type;
            private String name;
            private String connectionHint;
            private EndpointClassification endpointClassification;
            private boolean isDevelopmentEndpoint;
            private boolean isProductionEndpoint;
            private String detectedProvider;
            private String detectedVersion;
            private double confidence;
            private String source;

            public Builder type(String type) { this.type = type; return this; }
            public Builder name(String name) { this.name = name; return this; }
            public Builder connectionHint(String connectionHint) { this.connectionHint = connectionHint; return this; }
            public Builder endpointClassification(EndpointClassification endpointClassification) { this.endpointClassification = endpointClassification; return this; }
            public Builder isDevelopmentEndpoint(boolean isDevelopmentEndpoint) { this.isDevelopmentEndpoint = isDevelopmentEndpoint; return this; }
            public Builder isProductionEndpoint(boolean isProductionEndpoint) { this.isProductionEndpoint = isProductionEndpoint; return this; }
            public Builder detectedProvider(String detectedProvider) { this.detectedProvider = detectedProvider; return this; }
            public Builder detectedVersion(String detectedVersion) { this.detectedVersion = detectedVersion; return this; }
            public Builder confidence(double confidence) { this.confidence = confidence; return this; }
            public Builder source(String source) { this.source = source; return this; }

            public DependencyIntelligence build() {
                return new DependencyIntelligence(type, name, connectionHint, endpointClassification,
                        isDevelopmentEndpoint, isProductionEndpoint, detectedProvider, detectedVersion, confidence, source);
            }
        }
    }
}
