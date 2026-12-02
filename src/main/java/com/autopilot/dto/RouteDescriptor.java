package com.autopilot.dto;

import java.util.Map;

public class RouteDescriptor {
    private String serviceId;
    private String path;
    private String targetService;
    private String container;
    private int internalPort;
    private boolean stripPrefix;
    private String rewrite;
    private Map<String, String> headers;
    private String protocol;
    private boolean websocket;
    private int timeout;
    private String healthEndpoint;

    public RouteDescriptor() {}

    public RouteDescriptor(String serviceId, String path, String targetService, String container, int internalPort,
                           boolean stripPrefix, String rewrite, Map<String, String> headers, String protocol,
                           boolean websocket, int timeout, String healthEndpoint) {
        this.serviceId = serviceId;
        this.path = path;
        this.targetService = targetService;
        this.container = container;
        this.internalPort = internalPort;
        this.stripPrefix = stripPrefix;
        this.rewrite = rewrite;
        this.headers = headers;
        this.protocol = protocol;
        this.websocket = websocket;
        this.timeout = timeout;
        this.healthEndpoint = healthEndpoint;
    }

    public String getServiceId() {
        return serviceId != null ? serviceId : targetService;
    }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getTargetService() { return targetService; }
    public void setTargetService(String targetService) { this.targetService = targetService; }

    public String getContainer() { return container; }
    public void setContainer(String container) { this.container = container; }

    public int getInternalPort() { return internalPort; }
    public void setInternalPort(int internalPort) { this.internalPort = internalPort; }

    public boolean isStripPrefix() { return stripPrefix; }
    public void setStripPrefix(boolean stripPrefix) { this.stripPrefix = stripPrefix; }

    public String getRewrite() { return rewrite; }
    public void setRewrite(String rewrite) { this.rewrite = rewrite; }

    public Map<String, String> getHeaders() { return headers; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public boolean isWebsocket() { return websocket; }
    public void setWebsocket(boolean websocket) { this.websocket = websocket; }

    public int getTimeout() { return timeout; }
    public void setTimeout(int timeout) { this.timeout = timeout; }

    public String getHealthEndpoint() { return healthEndpoint; }
    public void setHealthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .serviceId(this.serviceId)
                .path(this.path)
                .targetService(this.targetService)
                .container(this.container)
                .internalPort(this.internalPort)
                .stripPrefix(this.stripPrefix)
                .rewrite(this.rewrite)
                .headers(this.headers)
                .protocol(this.protocol)
                .websocket(this.websocket)
                .timeout(this.timeout)
                .healthEndpoint(this.healthEndpoint);
    }

    public static class Builder {
        private String serviceId;
        private String path;
        private String targetService;
        private String container;
        private int internalPort;
        private boolean stripPrefix;
        private String rewrite;
        private Map<String, String> headers;
        private String protocol;
        private boolean websocket;
        private int timeout;
        private String healthEndpoint;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder path(String path) { this.path = path; return this; }
        public Builder targetService(String targetService) { this.targetService = targetService; return this; }
        public Builder container(String container) { this.container = container; return this; }
        public Builder internalPort(int internalPort) { this.internalPort = internalPort; return this; }
        public Builder stripPrefix(boolean stripPrefix) { this.stripPrefix = stripPrefix; return this; }
        public Builder rewrite(String rewrite) { this.rewrite = rewrite; return this; }
        public Builder headers(Map<String, String> headers) { this.headers = headers; return this; }
        public Builder protocol(String protocol) { this.protocol = protocol; return this; }
        public Builder websocket(boolean websocket) { this.websocket = websocket; return this; }
        public Builder timeout(int timeout) { this.timeout = timeout; return this; }
        public Builder healthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; return this; }

        public RouteDescriptor build() {
            if (serviceId == null || serviceId.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RouteDescriptor", "serviceId", "serviceId is required");
            }
            if (path == null || path.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RouteDescriptor", "path", "path is required");
            }
            if (targetService == null || targetService.isBlank()) {
                targetService = serviceId;
            }
            if (container == null || container.isBlank()) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RouteDescriptor", "container", "container is required");
            }
            if (protocol == null || protocol.isBlank()) {
                protocol = "HTTP";
            }
            if (headers == null) {
                headers = new java.util.HashMap<>();
            }
            return new RouteDescriptor(serviceId, path, targetService, container, internalPort, stripPrefix,
                    rewrite, headers, protocol, websocket, timeout, healthEndpoint);
        }
    }
}
