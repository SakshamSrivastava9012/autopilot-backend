package com.autopilot.service.deployment.runtime.verification;

import java.util.List;

public class VerificationReports {

    public static class RuntimeVerificationReport {
        private String moduleName;
        private VerificationSeverity severity;
        private boolean success;
        private String details;

        public RuntimeVerificationReport() {}
        public RuntimeVerificationReport(String moduleName, VerificationSeverity severity, boolean success, String details) {
            this.moduleName = moduleName;
            this.severity = severity;
            this.success = success;
            this.details = details;
        }

        public String getModuleName() { return moduleName; }
        public void setModuleName(String moduleName) { this.moduleName = moduleName; }
        public VerificationSeverity getSeverity() { return severity; }
        public void setSeverity(VerificationSeverity severity) { this.severity = severity; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String moduleName;
            private VerificationSeverity severity;
            private boolean success;
            private String details;
            public Builder moduleName(String moduleName) { this.moduleName = moduleName; return this; }
            public Builder severity(VerificationSeverity severity) { this.severity = severity; return this; }
            public Builder success(boolean success) { this.success = success; return this; }
            public Builder details(String details) { this.details = details; return this; }
            public RuntimeVerificationReport build() { return new RuntimeVerificationReport(moduleName, severity, success, details); }
        }
    }

    public static class BrowserVerificationReport {
        private int networkRequests;
        private int failedRequests;
        private int consoleErrors;
        private int jsExceptions;
        private boolean domLoaded;

        public BrowserVerificationReport() {}
        public BrowserVerificationReport(int networkRequests, int failedRequests, int consoleErrors, int jsExceptions, boolean domLoaded) {
            this.networkRequests = networkRequests;
            this.failedRequests = failedRequests;
            this.consoleErrors = consoleErrors;
            this.jsExceptions = jsExceptions;
            this.domLoaded = domLoaded;
        }

        public int getNetworkRequests() { return networkRequests; }
        public void setNetworkRequests(int networkRequests) { this.networkRequests = networkRequests; }
        public int getFailedRequests() { return failedRequests; }
        public void setFailedRequests(int failedRequests) { this.failedRequests = failedRequests; }
        public int getConsoleErrors() { return consoleErrors; }
        public void setConsoleErrors(int consoleErrors) { this.consoleErrors = consoleErrors; }
        public int getJsExceptions() { return jsExceptions; }
        public void setJsExceptions(int jsExceptions) { this.jsExceptions = jsExceptions; }
        public boolean isDomLoaded() { return domLoaded; }
        public void setDomLoaded(boolean domLoaded) { this.domLoaded = domLoaded; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private int networkRequests;
            private int failedRequests;
            private int consoleErrors;
            private int jsExceptions;
            private boolean domLoaded;
            public Builder networkRequests(int networkRequests) { this.networkRequests = networkRequests; return this; }
            public Builder failedRequests(int failedRequests) { this.failedRequests = failedRequests; return this; }
            public Builder consoleErrors(int consoleErrors) { this.consoleErrors = consoleErrors; return this; }
            public Builder jsExceptions(int jsExceptions) { this.jsExceptions = jsExceptions; return this; }
            public Builder domLoaded(boolean domLoaded) { this.domLoaded = domLoaded; return this; }
            public BrowserVerificationReport build() { return new BrowserVerificationReport(networkRequests, failedRequests, consoleErrors, jsExceptions, domLoaded); }
        }
    }

    public static class AssetVerificationReport {
        private List<String> validatedAssets;
        private List<String> missingAssets;
        private boolean success;

        public AssetVerificationReport() {}
        public AssetVerificationReport(List<String> validatedAssets, List<String> missingAssets, boolean success) {
            this.validatedAssets = validatedAssets;
            this.missingAssets = missingAssets;
            this.success = success;
        }

        public List<String> getValidatedAssets() { return validatedAssets; }
        public void setValidatedAssets(List<String> validatedAssets) { this.validatedAssets = validatedAssets; }
        public List<String> getMissingAssets() { return missingAssets; }
        public void setMissingAssets(List<String> missingAssets) { this.missingAssets = missingAssets; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> validatedAssets;
            private List<String> missingAssets;
            private boolean success;
            public Builder validatedAssets(List<String> validatedAssets) { this.validatedAssets = validatedAssets; return this; }
            public Builder missingAssets(List<String> missingAssets) { this.missingAssets = missingAssets; return this; }
            public Builder success(boolean success) { this.success = success; return this; }
            public AssetVerificationReport build() { return new AssetVerificationReport(validatedAssets, missingAssets, success); }
        }
    }

