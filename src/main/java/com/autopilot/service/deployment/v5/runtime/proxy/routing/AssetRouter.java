package com.autopilot.service.deployment.v5.runtime.proxy.routing;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Routes static assets without scanning repository or rewriting assets.
 *
 * @since V5.4 — ADR-013
 */
@Service
public class AssetRouter {

    private static final List<String> DEFAULT_ASSET_PREFIXES = Collections.unmodifiableList(Arrays.asList(
            "/assets", "/static", "/public", "/_next", "/dist", "/build", "/images", "/favicon.ico"
    ));

    public AssetRoutingTable resolveAssetRoutes() {
        return AssetRoutingTable.builder()
                .assetPrefixes(DEFAULT_ASSET_PREFIXES)
                .cacheImmutable(true)
                .build();
    }

    public static class AssetRoutingTable {
        private List<String> assetPrefixes;
        private boolean cacheImmutable;

        public AssetRoutingTable() {}

        public AssetRoutingTable(List<String> assetPrefixes, boolean cacheImmutable) {
            this.assetPrefixes = assetPrefixes;
            this.cacheImmutable = cacheImmutable;
        }

        public List<String> getAssetPrefixes() { return assetPrefixes; }
        public void setAssetPrefixes(List<String> assetPrefixes) { this.assetPrefixes = assetPrefixes; }

        public boolean isCacheImmutable() { return cacheImmutable; }
        public void setCacheImmutable(boolean cacheImmutable) { this.cacheImmutable = cacheImmutable; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> assetPrefixes;
            private boolean cacheImmutable;

            public Builder assetPrefixes(List<String> assetPrefixes) { this.assetPrefixes = assetPrefixes; return this; }
            public Builder cacheImmutable(boolean cacheImmutable) { this.cacheImmutable = cacheImmutable; return this; }

            public AssetRoutingTable build() {
                return new AssetRoutingTable(assetPrefixes, cacheImmutable);
            }
        }
    }
}
