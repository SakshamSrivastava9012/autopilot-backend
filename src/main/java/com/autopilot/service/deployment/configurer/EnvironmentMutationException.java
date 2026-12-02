package com.autopilot.service.deployment.configurer;

/**
 * Thrown when a frozen environment contract is mutated after
 * {@link FrameworkDeploymentConfigurer} has completed.
 *
 * @since V8.2 — Environment Pipeline Ownership Fix
 */
public class EnvironmentMutationException extends RuntimeException {
    public EnvironmentMutationException(String message) {
        super(message);
    }
}