    public static class APIVerificationReport {
        private String endpoint;
        private int statusCode;
        private boolean isAuthRedirect;

        public APIVerificationReport() {}
        public APIVerificationReport(String endpoint, int statusCode, boolean isAuthRedirect) {
            this.endpoint = endpoint;
            this.statusCode = statusCode;
            this.isAuthRedirect = isAuthRedirect;
        }

        public String getEndpoint() { return endpoint; }
        public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
        public int getStatusCode() { return statusCode; }
        public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
        public boolean isAuthRedirect() { return isAuthRedirect; }
        public void setAuthRedirect(boolean authRedirect) { isAuthRedirect = authRedirect; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String endpoint;
            private int statusCode;
            private boolean isAuthRedirect;
            public Builder endpoint(String endpoint) { this.endpoint = endpoint; return this; }
            public Builder statusCode(int statusCode) { this.statusCode = statusCode; return this; }
            public Builder isAuthRedirect(boolean isAuthRedirect) { this.isAuthRedirect = isAuthRedirect; return this; }
            public APIVerificationReport build() { return new APIVerificationReport(endpoint, statusCode, isAuthRedirect); }
        }
    }

    public static class PerformanceReport {
        private long ttfbMs;
        private long fcpMs;
        private long lcpMs;
        private double cls;
        private int resourceCount;

        public PerformanceReport() {}
        public PerformanceReport(long ttfbMs, long fcpMs, long lcpMs, double cls, int resourceCount) {
            this.ttfbMs = ttfbMs;
            this.fcpMs = fcpMs;
            this.lcpMs = lcpMs;
            this.cls = cls;
            this.resourceCount = resourceCount;
        }

        public long getTtfbMs() { return ttfbMs; }
        public void setTtfbMs(long ttfbMs) { this.ttfbMs = ttfbMs; }
        public long getFcpMs() { return fcpMs; }
        public void setFcpMs(long fcpMs) { this.fcpMs = fcpMs; }
        public long getLcpMs() { return lcpMs; }
        public void setLcpMs(long lcpMs) { this.lcpMs = lcpMs; }
        public double getCls() { return cls; }
        public void setCls(double cls) { this.cls = cls; }
        public int getResourceCount() { return resourceCount; }
        public void setResourceCount(int resourceCount) { this.resourceCount = resourceCount; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private long ttfbMs;
            private long fcpMs;
            private long lcpMs;
            private double cls;
            private int resourceCount;
            public Builder ttfbMs(long ttfbMs) { this.ttfbMs = ttfbMs; return this; }
            public Builder fcpMs(long fcpMs) { this.fcpMs = fcpMs; return this; }
            public Builder lcpMs(long lcpMs) { this.lcpMs = lcpMs; return this; }
            public Builder cls(double cls) { this.cls = cls; return this; }
            public Builder resourceCount(int resourceCount) { this.resourceCount = resourceCount; return this; }
            public PerformanceReport build() { return new PerformanceReport(ttfbMs, fcpMs, lcpMs, cls, resourceCount); }
        }
    }

    public static class AccessibilityReport {
        private int missingAltTags;
        private int contrastWarnings;

        public AccessibilityReport() {}
        public AccessibilityReport(int missingAltTags, int contrastWarnings) {
            this.missingAltTags = missingAltTags;
            this.contrastWarnings = contrastWarnings;
        }

        public int getMissingAltTags() { return missingAltTags; }
        public void setMissingAltTags(int missingAltTags) { this.missingAltTags = missingAltTags; }
        public int getContrastWarnings() { return contrastWarnings; }
        public void setContrastWarnings(int contrastWarnings) { this.contrastWarnings = contrastWarnings; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private int missingAltTags;
            private int contrastWarnings;
            public Builder missingAltTags(int missingAltTags) { this.missingAltTags = missingAltTags; return this; }
            public Builder contrastWarnings(int contrastWarnings) { this.contrastWarnings = contrastWarnings; return this; }
            public AccessibilityReport build() { return new AccessibilityReport(missingAltTags, contrastWarnings); }
        }
    }

