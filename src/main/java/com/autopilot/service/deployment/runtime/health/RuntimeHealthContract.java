package com.autopilot.service.deployment.runtime.health;

import java.util.List;

public class RuntimeHealthContract {
    private String startupStrategy; // e.g., PROCESS_ALIVE
    private String readinessStrategy; // e.g., PORT_BOUND, HTTP_200
    private String livenessStrategy; // e.g., PROCESS_ALIVE, DOCKER_HEALTHCHECK
    private String healthStrategy; // e.g., ACTUATOR, CUSTOM_HTTP

    private long startupTimeoutMs;
    private long readinessTimeoutMs;
    private int maxRetries;

    private List<Integer> expectedStatusCodes;

    private boolean expectsAuthentication; // e.g., JWT, Basic
    private boolean expectsOAuthRedirects; // Tolerates 302/303 to login
    private boolean requiresDatabase;
    private boolean requiresExternalDependencies; // Redis, S3, etc.

    public RuntimeHealthContract() {}

    public RuntimeHealthContract(String startupStrategy, String readinessStrategy, String livenessStrategy,
                                 String healthStrategy, long startupTimeoutMs, long readinessTimeoutMs,
                                 int maxRetries, List<Integer> expectedStatusCodes, boolean expectsAuthentication,
                                 boolean expectsOAuthRedirects, boolean requiresDatabase,
                                 boolean requiresExternalDependencies) {
        this.startupStrategy = startupStrategy;
        this.readinessStrategy = readinessStrategy;
        this.livenessStrategy = livenessStrategy;
        this.healthStrategy = healthStrategy;
        this.startupTimeoutMs = startupTimeoutMs;
        this.readinessTimeoutMs = readinessTimeoutMs;
        this.maxRetries = maxRetries;
        this.expectedStatusCodes = expectedStatusCodes;
        this.expectsAuthentication = expectsAuthentication;
        this.expectsOAuthRedirects = expectsOAuthRedirects;
        this.requiresDatabase = requiresDatabase;
        this.requiresExternalDependencies = requiresExternalDependencies;
    }

    public String getStartupStrategy() { return startupStrategy; }
    public void setStartupStrategy(String startupStrategy) { this.startupStrategy = startupStrategy; }

    public String getReadinessStrategy() { return readinessStrategy; }
    public void setReadinessStrategy(String readinessStrategy) { this.readinessStrategy = readinessStrategy; }

    public String getLivenessStrategy() { return livenessStrategy; }
    public void setLivenessStrategy(String livenessStrategy) { this.livenessStrategy = livenessStrategy; }

    public String getHealthStrategy() { return healthStrategy; }
    public void setHealthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; }

    public long getStartupTimeoutMs() { return startupTimeoutMs; }
    public void setStartupTimeoutMs(long startupTimeoutMs) { this.startupTimeoutMs = startupTimeoutMs; }

    public long getReadinessTimeoutMs() { return readinessTimeoutMs; }
    public void setReadinessTimeoutMs(long readinessTimeoutMs) { this.readinessTimeoutMs = readinessTimeoutMs; }

    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }

    public List<Integer> getExpectedStatusCodes() { return expectedStatusCodes; }
    public void setExpectedStatusCodes(List<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; }

    public boolean isExpectsAuthentication() { return expectsAuthentication; }
    public void setExpectsAuthentication(boolean expectsAuthentication) { this.expectsAuthentication = expectsAuthentication; }

    public boolean isExpectsOAuthRedirects() { return expectsOAuthRedirects; }
    public void setExpectsOAuthRedirects(boolean expectsOAuthRedirects) { this.expectsOAuthRedirects = expectsOAuthRedirects; }

    public boolean isRequiresDatabase() { return requiresDatabase; }
    public void setRequiresDatabase(boolean requiresDatabase) { this.requiresDatabase = requiresDatabase; }

    public boolean isRequiresExternalDependencies() { return requiresExternalDependencies; }
    public void setRequiresExternalDependencies(boolean requiresExternalDependencies) { this.requiresExternalDependencies = requiresExternalDependencies; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String startupStrategy;
        private String readinessStrategy;
        private String livenessStrategy;
        private String healthStrategy;
        private long startupTimeoutMs;
        private long readinessTimeoutMs;
        private int maxRetries;
        private List<Integer> expectedStatusCodes;
        private boolean expectsAuthentication;
        private boolean expectsOAuthRedirects;
        private boolean requiresDatabase;
        private boolean requiresExternalDependencies;

        public Builder startupStrategy(String startupStrategy) { this.startupStrategy = startupStrategy; return this; }
        public Builder readinessStrategy(String readinessStrategy) { this.readinessStrategy = readinessStrategy; return this; }
        public Builder livenessStrategy(String livenessStrategy) { this.livenessStrategy = livenessStrategy; return this; }
        public Builder healthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; return this; }
        public Builder startupTimeoutMs(long startupTimeoutMs) { this.startupTimeoutMs = startupTimeoutMs; return this; }
        public Builder readinessTimeoutMs(long readinessTimeoutMs) { this.readinessTimeoutMs = readinessTimeoutMs; return this; }
        public Builder maxRetries(int maxRetries) { this.maxRetries = maxRetries; return this; }
        public Builder expectedStatusCodes(List<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; return this; }
        public Builder expectsAuthentication(boolean expectsAuthentication) { this.expectsAuthentication = expectsAuthentication; return this; }
        public Builder expectsOAuthRedirects(boolean expectsOAuthRedirects) { this.expectsOAuthRedirects = expectsOAuthRedirects; return this; }
        public Builder requiresDatabase(boolean requiresDatabase) { this.requiresDatabase = requiresDatabase; return this; }
        public Builder requiresExternalDependencies(boolean requiresExternalDependencies) { this.requiresExternalDependencies = requiresExternalDependencies; return this; }

        public RuntimeHealthContract build() {
            return new RuntimeHealthContract(startupStrategy, readinessStrategy, livenessStrategy, healthStrategy,
                    startupTimeoutMs, readinessTimeoutMs, maxRetries, expectedStatusCodes, expectsAuthentication,
                    expectsOAuthRedirects, requiresDatabase, requiresExternalDependencies);
        }
    }
}
