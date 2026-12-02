package com.autopilot.service.deployment.module;

import java.util.List;

public class VerificationResult {
    private boolean successful;
    private List<String> warnings;
    private List<String> errors;

    public VerificationResult() {}

    public VerificationResult(boolean successful, List<String> warnings, List<String> errors) {
        this.successful = successful;
        this.warnings = warnings;
        this.errors = errors;
    }

    public boolean isSuccessful() { return successful; }
    public void setSuccessful(boolean successful) { this.successful = successful; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }

    public static VerificationResult success() {
        return VerificationResult.builder()
                .successful(true)
                .warnings(List.of())
                .errors(List.of())
                .build();
    }

    public static VerificationResult failure(List<String> errors) {
        return VerificationResult.builder()
                .successful(false)
                .warnings(List.of())
                .errors(errors)
                .build();
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean successful;
        private List<String> warnings;
        private List<String> errors;

        public Builder successful(boolean successful) { this.successful = successful; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder errors(List<String> errors) { this.errors = errors; return this; }

        public VerificationResult build() {
            return new VerificationResult(successful, warnings, errors);
        }
    }
}
