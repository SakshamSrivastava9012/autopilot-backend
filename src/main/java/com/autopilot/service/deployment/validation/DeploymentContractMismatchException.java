package com.autopilot.service.deployment.validation;

import java.util.List;

public class DeploymentContractMismatchException extends RuntimeException {
    private final List<String> discoveredBackendEndpoints;
    private final List<String> requestedFrontendEndpoints;
    private final String originTraceback;

    public DeploymentContractMismatchException(
            List<String> discoveredBackendEndpoints,
            List<String> requestedFrontendEndpoints,
            String originTraceback,
            String message) {
        super(message);
        this.discoveredBackendEndpoints = discoveredBackendEndpoints;
        this.requestedFrontendEndpoints = requestedFrontendEndpoints;
        this.originTraceback = originTraceback;
    }

    public List<String> getDiscoveredBackendEndpoints() {
        return discoveredBackendEndpoints;
    }

    public List<String> getRequestedFrontendEndpoints() {
        return requestedFrontendEndpoints;
    }

    public String getOriginTraceback() {
        return originTraceback;
    }
}
