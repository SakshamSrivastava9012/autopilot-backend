package com.autopilot.service.deployment.v5.runtime.proxy.routing;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Resolves application route tables without hardcoded assumptions.
 *
 * @since V5.4 — ADR-013
 */
@Service
public class RouteResolver {

    public ApplicationRouteTable resolveRoutes(String serviceId, List<String> explicitRoutes) {
        List<String> routes = new ArrayList<>();
        routes.add("/");
        if (explicitRoutes != null) {
            routes.addAll(explicitRoutes);
        }

        return ApplicationRouteTable.builder()
                .serviceId(serviceId)
                .primaryRoute("/")
                .additionalRoutes(routes)
                .build();
    }

    public static class ApplicationRouteTable {
        private String serviceId;
        private String primaryRoute;
        private List<String> additionalRoutes;

        public ApplicationRouteTable() {}

        public ApplicationRouteTable(String serviceId, String primaryRoute, List<String> additionalRoutes) {
            this.serviceId = serviceId;
            this.primaryRoute = primaryRoute;
            this.additionalRoutes = additionalRoutes;
        }

        public String getServiceId() { return serviceId; }
        public void setServiceId(String serviceId) { this.serviceId = serviceId; }

        public String getPrimaryRoute() { return primaryRoute; }
        public void setPrimaryRoute(String primaryRoute) { this.primaryRoute = primaryRoute; }

        public List<String> getAdditionalRoutes() { return additionalRoutes; }
        public void setAdditionalRoutes(List<String> additionalRoutes) { this.additionalRoutes = additionalRoutes; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String serviceId;
            private String primaryRoute;
            private List<String> additionalRoutes;

            public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
            public Builder primaryRoute(String primaryRoute) { this.primaryRoute = primaryRoute; return this; }
            public Builder additionalRoutes(List<String> additionalRoutes) { this.additionalRoutes = additionalRoutes; return this; }

            public ApplicationRouteTable build() {
                return new ApplicationRouteTable(serviceId, primaryRoute, additionalRoutes);
            }
        }
    }
}
