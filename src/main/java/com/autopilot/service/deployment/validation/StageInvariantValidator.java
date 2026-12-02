package com.autopilot.service.deployment.validation;

import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.RouteDescriptor;
import com.autopilot.dto.ServiceDescriptor;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;

import java.util.Collection;
import java.util.Map;

public class StageInvariantValidator {

    public static void validate(String stageName, Object... objectsToValidate) {
        if (objectsToValidate == null) {
            throw new DeploymentContractViolationException("StageInvariantValidator", "args", "objectsToValidate cannot be null");
        }
        for (Object obj : objectsToValidate) {
            if (obj == null) {
                throw new DeploymentContractViolationException("StageInvariantValidator", "object", "Required stage object is null in " + stageName);
            }
            validateInvariants(obj, stageName);
        }
    }

    private static void validateInvariants(Object obj, String stageName) {
        if (obj instanceof Collection<?>) {
            Collection<?> col = (Collection<?>) obj;
            for (Object item : col) {
                if (item == null) {
                    throw new DeploymentContractViolationException(obj.getClass().getSimpleName(), "element", "Collection must not contain null elements in " + stageName);
                }
                validateInvariants(item, stageName);
            }
        } else if (obj instanceof Map<?, ?>) {
            Map<?, ?> map = (Map<?, ?>) obj;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getKey() == null) {
                    throw new DeploymentContractViolationException(obj.getClass().getSimpleName(), "key", "Map must not contain null keys in " + stageName);
                }
                if (entry.getValue() == null) {
                    throw new DeploymentContractViolationException(obj.getClass().getSimpleName(), "value", "Map must not contain null values for key: " + entry.getKey() + " in " + stageName);
                }
                validateInvariants(entry.getValue(), stageName);
            }
        } else if (obj instanceof RuntimeContext) {
            RuntimeContext context = (RuntimeContext) obj;
            if (context.getDeploymentId() == null || context.getDeploymentId().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeContext", "deploymentId", "deploymentId must not be null/blank in " + stageName);
            }
            if (context.getDeploymentManifest() == null) {
                throw new DeploymentContractViolationException("RuntimeContext", "deploymentManifest", "deploymentManifest must not be null in " + stageName);
            }
            validateInvariants(context.getDeploymentManifest(), stageName);
        } else if (obj instanceof DeploymentManifest) {
            // Already validated at construction. Manifest is canonical and immutable.
        } else if (obj instanceof ServiceDescriptor) {
            ServiceDescriptor sd = (ServiceDescriptor) obj;
            if (sd.getServiceId() == null || sd.getServiceId().isBlank()) {
                throw new DeploymentContractViolationException("ServiceDescriptor", "serviceId", "serviceId must not be null/blank in " + stageName);
            }
            if (sd.getDisplayName() == null || sd.getDisplayName().isBlank()) {
                throw new DeploymentContractViolationException("ServiceDescriptor", "displayName", "displayName must not be null/blank in " + stageName);
            }
        } else if (obj instanceof RouteDescriptor) {
            RouteDescriptor rd = (RouteDescriptor) obj;
            if (rd.getServiceId() == null || rd.getServiceId().isBlank()) {
                throw new DeploymentContractViolationException("RouteDescriptor", "serviceId", "serviceId must not be null/blank in " + stageName);
            }
            if (rd.getPath() == null || rd.getPath().isBlank()) {
                throw new DeploymentContractViolationException("RouteDescriptor", "path", "path must not be null/blank in " + stageName);
            }
        } else if (obj instanceof RuntimeExecutionContract) {
            RuntimeExecutionContract contract = (RuntimeExecutionContract) obj;
            if (contract.getResolvedExecutable() == null || contract.getResolvedExecutable().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "resolvedExecutable", "resolvedExecutable must not be null/blank in " + stageName);
            }
            if (contract.getWorkingDirectory() == null || contract.getWorkingDirectory().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "workingDirectory", "workingDirectory must not be null/blank in " + stageName);
            }
            if (contract.getFramework() == null || contract.getFramework().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "framework", "framework must not be null/blank in " + stageName);
            }
            if (contract.getBuildRuntime() == null || contract.getBuildRuntime().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "buildRuntime", "buildRuntime must not be null/blank in " + stageName);
            }
            if (contract.getImageRuntime() == null || contract.getImageRuntime().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "imageRuntime", "imageRuntime must not be null/blank in " + stageName);
            }
            if (contract.getDeploymentRuntime() == null || contract.getDeploymentRuntime().isBlank()) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "deploymentRuntime", "deploymentRuntime must not be null/blank in " + stageName);
            }
            if (contract.getImageEntrypoint() == null) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "imageEntrypoint", "imageEntrypoint must not be null in " + stageName);
            }
            if (contract.getImageCommand() == null) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "imageCommand", "imageCommand must not be null in " + stageName);
            }
            if (contract.getPreStartCommands() == null) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "preStartCommands", "preStartCommands must not be null in " + stageName);
            }
            if (contract.getStartupCommand() == null) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "startupCommand", "startupCommand must not be null in " + stageName);
            }
            if (contract.getPostStartCommands() == null) {
                throw new DeploymentContractViolationException("RuntimeExecutionContract", "postStartCommands", "postStartCommands must not be null in " + stageName);
            }
        }
    }
}
