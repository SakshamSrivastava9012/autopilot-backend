package com.autopilot.service.deployment.v5.runtime.proxy.routing;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Routes OAuth and authentication callbacks (/login, /oauth, /callback, /auth, /auth/*).
 * Never fails on 302/303 redirects.
 *
 * @since V5.4 — ADR-013
 */
@Service
public class OAuthRouter {

    private static final List<String> OAUTH_PREFIXES = Collections.unmodifiableList(Arrays.asList(
            "/login", "/oauth", "/callback", "/auth", "/auth/*", "/oauth2/*"
    ));

    public OAuthRoutingTable resolveOAuthRoutes() {
        return OAuthRoutingTable.builder()
                .oauthPrefixes(OAUTH_PREFIXES)
                .allow302Redirects(true)
                .build();
    }

    public static class OAuthRoutingTable {
        private List<String> oauthPrefixes;
        private boolean allow302Redirects;

        public OAuthRoutingTable() {}

        public OAuthRoutingTable(List<String> oauthPrefixes, boolean allow302Redirects) {
            this.oauthPrefixes = oauthPrefixes;
            this.allow302Redirects = allow302Redirects;
        }

        public List<String> getOauthPrefixes() { return oauthPrefixes; }
        public void setOauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; }

        public boolean isAllow302Redirects() { return allow302Redirects; }
        public void setAllow302Redirects(boolean allow302Redirects) { this.allow302Redirects = allow302Redirects; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> oauthPrefixes;
            private boolean allow302Redirects;

            public Builder oauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; return this; }
            public Builder allow302Redirects(boolean allow302Redirects) { this.allow302Redirects = allow302Redirects; return this; }

            public OAuthRoutingTable build() {
                return new OAuthRoutingTable(oauthPrefixes, allow302Redirects);
            }
        }
    }
}
