package com.autopilot.service.deployment.v5.negotiation;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contract describing exactly which configuration variables an application expects
 * and in which style they should be injected.
 *
 * @since V5.2 — ADR-005
 */
public class ConfigurationContractV5 {
    private String frameworkStyle;              // SPRING_DATASOURCE, DATABASE_URL, DB_HOST, MONGO_URI, etc.
    private String environmentModel;            // e.g. "Spring Boot", "Node.js .env", "Django settings"

    private Map<String, String> variables;      // The exact key-value pairs to inject
    private Set<String> removedVariables;       // Variables explicitly excluded (conflict resolution)
    private Set<String> generatedVariables;     // Variables Deployrix will generate (e.g. DB_NAME for new DBs)

    private List<String> warnings;
    private int confidence;                     // 0–100

    public ConfigurationContractV5() {}

    public ConfigurationContractV5(String frameworkStyle, String environmentModel, Map<String, String> variables,
                                   Set<String> removedVariables, Set<String> generatedVariables,
                                   List<String> warnings, int confidence) {
        this.frameworkStyle = frameworkStyle;
        this.environmentModel = environmentModel;
        this.variables = variables;
        this.removedVariables = removedVariables;
        this.generatedVariables = generatedVariables;
        this.warnings = warnings;
        this.confidence = confidence;
    }

    public String getFrameworkStyle() { return frameworkStyle; }
    public void setFrameworkStyle(String frameworkStyle) { this.frameworkStyle = frameworkStyle; }

    public String getEnvironmentModel() { return environmentModel; }
    public void setEnvironmentModel(String environmentModel) { this.environmentModel = environmentModel; }

    public Map<String, String> getVariables() { return variables; }
    public void setVariables(Map<String, String> variables) { this.variables = variables; }

    public Set<String> getRemovedVariables() { return removedVariables; }
    public void setRemovedVariables(Set<String> removedVariables) { this.removedVariables = removedVariables; }

    public Set<String> getGeneratedVariables() { return generatedVariables; }
    public void setGeneratedVariables(Set<String> generatedVariables) { this.generatedVariables = generatedVariables; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public int getConfidence() { return confidence; }
    public void setConfidence(int confidence) { this.confidence = confidence; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String frameworkStyle;
        private String environmentModel;
        private Map<String, String> variables;
        private Set<String> removedVariables;
        private Set<String> generatedVariables;
        private List<String> warnings;
        private int confidence;

        public Builder frameworkStyle(String frameworkStyle) { this.frameworkStyle = frameworkStyle; return this; }
        public Builder environmentModel(String environmentModel) { this.environmentModel = environmentModel; return this; }
        public Builder variables(Map<String, String> variables) { this.variables = variables; return this; }
        public Builder removedVariables(Set<String> removedVariables) { this.removedVariables = removedVariables; return this; }
        public Builder generatedVariables(Set<String> generatedVariables) { this.generatedVariables = generatedVariables; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder confidence(int confidence) { this.confidence = confidence; return this; }

        public ConfigurationContractV5 build() {
            return new ConfigurationContractV5(frameworkStyle, environmentModel, variables, removedVariables, generatedVariables, warnings, confidence);
        }
    }
}
