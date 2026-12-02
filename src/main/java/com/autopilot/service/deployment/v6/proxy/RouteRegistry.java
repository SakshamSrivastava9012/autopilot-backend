package com.autopilot.service.deployment.v6.proxy;

import com.autopilot.dto.RouteDescriptor;
import java.util.*;

public class RouteRegistry {
    private final Map<String, List<RouteDescriptor>> registry = new LinkedHashMap<>();

    public void register(String serviceId, RouteDescriptor route) {
        if (serviceId == null || route == null) {
            throw new IllegalArgumentException("ServiceId and RouteDescriptor cannot be null");
        }
        registry.computeIfAbsent(serviceId, k -> new ArrayList<>()).add(route);
    }

    public Map<String, List<RouteDescriptor>> getRegistry() {
        return Collections.unmodifiableMap(registry);
    }

    public List<RouteDescriptor> getAllRoutes() {
        List<RouteDescriptor> all = new ArrayList<>();
        for (List<RouteDescriptor> routes : registry.values()) {
            all.addAll(routes);
        }
        return all;
    }

    public void validateConstraints(boolean isFullStack) {
        if (isFullStack) {
            long frontendCount = 0;
            long backendCount = 0;
            for (List<RouteDescriptor> routes : registry.values()) {
                for (RouteDescriptor r : routes) {
                    if (isFrontendRoute(r)) {
                        frontendCount++;
                    } else {
                        backendCount++;
                    }
                }
            }
            if (frontendCount != 1 || backendCount != 1) {
                throw new IllegalStateException("Validation failed: Full-stack deployment must have exactly one frontend route and one backend route registered. Registered Frontends: " + frontendCount + ", Backends: " + backendCount);
            }
        }
    }

    public static boolean isFrontendRoute(RouteDescriptor r) {
        // Frontends are non-stripPrefix or specifically marked as websocket=false and protocol=HTTP
        return !r.isStripPrefix() && !r.isWebsocket();
    }
}
