package com.autopilot.analyzer.runtime;

import java.util.Set;

public class HealthContract {
    private String serviceId;
    private String checkPath;
    private Set<Integer> expectedStatusCodes;
    private Set<String> expectedMimeTypes;

    public HealthContract() {}

    public HealthContract(String serviceId, String checkPath, Set<Integer> expectedStatusCodes, Set<String> expectedMimeTypes) {
        this.serviceId = serviceId;
        this.checkPath = checkPath;
        this.expectedStatusCodes = expectedStatusCodes;
        this.expectedMimeTypes = expectedMimeTypes;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getCheckPath() { return checkPath; }
    public void setCheckPath(String checkPath) { this.checkPath = checkPath; }

    public Set<Integer> getExpectedStatusCodes() { return expectedStatusCodes; }
    public void setExpectedStatusCodes(Set<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; }

    public Set<String> getExpectedMimeTypes() { return expectedMimeTypes; }
    public void setExpectedMimeTypes(Set<String> expectedMimeTypes) { this.expectedMimeTypes = expectedMimeTypes; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private String checkPath;
        private Set<Integer> expectedStatusCodes;
        private Set<String> expectedMimeTypes;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder checkPath(String checkPath) { this.checkPath = checkPath; return this; }
        public Builder expectedStatusCodes(Set<Integer> expectedStatusCodes) { this.expectedStatusCodes = expectedStatusCodes; return this; }
        public Builder expectedMimeTypes(Set<String> expectedMimeTypes) { this.expectedMimeTypes = expectedMimeTypes; return this; }

        public HealthContract build() {
            return new HealthContract(serviceId, checkPath, expectedStatusCodes, expectedMimeTypes);
        }
    }
}
