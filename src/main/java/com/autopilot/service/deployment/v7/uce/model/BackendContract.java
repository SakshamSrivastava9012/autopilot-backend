package com.autopilot.service.deployment.v7.uce.model;

import com.autopilot.service.deployment.validation.DeploymentContractViolationException;

import java.util.*;

public final class BackendContract {

    private String framework;
    private String apiBasePath;
    private List<String> healthEndpoints;
    private List<String> authenticationEndpoints;
    private List<String> openApiEndpoints;
    private List<String> documentationEndpoints;
    private List<String> staticPrefixes;
    private Map<String, String> corsRequirements;
    private Map<String, String> hostRequirements;
    private Map<String, String> proxyRequirements;
    private int port;
    private String contextPath;
    private List<String> requiredHeaders;
    private boolean forwardedPrefixSupport;
    private String urlStrategy;
    private List<DiscoveredEndpoint> discoveredEndpoints = new ArrayList<>();
    private List<LiveVerificationResult> liveVerificationResults = new ArrayList<>();

    // ThreadLocal tracking to enforce the reading invariant
    private static final ThreadLocal<Map<String, Set<String>>> classFieldAccessLog =
            ThreadLocal.withInitial(HashMap::new);

    public BackendContract() {
        this.healthEndpoints = new ArrayList<>();
        this.authenticationEndpoints = new ArrayList<>();
        this.openApiEndpoints = new ArrayList<>();
        this.documentationEndpoints = new ArrayList<>();
        this.staticPrefixes = new ArrayList<>();
        this.corsRequirements = new HashMap<>();
        this.hostRequirements = new HashMap<>();
        this.proxyRequirements = new HashMap<>();
        this.requiredHeaders = new ArrayList<>();
        this.discoveredEndpoints = new ArrayList<>();
        this.liveVerificationResults = new ArrayList<>();
    }

    private BackendContract(Builder builder) {
        this.framework = builder.framework;
        this.apiBasePath = builder.apiBasePath;
        this.healthEndpoints = builder.healthEndpoints != null ? List.copyOf(builder.healthEndpoints) : List.of();
        this.authenticationEndpoints = builder.authenticationEndpoints != null ? List.copyOf(builder.authenticationEndpoints) : List.of();
        this.discoveredEndpoints = builder.discoveredEndpoints != null ? List.copyOf(builder.discoveredEndpoints) : List.of();
        this.liveVerificationResults = builder.liveVerificationResults != null ? List.copyOf(builder.liveVerificationResults) : List.of();
        this.openApiEndpoints = builder.openApiEndpoints != null ? List.copyOf(builder.openApiEndpoints) : List.of();
        this.documentationEndpoints = builder.documentationEndpoints != null ? List.copyOf(builder.documentationEndpoints) : List.of();
        this.staticPrefixes = builder.staticPrefixes != null ? List.copyOf(builder.staticPrefixes) : List.of();
        this.corsRequirements = builder.corsRequirements != null ? Map.copyOf(builder.corsRequirements) : Map.of();
        this.hostRequirements = builder.hostRequirements != null ? Map.copyOf(builder.hostRequirements) : Map.of();
        this.proxyRequirements = builder.proxyRequirements != null ? Map.copyOf(builder.proxyRequirements) : Map.of();
        this.port = builder.port;
        this.contextPath = builder.contextPath;
        this.requiredHeaders = builder.requiredHeaders != null ? List.copyOf(builder.requiredHeaders) : List.of();
        this.forwardedPrefixSupport = builder.forwardedPrefixSupport;
        this.urlStrategy = builder.urlStrategy;
    }

    public void setFramework(String framework) { this.framework = framework; }
    public void setApiBasePath(String apiBasePath) { this.apiBasePath = apiBasePath; }
    public void setHealthEndpoints(List<String> healthEndpoints) { this.healthEndpoints = healthEndpoints; }
    public void setAuthenticationEndpoints(List<String> authenticationEndpoints) { this.authenticationEndpoints = authenticationEndpoints; }
    public void setOpenApiEndpoints(List<String> openApiEndpoints) { this.openApiEndpoints = openApiEndpoints; }
    public void setDocumentationEndpoints(List<String> documentationEndpoints) { this.documentationEndpoints = documentationEndpoints; }
    public void setStaticPrefixes(List<String> staticPrefixes) { this.staticPrefixes = staticPrefixes; }
    public void setCorsRequirements(Map<String, String> corsRequirements) { this.corsRequirements = corsRequirements; }
    public void setHostRequirements(Map<String, String> hostRequirements) { this.hostRequirements = hostRequirements; }
    public void setProxyRequirements(Map<String, String> proxyRequirements) { this.proxyRequirements = proxyRequirements; }
    public void setPort(int port) { this.port = port; }
    public void setContextPath(String contextPath) { this.contextPath = contextPath; }
    public void setRequiredHeaders(List<String> requiredHeaders) { this.requiredHeaders = requiredHeaders; }
    public void setForwardedPrefixSupport(boolean forwardedPrefixSupport) { this.forwardedPrefixSupport = forwardedPrefixSupport; }
    public void setUrlStrategy(String urlStrategy) { this.urlStrategy = urlStrategy; }
    public List<DiscoveredEndpoint> getDiscoveredEndpoints() {
        logAccess("discoveredEndpoints");
        return discoveredEndpoints;
    }
    public void setDiscoveredEndpoints(List<DiscoveredEndpoint> discoveredEndpoints) {
        this.discoveredEndpoints = discoveredEndpoints;
    }
    public List<LiveVerificationResult> getLiveVerificationResults() {
        logAccess("liveVerificationResults");
        return liveVerificationResults;
    }
    public void setLiveVerificationResults(List<LiveVerificationResult> liveVerificationResults) {
        this.liveVerificationResults = liveVerificationResults;
    }

