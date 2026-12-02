package com.autopilot.graph.detector;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.DependencyType;
import com.autopilot.graph.RepositoryEdge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dependency detector for Node.js / React / Next / Express applications.
 */
@Component
public class NodeDependencyDetector implements DependencyDetector {

    @Override
    public boolean supports(ServiceConfig config) {
        if (config == null || config.getFramework() == null) return false;
        String fw = config.getFramework().toLowerCase();
        return fw.contains("react") || fw.contains("node") || fw.contains("express") || fw.contains("next") || fw.contains("vue") || fw.contains("angular");
    }

    @Override
    public List<RepositoryEdge> detectDependencies(ServiceConfig source, List<ServiceConfig> allServices) {
        List<RepositoryEdge> edges = new ArrayList<>();
        if (source == null || allServices == null) return edges;

        String sourceRole = source.getRole() != null ? source.getRole().toLowerCase() : "";
        boolean isFrontend = sourceRole.contains("frontend") || sourceRole.contains("spa") || sourceRole.contains("static");

        if (isFrontend) {
            // Frontend services depend on API/Backend services
            for (ServiceConfig target : allServices) {
                if (!target.getServiceId().equals(source.getServiceId())) {
                    String targetRole = target.getRole() != null ? target.getRole().toLowerCase() : "";
                    if (targetRole.contains("api") || targetRole.contains("backend") || targetRole.contains("service")) {
                        edges.add(RepositoryEdge.builder()
                                .sourceServiceId(source.getServiceId())
                                .targetServiceId(target.getServiceId())
                                .dependencyType(DependencyType.API)
                                .required(true)
                                .metadata(Map.of("detectedBy", "NodeDependencyDetector"))
                                .build());
                    }
                }
            }
        }

        return edges;
    }
}
