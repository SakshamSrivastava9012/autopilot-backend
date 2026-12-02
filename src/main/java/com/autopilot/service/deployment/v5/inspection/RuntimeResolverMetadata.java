package com.autopilot.service.deployment.v5.inspection;

import java.util.List;
import java.util.Map;

/**
 * Metadata describing how reverse proxy / runtime should resolve paths.
 * Consumed by Milestone 4 (deployment) — never modifies application code or assets.
 *
 * @since V5.3 — ADR-006
 */
public class RuntimeResolverMetadata {
    private String basePath;                  // e.g. "/app-xxxx"
    private String assetPrefix;               // e.g. "/app-xxxx/_next/static"
    private String apiPrefix;                 // e.g. "/app-xxxx-api"
    private Map<String, String> staticAliases;  // e.g. { "/static" -> "/app/build/static" }
    private boolean historyFallback;
    private List<String> websocketPrefixes;
    private List<String> oauthPrefixes;

    public RuntimeResolverMetadata() {}

    public RuntimeResolverMetadata(String basePath, String assetPrefix, String apiPrefix, Map<String, String> staticAliases,
                                   boolean historyFallback, List<String> websocketPrefixes, List<String> oauthPrefixes) {
        this.basePath = basePath;
        this.assetPrefix = assetPrefix;
        this.apiPrefix = apiPrefix;
        this.staticAliases = staticAliases;
        this.historyFallback = historyFallback;
        this.websocketPrefixes = websocketPrefixes;
        this.oauthPrefixes = oauthPrefixes;
    }

    public String getBasePath() { return basePath; }
    public void setBasePath(String basePath) { this.basePath = basePath; }

    public String getAssetPrefix() { return assetPrefix; }
    public void setAssetPrefix(String assetPrefix) { this.assetPrefix = assetPrefix; }

    public String getApiPrefix() { return apiPrefix; }
    public void setApiPrefix(String apiPrefix) { this.apiPrefix = apiPrefix; }

    public Map<String, String> getStaticAliases() { return staticAliases; }
    public void setStaticAliases(Map<String, String> staticAliases) { this.staticAliases = staticAliases; }

    public boolean isHistoryFallback() { return historyFallback; }
    public void setHistoryFallback(boolean historyFallback) { this.historyFallback = historyFallback; }

    public List<String> getWebsocketPrefixes() { return websocketPrefixes; }
    public void setWebsocketPrefixes(List<String> websocketPrefixes) { this.websocketPrefixes = websocketPrefixes; }

    public List<String> getOauthPrefixes() { return oauthPrefixes; }
    public void setOauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String basePath;
        private String assetPrefix;
        private String apiPrefix;
        private Map<String, String> staticAliases;
        private boolean historyFallback;
        private List<String> websocketPrefixes;
        private List<String> oauthPrefixes;

        public Builder basePath(String basePath) { this.basePath = basePath; return this; }
        public Builder assetPrefix(String assetPrefix) { this.assetPrefix = assetPrefix; return this; }
        public Builder apiPrefix(String apiPrefix) { this.apiPrefix = apiPrefix; return this; }
        public Builder staticAliases(Map<String, String> staticAliases) { this.staticAliases = staticAliases; return this; }
        public Builder historyFallback(boolean historyFallback) { this.historyFallback = historyFallback; return this; }
        public Builder websocketPrefixes(List<String> websocketPrefixes) { this.websocketPrefixes = websocketPrefixes; return this; }
        public Builder oauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; return this; }

        public RuntimeResolverMetadata build() {
            return new RuntimeResolverMetadata(basePath, assetPrefix, apiPrefix, staticAliases, historyFallback, websocketPrefixes, oauthPrefixes);
        }
    }
}
