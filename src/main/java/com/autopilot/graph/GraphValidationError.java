package com.autopilot.graph;

/**
 * Detailed error reported during graph validation.
 */
public class GraphValidationError {
    private final String errorCode;
    private final String serviceId;
    private final String message;

    public GraphValidationError(String errorCode, String serviceId, String message) {
        this.errorCode = errorCode;
        this.serviceId = serviceId;
        this.message = message;
    }

    public String getErrorCode() { return errorCode; }
    public String getServiceId() { return serviceId; }
    public String getMessage() { return message; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String errorCode;
        private String serviceId;
        private String message;

        public Builder errorCode(String errorCode) { this.errorCode = errorCode; return this; }
        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder message(String message) { this.message = message; return this; }

        public GraphValidationError build() {
            return new GraphValidationError(errorCode, serviceId, message);
        }
    }
}
