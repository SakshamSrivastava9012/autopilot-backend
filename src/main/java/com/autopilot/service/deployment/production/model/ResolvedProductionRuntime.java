package com.autopilot.service.deployment.production.model;

import java.util.*;

/**
 * The single, immutable, framework-agnostic representation of a resolved production runtime.
 *
 * <p>This object contains ONLY resolved values. Nothing inside this object
 * exposes framework-specific names. Framework adapters produce this object;
 * validators consume it. The two never interact directly.
 *
 * <p>Once constructed this object is immutable. All collections are unmodifiable copies.
 */
public final class ResolvedProductionRuntime {

    // ── Identity ─────────────────────────────────────────────────────────
    private final String deploymentMode;        // "production", "staging", "development"
    private final String publicIp;
    private final String applicationDomain;
    private final String routePrefix;
    private final String repositoryPath;

    // ── HTTP Server ──────────────────────────────────────────────────────
    private final ResolvedCapability<Integer> port;
    private final ResolvedCapability<String> hostBinding;
    private final ResolvedCapability<Boolean> tlsEnabled;

    // ── Reverse Proxy ────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> proxyTrustEnabled;
    private final ResolvedCapability<List<String>> trustedHosts;
    private final ResolvedCapability<List<String>> trustedProxies;
    private final ResolvedCapability<String> publicUrl;
    private final ResolvedCapability<String> apiBasePath;

    // ── Health ────────────────────────────────────────────────────────────
    private final ResolvedCapability<String> healthEndpoint;
    private final ResolvedCapability<String> readinessEndpoint;
    private final ResolvedCapability<String> livenessEndpoint;

    // ── Database ──────────────────────────────────────────────────────────
    private final ResolvedCapability<String> databaseEngine;      // "postgresql", "mysql", "sqlite", "mongodb", etc.
    private final ResolvedCapability<String> databaseConnection;  // resolved connection (URL or path), never a variable name
    private final ResolvedCapability<String> databaseStorage;     // filesystem path for embedded DBs

    // ── Cache ─────────────────────────────────────────────────────────────
    private final ResolvedCapability<String> cacheEngine;         // "redis", "memcached", etc.
    private final ResolvedCapability<String> cacheConnection;

    // ── Secrets ───────────────────────────────────────────────────────────
    private final ResolvedCapability<List<ResolvedSecret>> secrets;

    // ── Static Assets ────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> staticFilesServed;
    private final ResolvedCapability<String> staticFilesRoot;
    private final ResolvedCapability<String> mediaRoot;

    // ── Security ──────────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> productionMode;
    private final ResolvedCapability<Boolean> debugDisabled;
    private final ResolvedCapability<Boolean> secureHeaders;
    private final ResolvedCapability<Boolean> httpsRedirection;

    // ── CORS ──────────────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> corsConfigured;
    private final ResolvedCapability<List<String>> corsAllowedOrigins;
    private final ResolvedCapability<Boolean> corsAllowCredentials;

    // ── CSRF ──────────────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> csrfEnabled;
    private final ResolvedCapability<List<String>> csrfTrustedOrigins;

    // ── Session ───────────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> secureCookies;

    // ── Container ─────────────────────────────────────────────────────────
    private final ResolvedCapability<String> containerRuntime;
    private final ResolvedCapability<List<String>> volumes;
    private final ResolvedCapability<List<String>> networks;

    // ── Observability ─────────────────────────────────────────────────────
    private final ResolvedCapability<Boolean> loggingConfigured;
    private final ResolvedCapability<Boolean> metricsEnabled;

