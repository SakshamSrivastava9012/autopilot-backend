package com.autopilot.graph;

import java.util.Collections;
import java.util.List;

/**
 * Report containing validation result, errors, and warnings for a RepositoryGraph.
 */
public class GraphValidationReport {
    private final boolean valid;
    private final List<GraphValidationError> errors;
    private final List<String> warnings;

    public GraphValidationReport(boolean valid, List<GraphValidationError> errors, List<String> warnings) {
        this.valid = valid;
        this.errors = errors;
        this.warnings = warnings;
    }

    public boolean isValid() { return valid; }

    public List<GraphValidationError> getErrors() {
        return errors != null ? Collections.unmodifiableList(errors) : Collections.emptyList();
    }

    public List<String> getWarnings() {
        return warnings != null ? Collections.unmodifiableList(warnings) : Collections.emptyList();
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean valid;
        private List<GraphValidationError> errors;
        private List<String> warnings;

        public Builder valid(boolean valid) { this.valid = valid; return this; }
        public Builder errors(List<GraphValidationError> errors) { this.errors = errors; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }

        public GraphValidationReport build() {
            return new GraphValidationReport(valid, errors, warnings);
        }
    }
}
