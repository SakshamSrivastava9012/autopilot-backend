package com.autopilot.service.deployment.v5.inspection;

import java.util.List;
import java.util.Set;

/**
 * Compatibility contract describing runtime behaviour inferred from inspection.
 * Consumed by reverse proxy and deployment stages — never by patching code.
 *
 * @since V5.3 — ADR-006
 */
public class CompatibilityContract {
    private boolean spaHistoryFallback;       // Requires nginx try_files $uri /index.html
    private boolean ssr;                       // Server-side rendering active
    private boolean prefixPreservation;        // Application expects a base path prefix
    private boolean websocket;                 // Application uses WebSocket connections
    private boolean oauthCallbacks;            // Application has OAuth callback routes
    private boolean imageOptimization;         // Application has image optimization (Next.js, etc.)
    private boolean staticAssets;              // Application serves static assets
    private boolean dynamicRoutes;             // Application has parameterized routes

    private boolean requiresBaseTag;           // HTML <base> tag needed for SPA
    private boolean requiresHistoryFallback;   // SPA client-side routing
    private boolean dynamicImports;            // Uses dynamic import() for code splitting
    private boolean serviceWorker;             // Registers a service worker
    private boolean modulePreload;             // Uses <link rel="modulepreload">

    private Set<String> capabilities;          // Summarized capability set
    private List<String> warnings;

    public CompatibilityContract() {}

    public CompatibilityContract(boolean spaHistoryFallback, boolean ssr, boolean prefixPreservation,
                                 boolean websocket, boolean oauthCallbacks, boolean imageOptimization,
                                 boolean staticAssets, boolean dynamicRoutes, boolean requiresBaseTag,
                                 boolean requiresHistoryFallback, boolean dynamicImports, boolean serviceWorker,
                                 boolean modulePreload, Set<String> capabilities, List<String> warnings) {
        this.spaHistoryFallback = spaHistoryFallback;
        this.ssr = ssr;
        this.prefixPreservation = prefixPreservation;
        this.websocket = websocket;
        this.oauthCallbacks = oauthCallbacks;
        this.imageOptimization = imageOptimization;
        this.staticAssets = staticAssets;
        this.dynamicRoutes = dynamicRoutes;
        this.requiresBaseTag = requiresBaseTag;
        this.requiresHistoryFallback = requiresHistoryFallback;
        this.dynamicImports = dynamicImports;
        this.serviceWorker = serviceWorker;
        this.modulePreload = modulePreload;
        this.capabilities = capabilities;
        this.warnings = warnings;
    }

    public boolean isSpaHistoryFallback() { return spaHistoryFallback; }
    public void setSpaHistoryFallback(boolean spaHistoryFallback) { this.spaHistoryFallback = spaHistoryFallback; }

    public boolean isSsr() { return ssr; }
    public void setSsr(boolean ssr) { this.ssr = ssr; }

    public boolean isPrefixPreservation() { return prefixPreservation; }
    public void setPrefixPreservation(boolean prefixPreservation) { this.prefixPreservation = prefixPreservation; }

    public boolean isWebsocket() { return websocket; }
    public void setWebsocket(boolean websocket) { this.websocket = websocket; }

    public boolean isOauthCallbacks() { return oauthCallbacks; }
    public void setOauthCallbacks(boolean oauthCallbacks) { this.oauthCallbacks = oauthCallbacks; }

    public boolean isImageOptimization() { return imageOptimization; }
    public void setImageOptimization(boolean imageOptimization) { this.imageOptimization = imageOptimization; }

    public boolean isStaticAssets() { return staticAssets; }
    public void setStaticAssets(boolean staticAssets) { this.staticAssets = staticAssets; }

    public boolean isDynamicRoutes() { return dynamicRoutes; }
    public void setDynamicRoutes(boolean dynamicRoutes) { this.dynamicRoutes = dynamicRoutes; }

    public boolean isRequiresBaseTag() { return requiresBaseTag; }
    public void setRequiresBaseTag(boolean requiresBaseTag) { this.requiresBaseTag = requiresBaseTag; }

    public boolean isRequiresHistoryFallback() { return requiresHistoryFallback; }
    public void setRequiresHistoryFallback(boolean requiresHistoryFallback) { this.requiresHistoryFallback = requiresHistoryFallback; }

    public boolean isDynamicImports() { return dynamicImports; }
    public void setDynamicImports(boolean dynamicImports) { this.dynamicImports = dynamicImports; }

    public boolean isServiceWorker() { return serviceWorker; }
    public void setServiceWorker(boolean serviceWorker) { this.serviceWorker = serviceWorker; }

    public boolean isModulePreload() { return modulePreload; }
    public void setModulePreload(boolean modulePreload) { this.modulePreload = modulePreload; }

    public Set<String> getCapabilities() { return capabilities; }
    public void setCapabilities(Set<String> capabilities) { this.capabilities = capabilities; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean spaHistoryFallback;
        private boolean ssr;
        private boolean prefixPreservation;
        private boolean websocket;
        private boolean oauthCallbacks;
        private boolean imageOptimization;
        private boolean staticAssets;
        private boolean dynamicRoutes;
        private boolean requiresBaseTag;
        private boolean requiresHistoryFallback;
        private boolean dynamicImports;
        private boolean serviceWorker;
        private boolean modulePreload;
        private Set<String> capabilities;
        private List<String> warnings;

        public Builder spaHistoryFallback(boolean spaHistoryFallback) { this.spaHistoryFallback = spaHistoryFallback; return this; }
        public Builder ssr(boolean ssr) { this.ssr = ssr; return this; }
        public Builder prefixPreservation(boolean prefixPreservation) { this.prefixPreservation = prefixPreservation; return this; }
        public Builder websocket(boolean websocket) { this.websocket = websocket; return this; }
        public Builder oauthCallbacks(boolean oauthCallbacks) { this.oauthCallbacks = oauthCallbacks; return this; }
        public Builder imageOptimization(boolean imageOptimization) { this.imageOptimization = imageOptimization; return this; }
        public Builder staticAssets(boolean staticAssets) { this.staticAssets = staticAssets; return this; }
        public Builder dynamicRoutes(boolean dynamicRoutes) { this.dynamicRoutes = dynamicRoutes; return this; }
        public Builder requiresBaseTag(boolean requiresBaseTag) { this.requiresBaseTag = requiresBaseTag; return this; }
        public Builder requiresHistoryFallback(boolean requiresHistoryFallback) { this.requiresHistoryFallback = requiresHistoryFallback; return this; }
        public Builder dynamicImports(boolean dynamicImports) { this.dynamicImports = dynamicImports; return this; }
        public Builder serviceWorker(boolean serviceWorker) { this.serviceWorker = serviceWorker; return this; }
        public Builder modulePreload(boolean modulePreload) { this.modulePreload = modulePreload; return this; }
        public Builder capabilities(Set<String> capabilities) { this.capabilities = capabilities; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }

        public CompatibilityContract build() {
            return new CompatibilityContract(spaHistoryFallback, ssr, prefixPreservation, websocket, oauthCallbacks,
                    imageOptimization, staticAssets, dynamicRoutes, requiresBaseTag, requiresHistoryFallback,
                    dynamicImports, serviceWorker, modulePreload, capabilities, warnings);
        }
    }
}
