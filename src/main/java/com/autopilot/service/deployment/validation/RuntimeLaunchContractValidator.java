package com.autopilot.service.deployment.validation;

public class RuntimeLaunchContractValidator {

    public static void validate(
            String buildRuntime,
            String imageRuntime,
            String deploymentRuntime,
            String attemptedCommand
    ) {
        if (imageRuntime == null || imageRuntime.isBlank()) {
            throw new RuntimeLaunchContractViolationException(
                    buildRuntime,
                    imageRuntime,
                    attemptedCommand,
                    "ImageRuntime (OCI) must not be null/blank"
            );
        }
        if (deploymentRuntime == null || deploymentRuntime.isBlank()) {
            throw new RuntimeLaunchContractViolationException(
                    buildRuntime,
                    imageRuntime,
                    attemptedCommand,
                    "DeploymentRuntime must not be null/blank"
            );
        }
        // Compare DeploymentRuntime with ImageRuntime, not BuildRuntime with ImageRuntime
        if (!deploymentRuntime.equals(imageRuntime)) {
            throw new RuntimeLaunchContractViolationException(
                    buildRuntime,
                    imageRuntime,
                    attemptedCommand,
                    "DeploymentRuntime and ImageRuntime mismatch: Attempted to run " + deploymentRuntime + " on " + imageRuntime + " image."
            );
        }
    }
}
