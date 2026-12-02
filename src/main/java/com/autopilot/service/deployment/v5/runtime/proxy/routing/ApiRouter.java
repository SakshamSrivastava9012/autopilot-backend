package com.autopilot.service.deployment.v5.runtime.proxy.routing;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Routes API endpoints (REST, GraphQL, gRPC-web, SSE).
 *
 * @since V5.4 — ADR-013
 */
@Service
public class ApiRouter {

    public ApiRoutingTable resolveApiRoutes(String framework) {
        List<String> apiPrefixes = new ArrayList<>();
        if (framework != null && framework.toLowerCase().contains("spring")) {
            apiPrefixes.add("/api");
            apiPrefixes.add("/actuator");
        } else {
            apiPrefixes.add("/api");
            apiPrefixes.add("/graphql");
        }

        return ApiRoutingTable.builder()
                .apiPrefixes(apiPrefixes)
                .supportsGrpcWeb(false)
                .supportsSse(true)
                .build();
    }

    public static class ApiRoutingTable {
        private List<String> apiPrefixes;
        private boolean supportsGrpcWeb;
        private boolean supportsSse;

        public ApiRoutingTable() {}

        public ApiRoutingTable(List<String> apiPrefixes, boolean supportsGrpcWeb, boolean supportsSse) {
            this.apiPrefixes = apiPrefixes;
            this.supportsGrpcWeb = supportsGrpcWeb;
            this.supportsSse = supportsSse;
        }

        public List<String> getApiPrefixes() { return apiPrefixes; }
        public void setApiPrefixes(List<String> apiPrefixes) { this.apiPrefixes = apiPrefixes; }

        public boolean isSupportsGrpcWeb() { return supportsGrpcWeb; }
        public void setSupportsGrpcWeb(boolean supportsGrpcWeb) { this.supportsGrpcWeb = supportsGrpcWeb; }

        public boolean isSupportsSse() { return supportsSse; }
        public void setSupportsSse(boolean supportsSse) { this.supportsSse = supportsSse; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<String> apiPrefixes;
            private boolean supportsGrpcWeb;
            private boolean supportsSse;

            public Builder apiPrefixes(List<String> apiPrefixes) { this.apiPrefixes = apiPrefixes; return this; }
            public Builder supportsGrpcWeb(boolean supportsGrpcWeb) { this.supportsGrpcWeb = supportsGrpcWeb; return this; }
            public Builder supportsSse(boolean supportsSse) { this.supportsSse = supportsSse; return this; }

            public ApiRoutingTable build() {
                return new ApiRoutingTable(apiPrefixes, supportsGrpcWeb, supportsSse);
            }
        }
    }
}