    public static class SecurityReport {
        private boolean authenticationExpected;
        private boolean corsWarnings;

        public SecurityReport() {}
        public SecurityReport(boolean authenticationExpected, boolean corsWarnings) {
            this.authenticationExpected = authenticationExpected;
            this.corsWarnings = corsWarnings;
        }

        public boolean isAuthenticationExpected() { return authenticationExpected; }
        public void setAuthenticationExpected(boolean authenticationExpected) { this.authenticationExpected = authenticationExpected; }
        public boolean isCorsWarnings() { return corsWarnings; }
        public void setCorsWarnings(boolean corsWarnings) { this.corsWarnings = corsWarnings; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean authenticationExpected;
            private boolean corsWarnings;
            public Builder authenticationExpected(boolean authenticationExpected) { this.authenticationExpected = authenticationExpected; return this; }
            public Builder corsWarnings(boolean corsWarnings) { this.corsWarnings = corsWarnings; return this; }
            public SecurityReport build() { return new SecurityReport(authenticationExpected, corsWarnings); }
        }
    }

    public static class ExternalDependencyReport {
        private List<String> unreachableCDNs;

        public ExternalDependencyReport() {}
        public ExternalDependencyReport(List<String> unreachableCDNs) {
            this.unreachableCDNs = unreachableCDNs;
        }

        public List<String> getUnreachableCDNs() { return unreachableCDNs; }
        public void setUnreachableCDNs(List<String> unreachableCDNs) { this.unreachableCDNs = unreachableCDNs; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> unreachableCDNs;
            public Builder unreachableCDNs(List<String> unreachableCDNs) { this.unreachableCDNs = unreachableCDNs; return this; }
            public ExternalDependencyReport build() { return new ExternalDependencyReport(unreachableCDNs); }
        }
    }

    public static class SmokeTestReport {
        private boolean homePageLoads;
        private boolean healthEndpointPasses;
        private boolean databaseConnected;

        public SmokeTestReport() {}
        public SmokeTestReport(boolean homePageLoads, boolean healthEndpointPasses, boolean databaseConnected) {
            this.homePageLoads = homePageLoads;
            this.healthEndpointPasses = healthEndpointPasses;
            this.databaseConnected = databaseConnected;
        }

        public boolean isHomePageLoads() { return homePageLoads; }
        public void setHomePageLoads(boolean homePageLoads) { this.homePageLoads = homePageLoads; }
        public boolean isHealthEndpointPasses() { return healthEndpointPasses; }
        public void setHealthEndpointPasses(boolean healthEndpointPasses) { this.healthEndpointPasses = healthEndpointPasses; }
        public boolean isDatabaseConnected() { return databaseConnected; }
        public void setDatabaseConnected(boolean databaseConnected) { this.databaseConnected = databaseConnected; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean homePageLoads;
            private boolean healthEndpointPasses;
            private boolean databaseConnected;
            public Builder homePageLoads(boolean homePageLoads) { this.homePageLoads = homePageLoads; return this; }
            public Builder healthEndpointPasses(boolean healthEndpointPasses) { this.healthEndpointPasses = healthEndpointPasses; return this; }
            public Builder databaseConnected(boolean databaseConnected) { this.databaseConnected = databaseConnected; return this; }
            public SmokeTestReport build() { return new SmokeTestReport(homePageLoads, healthEndpointPasses, databaseConnected); }
        }
    }

    public static class DeploymentQualityReport {
        private boolean deploymentSuccess;
        private List<RuntimeVerificationReport> moduleReports;
        private BrowserVerificationReport browserReport;
        private AssetVerificationReport assetReport;
        private APIVerificationReport apiReport;
        private PerformanceReport performanceReport;
        private AccessibilityReport accessibilityReport;
        private SecurityReport securityReport;
        private ExternalDependencyReport externalDependencyReport;
        private SmokeTestReport smokeTestReport;