    private void logAccess(String fieldName) {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            String className = element.getClassName();
            if (!className.equals(BackendContract.class.getName())
                    && !className.equals(Builder.class.getName())
                    && className.startsWith("com.autopilot")) {
                classFieldAccessLog.get().computeIfAbsent(className, k -> new HashSet<>()).add(fieldName);
                break;
            }
        }
    }

    public static void verifyContractReadInvariant(String className, String... fieldsToCheck) {
        Set<String> accessed = classFieldAccessLog.get().get(className);
        for (String field : fieldsToCheck) {
            if (accessed == null || !accessed.contains(field)) {
                throw new DeploymentContractViolationException(
                        className,
                        field,
                        "Class " + className + " generated route / config for field [" + field + "] without reading BackendContract."
                );
            }
        }
    }

    public static void clearAccessLog() {
        classFieldAccessLog.get().clear();
    }

    public String getFramework() {
        logAccess("framework");
        return framework;
    }

    public String getApiBasePath() {
        logAccess("apiBasePath");
        return apiBasePath;
    }

    public List<String> getHealthEndpoints() {
        logAccess("healthEndpoints");
        return healthEndpoints;
    }

    public List<String> getAuthenticationEndpoints() {
        logAccess("authenticationEndpoints");
        return authenticationEndpoints;
    }

    public List<String> getOpenApiEndpoints() {
        logAccess("openApiEndpoints");
        return openApiEndpoints;
    }

    public List<String> getDocumentationEndpoints() {
        logAccess("documentationEndpoints");
        return documentationEndpoints;
    }

    public List<String> getStaticPrefixes() {
        logAccess("staticPrefixes");
        return staticPrefixes;
    }

    public Map<String, String> getCorsRequirements() {
        logAccess("corsRequirements");
        return corsRequirements;
    }

    public Map<String, String> getHostRequirements() {
        logAccess("hostRequirements");
        return hostRequirements;
    }

    public Map<String, String> getProxyRequirements() {
        logAccess("proxyRequirements");
        return proxyRequirements;
    }

    public int getPort() {
        logAccess("port");
        return port;
    }

    public String getContextPath() {
        logAccess("contextPath");
        return contextPath;
    }

    public List<String> getRequiredHeaders() {
        logAccess("requiredHeaders");
        return requiredHeaders;
    }

    public boolean isForwardedPrefixSupport() {
        logAccess("forwardedPrefixSupport");
        return forwardedPrefixSupport;
    }

    public String getUrlStrategy() {
        logAccess("urlStrategy");
        return urlStrategy;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String framework;
        private String apiBasePath;
        private List<String> healthEndpoints = new ArrayList<>();
        private List<String> authenticationEndpoints = new ArrayList<>();
        private List<String> openApiEndpoints = new ArrayList<>();
        private List<String> documentationEndpoints = new ArrayList<>();
        private List<String> staticPrefixes = new ArrayList<>();
        private Map<String, String> corsRequirements = new HashMap<>();
        private Map<String, String> hostRequirements = new HashMap<>();
        private Map<String, String> proxyRequirements = new HashMap<>();
        private int port;
        private String contextPath;
        private List<String> requiredHeaders = new ArrayList<>();
        private boolean forwardedPrefixSupport;
        private String urlStrategy;
        private List<DiscoveredEndpoint> discoveredEndpoints = new ArrayList<>();
        private List<LiveVerificationResult> liveVerificationResults = new ArrayList<>();

        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder apiBasePath(String apiBasePath) { this.apiBasePath = apiBasePath; return this; }
        public Builder healthEndpoints(List<String> healthEndpoints) { this.healthEndpoints = healthEndpoints; return this; }
        public Builder authenticationEndpoints(List<String> authenticationEndpoints) { this.authenticationEndpoints = authenticationEndpoints; return this; }
        public Builder openApiEndpoints(List<String> openApiEndpoints) { this.openApiEndpoints = openApiEndpoints; return this; }
        public Builder documentationEndpoints(List<String> documentationEndpoints) { this.documentationEndpoints = documentationEndpoints; return this; }
        public Builder staticPrefixes(List<String> staticPrefixes) { this.staticPrefixes = staticPrefixes; return this; }
        public Builder corsRequirements(Map<String, String> corsRequirements) { this.corsRequirements = corsRequirements; return this; }
        public Builder hostRequirements(Map<String, String> hostRequirements) { this.hostRequirements = hostRequirements; return this; }
        public Builder proxyRequirements(Map<String, String> proxyRequirements) { this.proxyRequirements = proxyRequirements; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder contextPath(String contextPath) { this.contextPath = contextPath; return this; }
        public Builder requiredHeaders(List<String> requiredHeaders) { this.requiredHeaders = requiredHeaders; return this; }
        public Builder forwardedPrefixSupport(boolean forwardedPrefixSupport) { this.forwardedPrefixSupport = forwardedPrefixSupport; return this; }
        public Builder urlStrategy(String urlStrategy) { this.urlStrategy = urlStrategy; return this; }
        public Builder discoveredEndpoints(List<DiscoveredEndpoint> discoveredEndpoints) { this.discoveredEndpoints = discoveredEndpoints; return this; }
        public Builder liveVerificationResults(List<LiveVerificationResult> liveVerificationResults) { this.liveVerificationResults = liveVerificationResults; return this; }

        public BackendContract build() {
            return new BackendContract(this);
        }
    }

    public static class LiveVerificationResult {
        private String endpoint;
        private String method;
        private int statusCode;
        private String contentType;
        private boolean isJson;
        private boolean isHtml;
        private boolean isRedirect;
        private boolean authenticationRequired;
        private String headers;

        public LiveVerificationResult() {}

        public LiveVerificationResult(String endpoint, String method, int statusCode, String contentType, boolean isJson, boolean isHtml, boolean isRedirect, boolean authenticationRequired, String headers) {
            this.endpoint = endpoint;
            this.method = method;
            this.statusCode = statusCode;
            this.contentType = contentType;
            this.isJson = isJson;
            this.isHtml = isHtml;
            this.isRedirect = isRedirect;
            this.authenticationRequired = authenticationRequired;
            this.headers = headers;
        }

        public String getEndpoint() { return endpoint; }
        public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public int getStatusCode() { return statusCode; }
        public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
        public boolean isJson() { return isJson; }
        public void setJson(boolean isJson) { this.isJson = isJson; }
        public boolean isHtml() { return isHtml; }
        public void setHtml(boolean isHtml) { this.isHtml = isHtml; }
        public boolean isRedirect() { return isRedirect; }
        public void setRedirect(boolean isRedirect) { this.isRedirect = isRedirect; }
        public boolean isAuthenticationRequired() { return authenticationRequired; }
        public void setAuthenticationRequired(boolean authenticationRequired) { this.authenticationRequired = authenticationRequired; }
        public String getHeaders() { return headers; }
        public void setHeaders(String headers) { this.headers = headers; }
    }

    public static class DiscoveredEndpoint {
        private String method;
        private String path;
        private String consumes;
        private String produces;
        private boolean authenticationRequired;
        private String versionPrefix;
        private String healthEndpoint;
        private String openApiLocation;

        public DiscoveredEndpoint() {}

        public DiscoveredEndpoint(String method, String path, String consumes, String produces, boolean authenticationRequired, String versionPrefix, String healthEndpoint, String openApiLocation) {
            this.method = method;
            this.path = path;
            this.consumes = consumes;
            this.produces = produces;
            this.authenticationRequired = authenticationRequired;
            this.versionPrefix = versionPrefix;
            this.healthEndpoint = healthEndpoint;
            this.openApiLocation = openApiLocation;
        }

        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
        public String getConsumes() { return consumes; }
        public void setConsumes(String consumes) { this.consumes = consumes; }
        public String getProduces() { return produces; }
        public void setProduces(String produces) { this.produces = produces; }
        public boolean isAuthenticationRequired() { return authenticationRequired; }
        public void setAuthenticationRequired(boolean authenticationRequired) { this.authenticationRequired = authenticationRequired; }
        public String getVersionPrefix() { return versionPrefix; }
        public void setVersionPrefix(String versionPrefix) { this.versionPrefix = versionPrefix; }
        public String getHealthEndpoint() { return healthEndpoint; }
        public void setHealthEndpoint(String healthEndpoint) { this.healthEndpoint = healthEndpoint; }
        public String getOpenApiLocation() { return openApiLocation; }
        public void setOpenApiLocation(String openApiLocation) { this.openApiLocation = openApiLocation; }
    }
}
