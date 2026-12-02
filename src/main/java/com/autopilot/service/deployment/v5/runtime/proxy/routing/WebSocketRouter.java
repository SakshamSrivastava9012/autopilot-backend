package com.autopilot.service.deployment.v5.runtime.proxy.routing;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Routes WebSocket connections (Upgrade, Connection, HTTP/2, HTTP/3, SSE).
 *
 * @since V5.4 — ADR-013
 */
@Service
public class WebSocketRouter {

    public WebSocketRoutingTable resolveWebSocketRoutes(String framework) {
        List<String> wsPrefixes = new ArrayList<>();
        wsPrefixes.add("/ws");
        wsPrefixes.add("/socket.io");
        wsPrefixes.add("/subscriptions");

        return WebSocketRoutingTable.builder()
                .wsPrefixes(wsPrefixes)
                .upgradeConnectionHeaders(true)
                .build();
    }

    public static class WebSocketRoutingTable {
        private List<String> wsPrefixes;
        private boolean upgradeConnectionHeaders;

        public WebSocketRoutingTable() {}

        public WebSocketRoutingTable(List<String> wsPrefixes, boolean upgradeConnectionHeaders) {
            this.wsPrefixes = wsPrefixes;
            this.upgradeConnectionHeaders = upgradeConnectionHeaders;
        }

        public List<String> getWsPrefixes() { return wsPrefixes; }
        public void setWsPrefixes(List<String> wsPrefixes) { this.wsPrefixes = wsPrefixes; }

        public boolean isUpgradeConnectionHeaders() { return upgradeConnectionHeaders; }
        public void setUpgradeConnectionHeaders(boolean upgradeConnectionHeaders) { this.upgradeConnectionHeaders = upgradeConnectionHeaders; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> wsPrefixes;
            private boolean upgradeConnectionHeaders;

            public Builder wsPrefixes(List<String> wsPrefixes) { this.wsPrefixes = wsPrefixes; return this; }
            public Builder upgradeConnectionHeaders(boolean upgradeConnectionHeaders) { this.upgradeConnectionHeaders = upgradeConnectionHeaders; return this; }

            public WebSocketRoutingTable build() {
                return new WebSocketRoutingTable(wsPrefixes, upgradeConnectionHeaders);
            }
        }
    }
}