        public DeploymentQualityReport() {}
        public DeploymentQualityReport(boolean deploymentSuccess, List<RuntimeVerificationReport> moduleReports,
                                       BrowserVerificationReport browserReport, AssetVerificationReport assetReport,
                                       APIVerificationReport apiReport, PerformanceReport performanceReport,
                                       AccessibilityReport accessibilityReport, SecurityReport securityReport,
                                       ExternalDependencyReport externalDependencyReport, SmokeTestReport smokeTestReport) {
            this.deploymentSuccess = deploymentSuccess;
            this.moduleReports = moduleReports;
            this.browserReport = browserReport;
            this.assetReport = assetReport;
            this.apiReport = apiReport;
            this.performanceReport = performanceReport;
            this.accessibilityReport = accessibilityReport;
            this.securityReport = securityReport;
            this.externalDependencyReport = externalDependencyReport;
            this.smokeTestReport = smokeTestReport;
        }

        public boolean isDeploymentSuccess() { return deploymentSuccess; }
        public void setDeploymentSuccess(boolean deploymentSuccess) { this.deploymentSuccess = deploymentSuccess; }
        public List<RuntimeVerificationReport> getModuleReports() { return moduleReports; }
        public void setModuleReports(List<RuntimeVerificationReport> moduleReports) { this.moduleReports = moduleReports; }
        public BrowserVerificationReport getBrowserReport() { return browserReport; }
        public void setBrowserReport(BrowserVerificationReport browserReport) { this.browserReport = browserReport; }
        public AssetVerificationReport getAssetReport() { return assetReport; }
        public void setAssetReport(AssetVerificationReport assetReport) { this.assetReport = assetReport; }
        public APIVerificationReport getApiReport() { return apiReport; }
        public void setApiReport(APIVerificationReport apiReport) { this.apiReport = apiReport; }
        public PerformanceReport getPerformanceReport() { return performanceReport; }
        public void setPerformanceReport(PerformanceReport performanceReport) { this.performanceReport = performanceReport; }
        public AccessibilityReport getAccessibilityReport() { return accessibilityReport; }
        public void setAccessibilityReport(AccessibilityReport accessibilityReport) { this.accessibilityReport = accessibilityReport; }
        public SecurityReport getSecurityReport() { return securityReport; }
        public void setSecurityReport(SecurityReport securityReport) { this.securityReport = securityReport; }
        public ExternalDependencyReport getExternalDependencyReport() { return externalDependencyReport; }
        public void setExternalDependencyReport(ExternalDependencyReport externalDependencyReport) { this.externalDependencyReport = externalDependencyReport; }
        public SmokeTestReport getSmokeTestReport() { return smokeTestReport; }
        public void setSmokeTestReport(SmokeTestReport smokeTestReport) { this.smokeTestReport = smokeTestReport; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean deploymentSuccess;
            private List<RuntimeVerificationReport> moduleReports;
            private BrowserVerificationReport browserReport;
            private AssetVerificationReport assetReport;
            private APIVerificationReport apiReport;
            private PerformanceReport performanceReport;
            private AccessibilityReport accessibilityReport;
            private SecurityReport securityReport;
            private ExternalDependencyReport externalDependencyReport;
            private SmokeTestReport smokeTestReport;

            public Builder deploymentSuccess(boolean deploymentSuccess) { this.deploymentSuccess = deploymentSuccess; return this; }
            public Builder moduleReports(List<RuntimeVerificationReport> moduleReports) { this.moduleReports = moduleReports; return this; }
            public Builder browserReport(BrowserVerificationReport browserReport) { this.browserReport = browserReport; return this; }
            public Builder assetReport(AssetVerificationReport assetReport) { this.assetReport = assetReport; return this; }
            public Builder apiReport(APIVerificationReport apiReport) { this.apiReport = apiReport; return this; }
            public Builder performanceReport(PerformanceReport performanceReport) { this.performanceReport = performanceReport; return this; }
            public Builder accessibilityReport(AccessibilityReport accessibilityReport) { this.accessibilityReport = accessibilityReport; return this; }
            public Builder securityReport(SecurityReport securityReport) { this.securityReport = securityReport; return this; }
            public Builder externalDependencyReport(ExternalDependencyReport externalDependencyReport) { this.externalDependencyReport = externalDependencyReport; return this; }
            public Builder smokeTestReport(SmokeTestReport smokeTestReport) { this.smokeTestReport = smokeTestReport; return this; }

            public DeploymentQualityReport build() {
                return new DeploymentQualityReport(deploymentSuccess, moduleReports, browserReport, assetReport, apiReport,
                        performanceReport, accessibilityReport, securityReport, externalDependencyReport, smokeTestReport);
            }
        }
    }
}
