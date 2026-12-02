package com.autopilot.graph.detector;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.DependencyType;
import com.autopilot.graph.RepositoryEdge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dependency detector for Spring Boot applications.
 */
@Component
public class SpringDependencyDetector implements DependencyDetector {

    @Override
    public boolean supports(ServiceConfig config) {
        if (config == null || config.getFramework() == null) return false;
        String fw = config.getFramework().toLowerCase();
        return fw.contains("spring") || fw.contains("java");
    }

    @Override
    public List<RepositoryEdge> detectDependencies(ServiceConfig source, List<ServiceConfig> allServices) {
        List<RepositoryEdge> edges = new ArrayList<>();
        if (source == null || allServices == null) return edges;

        // Detect Database dependency
        if (source.getRequiresDatabase() != null && !source.getRequiresDatabase().isBlank()) {
            for (ServiceConfig target : allServices) {
                if (!target.getServiceId().equals(source.getServiceId())) {
                    String targetRole = target.getRole() != null ? target.getRole().toLowerCase() : "";
                    if (targetRole.contains("database") || targetRole.contains("db") || target.getFramework().toLowerCase().contains("postgres") || target.getFramework().toLowerCase().contains("mysql")) {
                        edges.add(RepositoryEdge.builder()
                                .sourceServiceId(source.getServiceId())
                                .targetServiceId(target.getServiceId())
                                .dependencyType(DependencyType.DATABASE)
                                .required(true)
                                .metadata(Map.of("detectedBy", "SpringDependencyDetector", "databaseType", source.getRequiresDatabase()))
                                .build());
                    }
                }
            }
        }

        return edges;
    }
}