    private ResolvedProductionRuntime(Builder builder) {
        this.deploymentMode = builder.deploymentMode;
        this.publicIp = builder.publicIp;
        this.applicationDomain = builder.applicationDomain;
        this.routePrefix = builder.routePrefix;
        this.repositoryPath = builder.repositoryPath;

        this.port = builder.port;
        this.hostBinding = builder.hostBinding;
        this.tlsEnabled = builder.tlsEnabled;

        this.proxyTrustEnabled = builder.proxyTrustEnabled;
        this.trustedHosts = builder.trustedHosts;
        this.trustedProxies = builder.trustedProxies;
        this.publicUrl = builder.publicUrl;
        this.apiBasePath = builder.apiBasePath;

        this.healthEndpoint = builder.healthEndpoint;
        this.readinessEndpoint = builder.readinessEndpoint;
        this.livenessEndpoint = builder.livenessEndpoint;

        this.databaseEngine = builder.databaseEngine;
        this.databaseConnection = builder.databaseConnection;
        this.databaseStorage = builder.databaseStorage;

        this.cacheEngine = builder.cacheEngine;
        this.cacheConnection = builder.cacheConnection;

        this.secrets = builder.secrets;

        this.staticFilesServed = builder.staticFilesServed;
        this.staticFilesRoot = builder.staticFilesRoot;
        this.mediaRoot = builder.mediaRoot;

        this.productionMode = builder.productionMode;
        this.debugDisabled = builder.debugDisabled;
        this.secureHeaders = builder.secureHeaders;
        this.httpsRedirection = builder.httpsRedirection;

        this.corsConfigured = builder.corsConfigured;
        this.corsAllowedOrigins = builder.corsAllowedOrigins;
        this.corsAllowCredentials = builder.corsAllowCredentials;

        this.csrfEnabled = builder.csrfEnabled;
        this.csrfTrustedOrigins = builder.csrfTrustedOrigins;

        this.secureCookies = builder.secureCookies;

        this.containerRuntime = builder.containerRuntime;
        this.volumes = builder.volumes;
        this.networks = builder.networks;

        this.loggingConfigured = builder.loggingConfigured;
        this.metricsEnabled = builder.metricsEnabled;
    }

    // ── Accessors ────────────────────────────────────────────────────────

    public String getDeploymentMode() { return deploymentMode; }
    public String getPublicIp() { return publicIp; }
    public String getApplicationDomain() { return applicationDomain; }
    public String getRoutePrefix() { return routePrefix; }
    public String getRepositoryPath() { return repositoryPath; }

    public ResolvedCapability<Integer> getPort() { return port; }
    public ResolvedCapability<String> getHostBinding() { return hostBinding; }
    public ResolvedCapability<Boolean> getTlsEnabled() { return tlsEnabled; }

    public ResolvedCapability<Boolean> getProxyTrustEnabled() { return proxyTrustEnabled; }
    public ResolvedCapability<List<String>> getTrustedHosts() { return trustedHosts; }
    public ResolvedCapability<List<String>> getTrustedProxies() { return trustedProxies; }
    public ResolvedCapability<String> getPublicUrl() { return publicUrl; }
    public ResolvedCapability<String> getApiBasePath() { return apiBasePath; }

    public ResolvedCapability<String> getHealthEndpoint() { return healthEndpoint; }
    public ResolvedCapability<String> getReadinessEndpoint() { return readinessEndpoint; }
    public ResolvedCapability<String> getLivenessEndpoint() { return livenessEndpoint; }

    public ResolvedCapability<String> getDatabaseEngine() { return databaseEngine; }
    public ResolvedCapability<String> getDatabaseConnection() { return databaseConnection; }
    public ResolvedCapability<String> getDatabaseStorage() { return databaseStorage; }

    public ResolvedCapability<String> getCacheEngine() { return cacheEngine; }
    public ResolvedCapability<String> getCacheConnection() { return cacheConnection; }

    public ResolvedCapability<List<ResolvedSecret>> getSecrets() { return secrets; }

    public ResolvedCapability<Boolean> getStaticFilesServed() { return staticFilesServed; }
    public ResolvedCapability<String> getStaticFilesRoot() { return staticFilesRoot; }
    public ResolvedCapability<String> getMediaRoot() { return mediaRoot; }

