package com.autopilot.analyzer.runtime;

import java.util.List;

public class RoutingContract {
    private String serviceId;
    private boolean historyFallback;
    private boolean preservesPrefix;
    private List<String> backendPrefixes;
    private List<String> publicPrefixes;

    // Kept for backward compatibility
    private String fallbackRedirectPath;
    private String staticAssetsPrefix;

    public RoutingContract() {}

    public RoutingContract(String serviceId, boolean historyFallback, boolean preservesPrefix,
                           List<String> backendPrefixes, List<String> publicPrefixes,
                           String fallbackRedirectPath, String staticAssetsPrefix) {
        this.serviceId = serviceId;
        this.historyFallback = historyFallback;
        this.preservesPrefix = preservesPrefix;
        this.backendPrefixes = backendPrefixes;
        this.publicPrefixes = publicPrefixes;
        this.fallbackRedirectPath = fallbackRedirectPath;
        this.staticAssetsPrefix = staticAssetsPrefix;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public boolean isHistoryFallback() { return historyFallback; }
    public void setHistoryFallback(boolean historyFallback) { this.historyFallback = historyFallback; }

    public boolean isPreservesPrefix() { return preservesPrefix; }
    public void setPreservesPrefix(boolean preservesPrefix) { this.preservesPrefix = preservesPrefix; }

    public List<String> getBackendPrefixes() { return backendPrefixes; }
    public void setBackendPrefixes(List<String> backendPrefixes) { this.backendPrefixes = backendPrefixes; }

    public List<String> getPublicPrefixes() { return publicPrefixes; }
    public void setPublicPrefixes(List<String> publicPrefixes) { this.publicPrefixes = publicPrefixes; }

    public String getFallbackRedirectPath() { return fallbackRedirectPath; }
    public void setFallbackRedirectPath(String fallbackRedirectPath) { this.fallbackRedirectPath = fallbackRedirectPath; }

    public String getStaticAssetsPrefix() { return staticAssetsPrefix; }
    public void setStaticAssetsPrefix(String staticAssetsPrefix) { this.staticAssetsPrefix = staticAssetsPrefix; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private boolean historyFallback;
        private boolean preservesPrefix;
        private List<String> backendPrefixes;
        private List<String> publicPrefixes;
        private String fallbackRedirectPath;
        private String staticAssetsPrefix;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder historyFallback(boolean historyFallback) { this.historyFallback = historyFallback; return this; }
        public Builder preservesPrefix(boolean preservesPrefix) { this.preservesPrefix = preservesPrefix; return this; }
        public Builder backendPrefixes(List<String> backendPrefixes) { this.backendPrefixes = backendPrefixes; return this; }
        public Builder publicPrefixes(List<String> publicPrefixes) { this.publicPrefixes = publicPrefixes; return this; }
        public Builder fallbackRedirectPath(String fallbackRedirectPath) { this.fallbackRedirectPath = fallbackRedirectPath; return this; }
        public Builder staticAssetsPrefix(String staticAssetsPrefix) { this.staticAssetsPrefix = staticAssetsPrefix; return this; }

        public RoutingContract build() {
            return new RoutingContract(serviceId, historyFallback, preservesPrefix, backendPrefixes, publicPrefixes, fallbackRedirectPath, staticAssetsPrefix);
        }
    }
}
