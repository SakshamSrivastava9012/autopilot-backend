package com.autopilot.service.deployment.configurer;

public class DeploymentInvariantViolationException extends RuntimeException {
    public DeploymentInvariantViolationException(String message) {
        super(message);
    }
}
