package com.autopilot.service.deployment.runtime.dependency;

public class DependencyReports {

    public static class DependencyReport {
        private String dependencyType;
        private String state;
        private String provider;

        public DependencyReport() {}
        public DependencyReport(String dependencyType, String state, String provider) {
            this.dependencyType = dependencyType;
            this.state = state;
            this.provider = provider;
        }

        public String getDependencyType() { return dependencyType; }
        public void setDependencyType(String dependencyType) { this.dependencyType = dependencyType; }
        public String getState() { return state; }
        public void setState(String state) { this.state = state; }
        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyType;
            private String state;
            private String provider;
            public Builder dependencyType(String dependencyType) { this.dependencyType = dependencyType; return this; }
            public Builder state(String state) { this.state = state; return this; }
            public Builder provider(String provider) { this.provider = provider; return this; }
            public DependencyReport build() { return new DependencyReport(dependencyType, state, provider); }
        }
    }

    public static class ProvisioningReport {
        private String dependencyName;
        private boolean success;
        private String message;
        private String provisionedProvider;

        public ProvisioningReport() {}
        public ProvisioningReport(String dependencyName, boolean success, String message, String provisionedProvider) {
            this.dependencyName = dependencyName;
            this.success = success;
            this.message = message;
            this.provisionedProvider = provisionedProvider;
        }

        public String getDependencyName() { return dependencyName; }
        public void setDependencyName(String dependencyName) { this.dependencyName = dependencyName; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getProvisionedProvider() { return provisionedProvider; }
        public void setProvisionedProvider(String provisionedProvider) { this.provisionedProvider = provisionedProvider; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyName;
            private boolean success;
            private String message;
            private String provisionedProvider;
            public Builder dependencyName(String dependencyName) { this.dependencyName = dependencyName; return this; }
            public Builder success(boolean success) { this.success = success; return this; }
            public Builder message(String message) { this.message = message; return this; }
            public Builder provisionedProvider(String provisionedProvider) { this.provisionedProvider = provisionedProvider; return this; }
            public ProvisioningReport build() { return new ProvisioningReport(dependencyName, success, message, provisionedProvider); }
        }
    }

    public static class ValidationReport {
        private String dependencyName;
        private boolean dnsValid;
        private boolean tcpValid;
        private boolean authValid;
        private boolean isReady;

        public ValidationReport() {}
        public ValidationReport(String dependencyName, boolean dnsValid, boolean tcpValid, boolean authValid, boolean isReady) {
            this.dependencyName = dependencyName;
            this.dnsValid = dnsValid;
            this.tcpValid = tcpValid;
            this.authValid = authValid;
            this.isReady = isReady;
        }

        public String getDependencyName() { return dependencyName; }
        public void setDependencyName(String dependencyName) { this.dependencyName = dependencyName; }
        public boolean isDnsValid() { return dnsValid; }
        public void setDnsValid(boolean dnsValid) { this.dnsValid = dnsValid; }
        public boolean isTcpValid() { return tcpValid; }
        public void setTcpValid(boolean tcpValid) { this.tcpValid = tcpValid; }
        public boolean isAuthValid() { return authValid; }
        public void setAuthValid(boolean authValid) { this.authValid = authValid; }
        public boolean isReady() { return isReady; }
        public void setReady(boolean isReady) { this.isReady = isReady; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyName;
            private boolean dnsValid;
            private boolean tcpValid;
            private boolean authValid;
            private boolean isReady;
            public Builder dependencyName(String dependencyName) { this.dependencyName = dependencyName; return this; }
            public Builder dnsValid(boolean dnsValid) { this.dnsValid = dnsValid; return this; }
            public Builder tcpValid(boolean tcpValid) { this.tcpValid = tcpValid; return this; }
            public Builder authValid(boolean authValid) { this.authValid = authValid; return this; }
            public Builder isReady(boolean isReady) { this.isReady = isReady; return this; }
            public ValidationReport build() { return new ValidationReport(dependencyName, dnsValid, tcpValid, authValid, isReady); }
        }
    }

    public static class NegotiationReport {
        private String dependencyName;
        private String detectedProvider;
        private String negotiatedProvider;
        private String reason;

        public NegotiationReport() {}
        public NegotiationReport(String dependencyName, String detectedProvider, String negotiatedProvider, String reason) {
            this.dependencyName = dependencyName;
            this.detectedProvider = detectedProvider;
            this.negotiatedProvider = negotiatedProvider;
            this.reason = reason;
        }

        public String getDependencyName() { return dependencyName; }
        public void setDependencyName(String dependencyName) { this.dependencyName = dependencyName; }
        public String getDetectedProvider() { return detectedProvider; }
        public void setDetectedProvider(String detectedProvider) { this.detectedProvider = detectedProvider; }
        public String getNegotiatedProvider() { return negotiatedProvider; }
        public void setNegotiatedProvider(String negotiatedProvider) { this.negotiatedProvider = negotiatedProvider; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyName;
            private String detectedProvider;
            private String negotiatedProvider;
            private String reason;
            public Builder dependencyName(String dependencyName) { this.dependencyName = dependencyName; return this; }
            public Builder detectedProvider(String detectedProvider) { this.detectedProvider = detectedProvider; return this; }
            public Builder negotiatedProvider(String negotiatedProvider) { this.negotiatedProvider = negotiatedProvider; return this; }
            public Builder reason(String reason) { this.reason = reason; return this; }
            public NegotiationReport build() { return new NegotiationReport(dependencyName, detectedProvider, negotiatedProvider, reason); }
        }
    }

    public static class FallbackReport {
        private String dependencyName;
        private boolean fallbackTriggered;
        private String originalProvider;
        private String fallbackProvider;
        private String fallbackReason;

        public FallbackReport() {}
        public FallbackReport(String dependencyName, boolean fallbackTriggered, String originalProvider, String fallbackProvider, String fallbackReason) {
            this.dependencyName = dependencyName;
            this.fallbackTriggered = fallbackTriggered;
            this.originalProvider = originalProvider;
            this.fallbackProvider = fallbackProvider;
            this.fallbackReason = fallbackReason;
        }

        public String getDependencyName() { return dependencyName; }
        public void setDependencyName(String dependencyName) { this.dependencyName = dependencyName; }
        public boolean isFallbackTriggered() { return fallbackTriggered; }
        public void setFallbackTriggered(boolean fallbackTriggered) { this.fallbackTriggered = fallbackTriggered; }
        public String getOriginalProvider() { return originalProvider; }
        public void setOriginalProvider(String originalProvider) { this.originalProvider = originalProvider; }
        public String getFallbackProvider() { return fallbackProvider; }
        public void setFallbackProvider(String fallbackProvider) { this.fallbackProvider = fallbackProvider; }
        public String getFallbackReason() { return fallbackReason; }
        public void setFallbackReason(String fallbackReason) { this.fallbackReason = fallbackReason; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyName;
            private boolean fallbackTriggered;
            private String originalProvider;
            private String fallbackProvider;
            private String fallbackReason;
            public Builder dependencyName(String dependencyName) { this.dependencyName = dependencyName; return this; }
            public Builder fallbackTriggered(boolean fallbackTriggered) { this.fallbackTriggered = fallbackTriggered; return this; }
            public Builder originalProvider(String originalProvider) { this.originalProvider = originalProvider; return this; }
            public Builder fallbackProvider(String fallbackProvider) { this.fallbackProvider = fallbackProvider; return this; }
            public Builder fallbackReason(String fallbackReason) { this.fallbackReason = fallbackReason; return this; }
            public FallbackReport build() { return new FallbackReport(dependencyName, fallbackTriggered, originalProvider, fallbackProvider, fallbackReason); }
        }
    }

    public static class CredentialValidationReport {
        private String failureType; // e.g. DATABASE_AUTHENTICATION_FAILED, DATABASE_NOT_FOUND, etc.
        private String expectedCredentials; // Redacted or description
        private String actualNegotiatedCredentialsRedacted;
        private String provider;
        private String validationStep;
        private String rootCause;
        private String suggestedFix;
        private boolean success;

        public CredentialValidationReport() {}
        public CredentialValidationReport(String failureType, String expectedCredentials, String actualNegotiatedCredentialsRedacted,
                                        String provider, String validationStep, String rootCause, String suggestedFix, boolean success) {
            this.failureType = failureType;
            this.expectedCredentials = expectedCredentials;
            this.actualNegotiatedCredentialsRedacted = actualNegotiatedCredentialsRedacted;
            this.provider = provider;
            this.validationStep = validationStep;
            this.rootCause = rootCause;
            this.suggestedFix = suggestedFix;
            this.success = success;
        }

        public String getFailureType() { return failureType; }
        public void setFailureType(String failureType) { this.failureType = failureType; }

        public String getExpectedCredentials() { return expectedCredentials; }
        public void setExpectedCredentials(String expectedCredentials) { this.expectedCredentials = expectedCredentials; }

        public String getActualNegotiatedCredentialsRedacted() { return actualNegotiatedCredentialsRedacted; }
        public void setActualNegotiatedCredentialsRedacted(String actualNegotiatedCredentialsRedacted) { this.actualNegotiatedCredentialsRedacted = actualNegotiatedCredentialsRedacted; }

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }

        public String getValidationStep() { return validationStep; }
        public void setValidationStep(String validationStep) { this.validationStep = validationStep; }

        public String getRootCause() { return rootCause; }
        public void setRootCause(String rootCause) { this.rootCause = rootCause; }

        public String getSuggestedFix() { return suggestedFix; }
        public void setSuggestedFix(String suggestedFix) { this.suggestedFix = suggestedFix; }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String failureType;
            private String expectedCredentials;
            private String actualNegotiatedCredentialsRedacted;
            private String provider;
            private String validationStep;
            private String rootCause;
            private String suggestedFix;
            private boolean success;

            public Builder failureType(String failureType) { this.failureType = failureType; return this; }
            public Builder expectedCredentials(String expectedCredentials) { this.expectedCredentials = expectedCredentials; return this; }
            public Builder actualNegotiatedCredentialsRedacted(String actualNegotiatedCredentialsRedacted) { this.actualNegotiatedCredentialsRedacted = actualNegotiatedCredentialsRedacted; return this; }
            public Builder provider(String provider) { this.provider = provider; return this; }
            public Builder validationStep(String validationStep) { this.validationStep = validationStep; return this; }
            public Builder rootCause(String rootCause) { this.rootCause = rootCause; return this; }
            public Builder suggestedFix(String suggestedFix) { this.suggestedFix = suggestedFix; return this; }
            public Builder success(boolean success) { this.success = success; return this; }

            public CredentialValidationReport build() {
                return new CredentialValidationReport(failureType, expectedCredentials, actualNegotiatedCredentialsRedacted,
                        provider, validationStep, rootCause, suggestedFix, success);
            }
        }
    }
}