    public ResolvedCapability<Boolean> getProductionMode() { return productionMode; }
    public ResolvedCapability<Boolean> getDebugDisabled() { return debugDisabled; }
    public ResolvedCapability<Boolean> getSecureHeaders() { return secureHeaders; }
    public ResolvedCapability<Boolean> getHttpsRedirection() { return httpsRedirection; }

    public ResolvedCapability<Boolean> getCorsConfigured() { return corsConfigured; }
    public ResolvedCapability<List<String>> getCorsAllowedOrigins() { return corsAllowedOrigins; }
    public ResolvedCapability<Boolean> getCorsAllowCredentials() { return corsAllowCredentials; }

    public ResolvedCapability<Boolean> getCsrfEnabled() { return csrfEnabled; }
    public ResolvedCapability<List<String>> getCsrfTrustedOrigins() { return csrfTrustedOrigins; }

    public ResolvedCapability<Boolean> getSecureCookies() { return secureCookies; }

    public ResolvedCapability<String> getContainerRuntime() { return containerRuntime; }
    public ResolvedCapability<List<String>> getVolumes() { return volumes; }
    public ResolvedCapability<List<String>> getNetworks() { return networks; }

    public ResolvedCapability<Boolean> getLoggingConfigured() { return loggingConfigured; }
    public ResolvedCapability<Boolean> getMetricsEnabled() { return metricsEnabled; }

    public boolean isProductionDeployment() {
        return "production".equalsIgnoreCase(deploymentMode);
    }

    public static Builder builder() { return new Builder(); }

    // ── Builder ──────────────────────────────────────────────────────────

    public static final class Builder {
        private String deploymentMode;
        private String publicIp;
        private String applicationDomain;
        private String routePrefix;
        private String repositoryPath;

        private ResolvedCapability<Integer> port = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> hostBinding = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> tlsEnabled = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> proxyTrustEnabled = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> trustedHosts = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> trustedProxies = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> publicUrl = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> apiBasePath = ResolvedCapability.notApplicable();

        private ResolvedCapability<String> healthEndpoint = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> readinessEndpoint = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> livenessEndpoint = ResolvedCapability.notApplicable();

        private ResolvedCapability<String> databaseEngine = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> databaseConnection = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> databaseStorage = ResolvedCapability.notApplicable();

        private ResolvedCapability<String> cacheEngine = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> cacheConnection = ResolvedCapability.notApplicable();

        private ResolvedCapability<List<ResolvedSecret>> secrets = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> staticFilesServed = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> staticFilesRoot = ResolvedCapability.notApplicable();
        private ResolvedCapability<String> mediaRoot = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> productionMode = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> debugDisabled = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> secureHeaders = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> httpsRedirection = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> corsConfigured = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> corsAllowedOrigins = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> corsAllowCredentials = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> csrfEnabled = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> csrfTrustedOrigins = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> secureCookies = ResolvedCapability.notApplicable();

        private ResolvedCapability<String> containerRuntime = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> volumes = ResolvedCapability.notApplicable();
        private ResolvedCapability<List<String>> networks = ResolvedCapability.notApplicable();

        private ResolvedCapability<Boolean> loggingConfigured = ResolvedCapability.notApplicable();
        private ResolvedCapability<Boolean> metricsEnabled = ResolvedCapability.notApplicable();

        public Builder deploymentMode(String v) { this.deploymentMode = v; return this; }
        public Builder publicIp(String v) { this.publicIp = v; return this; }
        public Builder applicationDomain(String v) { this.applicationDomain = v; return this; }
        public Builder routePrefix(String v) { this.routePrefix = v; return this; }
        public Builder repositoryPath(String v) { this.repositoryPath = v; return this; }

