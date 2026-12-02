package com.autopilot.service.deployment.validation;

public class DeploymentContractViolationException extends RuntimeException {
    private final String className;
    private final String fieldName;

    public DeploymentContractViolationException(String className, String fieldName, String message) {
        super(String.format("Deployment Contract Violation in %s: field '%s' must not be null. Details: %s",
                className, fieldName, message));
        this.className = className;
        this.fieldName = fieldName;
    }

    public String getClassName() {
        return className;
    }

    public String getFieldName() {
        return fieldName;
    }
}
