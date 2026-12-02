package com.autopilot.graph;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.detector.DependencyDetector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Builds canonical RepositoryGraph from ServiceConfig list using pluggable detectors.
 */
@Component
public class RepositoryGraphBuilder {

    private final List<DependencyDetector> detectors;
    private final RepositoryGraphValidator validator;

    @Autowired
    public RepositoryGraphBuilder(List<DependencyDetector> detectors, RepositoryGraphValidator validator) {
        this.detectors = detectors != null ? detectors : Collections.emptyList();
        this.validator = validator != null ? validator : new RepositoryGraphValidator();
    }

    public RepositoryGraph build(List<ServiceConfig> serviceConfigs) {
        if (serviceConfigs == null || serviceConfigs.isEmpty()) {
            RepositoryGraph emptyGraph = new RepositoryGraph(Collections.emptyList(), Collections.emptyList());
            return emptyGraph;
        }

        // 1. Create Nodes
        List<RepositoryNode> rawNodes = new ArrayList<>();
        Map<String, ServiceConfig> configMap = new HashMap<>();

        for (ServiceConfig sc : serviceConfigs) {
            String sId = sc.getServiceId();
            if (sId == null || sId.isBlank()) {
                throw new IllegalStateException("ServiceConfig missing canonical serviceId for service: " + sc.getName());
            }
            configMap.put(sId, sc);

            RepositoryNode node = RepositoryNode.builder()
                    .serviceId(sId)
                    .displayName(sc.getDisplayName())
                    .framework(sc.getFramework())
                    .language(sc.getLanguage())
                    .role(sc.getRole())
                    .repositoryRoot(sc.getRepositoryRoot())
                    .dockerContext(sc.getDockerContext())
                    .runtime(sc.getRuntimeVersion())
                    .buildCommand(sc.getBuildCommand())
                    .startCommand(sc.getStartCommand())
                    .healthEndpoint(sc.getHealthContract() != null ? sc.getHealthContract().getCheckPath() : "/health")
                    .containerPort(sc.getPort())
                    .routePrefix(sc.getBasePath())
                    .dependencies(new ArrayList<>())
                    .dependents(new ArrayList<>())
                    .metadata(sc.getStrategyUsed() != null ? Map.of("strategyUsed", sc.getStrategyUsed()) : Collections.emptyMap())
                    .build();
            rawNodes.add(node);
        }

        // 2. Discover Edges using pluggable DependencyDetectors
        List<RepositoryEdge> allEdges = new ArrayList<>();
        Set<String> edgeKeys = new HashSet<>();

        for (ServiceConfig sourceConfig : serviceConfigs) {
            for (DependencyDetector detector : detectors) {
                if (detector.supports(sourceConfig)) {
                    List<RepositoryEdge> detected = detector.detectDependencies(sourceConfig, serviceConfigs);
                    if (detected != null) {
                        for (RepositoryEdge edge : detected) {
                            String key = edge.getSourceServiceId() + "->" + edge.getTargetServiceId() + ":" + edge.getDependencyType();
                            if (edgeKeys.add(key)) {
                                allEdges.add(edge);
                            }
                        }
                    }
                }
            }
        }

        // 3. Map Node dependencies (target serviceIds) and dependents (source serviceIds)
        Map<String, Set<String>> nodeDependenciesMap = new HashMap<>();
        Map<String, Set<String>> nodeDependentsMap = new HashMap<>();

        for (RepositoryNode n : rawNodes) {
            nodeDependenciesMap.put(n.getServiceId(), new HashSet<>());
            nodeDependentsMap.put(n.getServiceId(), new HashSet<>());
        }

        for (RepositoryEdge edge : allEdges) {
            if (nodeDependenciesMap.containsKey(edge.getSourceServiceId())) {
                nodeDependenciesMap.get(edge.getSourceServiceId()).add(edge.getTargetServiceId());
            }
            if (nodeDependentsMap.containsKey(edge.getTargetServiceId())) {
                nodeDependentsMap.get(edge.getTargetServiceId()).add(edge.getSourceServiceId());
            }
        }

        // 4. Compute initial graph to calculate topological startup orders
        RepositoryGraph preliminaryGraph = new RepositoryGraph(rawNodes, allEdges);
        List<RepositoryNode> topologicalOrder;
        try {
            topologicalOrder = preliminaryGraph.topologicalOrder();
        } catch (Exception e) {
            topologicalOrder = rawNodes;
        }

        Map<String, Integer> startupOrderMap = new HashMap<>();
        for (int i = 0; i < topologicalOrder.size(); i++) {
            startupOrderMap.put(topologicalOrder.get(i).getServiceId(), i + 1);
        }

        // 5. Build final immutable Nodes
        List<RepositoryNode> finalNodes = rawNodes.stream().map(node -> {
            String sId = node.getServiceId();
            List<String> deps = new ArrayList<>(nodeDependenciesMap.getOrDefault(sId, Collections.emptySet()));
            List<String> dependents = new ArrayList<>(nodeDependentsMap.getOrDefault(sId, Collections.emptySet()));
            Integer order = startupOrderMap.getOrDefault(sId, 1);

            return node.toBuilder()
                    .dependencies(deps)
                    .dependents(dependents)
                    .startupOrder(order)
                    .build();
        }).collect(Collectors.toList());

        // 6. Create final Graph
        RepositoryGraph finalGraph = new RepositoryGraph(finalNodes, allEdges);

        // 7. Validate Graph Integrity
        GraphValidationReport report = validator.validate(finalGraph);
        if (!report.isValid()) {
            String errStr = report.getErrors().stream()
                    .map(e -> "[" + e.getErrorCode() + "] " + e.getMessage())
                    .collect(Collectors.joining("; "));
            throw new IllegalStateException("RepositoryGraph construction failed validation: " + errStr);
        }

        return finalGraph;
    }
}
