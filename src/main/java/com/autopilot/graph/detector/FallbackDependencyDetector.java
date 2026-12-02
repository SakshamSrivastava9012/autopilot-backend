package com.autopilot.graph.detector;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.DependencyType;
import com.autopilot.graph.RepositoryEdge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Universal fallback dependency detector.
 * Resolves explicit service dependencies specified in ServiceConfig.getDependencies().
 */
@Component
public class FallbackDependencyDetector implements DependencyDetector {

    @Override
    public boolean supports(ServiceConfig config) {
        return true; // Supports all services as baseline fallback
    }

    @Override
    public List<RepositoryEdge> detectDependencies(ServiceConfig source, List<ServiceConfig> allServices) {
        List<RepositoryEdge> edges = new ArrayList<>();
        if (source == null || allServices == null) return edges;

        // Check explicit dependency declarations in ServiceConfig
        if (source.getDependencies() != null && !source.getDependencies().isEmpty()) {
            for (String dep : source.getDependencies()) {
                for (ServiceConfig target : allServices) {
                    if (!target.getServiceId().equals(source.getServiceId())) {
                        if (dep.equalsIgnoreCase(target.getServiceId()) ||
                                dep.equalsIgnoreCase(target.getDisplayName()) ||
                                dep.equalsIgnoreCase(target.getName())) {

                            DependencyType type = inferDependencyType(target);
                            edges.add(RepositoryEdge.builder()
                                    .sourceServiceId(source.getServiceId())
                                    .targetServiceId(target.getServiceId())
                                    .dependencyType(type)
                                    .required(true)
                                    .metadata(Map.of("detectedBy", "FallbackDependencyDetector", "matchedRef", dep))
                                    .build());
                        }
                    }
                }
            }
        }

        return edges;
    }

    private DependencyType inferDependencyType(ServiceConfig target) {
        if (target == null || target.getRole() == null) return DependencyType.UNKNOWN;
        String r = target.getRole().toLowerCase();
        if (r.contains("db") || r.contains("database")) return DependencyType.DATABASE;
        if (r.contains("cache") || r.contains("redis")) return DependencyType.CACHE;
        if (r.contains("queue") || r.contains("rabbit") || r.contains("kafka")) return DependencyType.QUEUE;
        if (r.contains("worker")) return DependencyType.WORKER;
        if (r.contains("api") || r.contains("backend")) return DependencyType.API;
        if (r.contains("graphql")) return DependencyType.GRAPHQL;
        if (r.contains("websocket")) return DependencyType.WEBSOCKET;
        return DependencyType.UNKNOWN;
    }
}