        public Builder port(ResolvedCapability<Integer> v) { this.port = v; return this; }
        public Builder hostBinding(ResolvedCapability<String> v) { this.hostBinding = v; return this; }
        public Builder tlsEnabled(ResolvedCapability<Boolean> v) { this.tlsEnabled = v; return this; }

        public Builder proxyTrustEnabled(ResolvedCapability<Boolean> v) { this.proxyTrustEnabled = v; return this; }
        public Builder trustedHosts(ResolvedCapability<List<String>> v) { this.trustedHosts = v; return this; }
        public Builder trustedProxies(ResolvedCapability<List<String>> v) { this.trustedProxies = v; return this; }
        public Builder publicUrl(ResolvedCapability<String> v) { this.publicUrl = v; return this; }
        public Builder apiBasePath(ResolvedCapability<String> v) { this.apiBasePath = v; return this; }

        public Builder healthEndpoint(ResolvedCapability<String> v) { this.healthEndpoint = v; return this; }
        public Builder readinessEndpoint(ResolvedCapability<String> v) { this.readinessEndpoint = v; return this; }
        public Builder livenessEndpoint(ResolvedCapability<String> v) { this.livenessEndpoint = v; return this; }

        public Builder databaseEngine(ResolvedCapability<String> v) { this.databaseEngine = v; return this; }
        public Builder databaseConnection(ResolvedCapability<String> v) { this.databaseConnection = v; return this; }
        public Builder databaseStorage(ResolvedCapability<String> v) { this.databaseStorage = v; return this; }

        public Builder cacheEngine(ResolvedCapability<String> v) { this.cacheEngine = v; return this; }
        public Builder cacheConnection(ResolvedCapability<String> v) { this.cacheConnection = v; return this; }

        public Builder secrets(ResolvedCapability<List<ResolvedSecret>> v) { this.secrets = v; return this; }

        public Builder staticFilesServed(ResolvedCapability<Boolean> v) { this.staticFilesServed = v; return this; }
        public Builder staticFilesRoot(ResolvedCapability<String> v) { this.staticFilesRoot = v; return this; }
        public Builder mediaRoot(ResolvedCapability<String> v) { this.mediaRoot = v; return this; }

        public Builder productionMode(ResolvedCapability<Boolean> v) { this.productionMode = v; return this; }
        public Builder debugDisabled(ResolvedCapability<Boolean> v) { this.debugDisabled = v; return this; }
        public Builder secureHeaders(ResolvedCapability<Boolean> v) { this.secureHeaders = v; return this; }
        public Builder httpsRedirection(ResolvedCapability<Boolean> v) { this.httpsRedirection = v; return this; }

        public Builder corsConfigured(ResolvedCapability<Boolean> v) { this.corsConfigured = v; return this; }
        public Builder corsAllowedOrigins(ResolvedCapability<List<String>> v) { this.corsAllowedOrigins = v; return this; }
        public Builder corsAllowCredentials(ResolvedCapability<Boolean> v) { this.corsAllowCredentials = v; return this; }

        public Builder csrfEnabled(ResolvedCapability<Boolean> v) { this.csrfEnabled = v; return this; }
        public Builder csrfTrustedOrigins(ResolvedCapability<List<String>> v) { this.csrfTrustedOrigins = v; return this; }

        public Builder secureCookies(ResolvedCapability<Boolean> v) { this.secureCookies = v; return this; }

        public Builder containerRuntime(ResolvedCapability<String> v) { this.containerRuntime = v; return this; }
        public Builder volumes(ResolvedCapability<List<String>> v) { this.volumes = v; return this; }
        public Builder networks(ResolvedCapability<List<String>> v) { this.networks = v; return this; }

        public Builder loggingConfigured(ResolvedCapability<Boolean> v) { this.loggingConfigured = v; return this; }
        public Builder metricsEnabled(ResolvedCapability<Boolean> v) { this.metricsEnabled = v; return this; }

        public ResolvedProductionRuntime build() {
            return new ResolvedProductionRuntime(this);
        }
    }
}
