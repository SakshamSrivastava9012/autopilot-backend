package com.autopilot.graph.detector;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.DependencyType;
import com.autopilot.graph.RepositoryEdge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dependency detector for Python (Django / FastAPI / Flask) applications.
 */
@Component
public class PythonDependencyDetector implements DependencyDetector {

    @Override
    public boolean supports(ServiceConfig config) {
        if (config == null || config.getFramework() == null) return false;
        String fw = config.getFramework().toLowerCase();
        String lang = config.getLanguage() != null ? config.getLanguage().toLowerCase() : "";
        return fw.contains("django") || fw.contains("fastapi") || fw.contains("flask") || lang.contains("python");
    }

    @Override
    public List<RepositoryEdge> detectDependencies(ServiceConfig source, List<ServiceConfig> allServices) {
        List<RepositoryEdge> edges = new ArrayList<>();
        if (source == null || allServices == null) return edges;

        if (source.getRequiresDatabase() != null && !source.getRequiresDatabase().isBlank()) {
            for (ServiceConfig target : allServices) {
                if (!target.getServiceId().equals(source.getServiceId())) {
                    String targetRole = target.getRole() != null ? target.getRole().toLowerCase() : "";
                    if (targetRole.contains("database") || targetRole.contains("db")) {
                        edges.add(RepositoryEdge.builder()
                                .sourceServiceId(source.getServiceId())
                                .targetServiceId(target.getServiceId())
                                .dependencyType(DependencyType.DATABASE)
                                .required(true)
                                .metadata(Map.of("detectedBy", "PythonDependencyDetector"))
                                .build());
                    }
                }
            }
        }

        return edges;
    }
}
