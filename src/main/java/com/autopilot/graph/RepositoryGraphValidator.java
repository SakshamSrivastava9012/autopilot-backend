package com.autopilot.graph;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Validates repository graph topology and integrity.
 */
@Component
public class RepositoryGraphValidator {

    public GraphValidationReport validate(RepositoryGraph graph) {
        List<GraphValidationError> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (graph == null) {
            errors.add(GraphValidationError.builder()
                    .errorCode("NULL_GRAPH")
                    .message("RepositoryGraph is null")
                    .build());
            return GraphValidationReport.builder().valid(false).errors(errors).warnings(warnings).build();
        }

        List<RepositoryNode> nodes = graph.getNodes();
        List<RepositoryEdge> edges = graph.getEdges();

        // 1. Validate Service IDs
        Set<String> seenIds = new HashSet<>();
        for (RepositoryNode node : nodes) {
            if (node.getServiceId() == null || node.getServiceId().trim().isEmpty()) {
                errors.add(GraphValidationError.builder()
                        .errorCode("MISSING_SERVICE_ID")
                        .serviceId(node.getServiceId())
                        .message("Service node has null or blank serviceId")
                        .build());
            } else if (!seenIds.add(node.getServiceId())) {
                errors.add(GraphValidationError.builder()
                        .errorCode("DUPLICATE_SERVICE_ID")
                        .serviceId(node.getServiceId())
                        .message("Duplicate serviceId detected in graph: " + node.getServiceId())
                        .build());
            }
        }

        // 2. Validate Edges & Broken References & Self Dependencies
        for (RepositoryEdge edge : edges) {
            String source = edge.getSourceServiceId();
            String target = edge.getTargetServiceId();

            if (source == null || !seenIds.contains(source)) {
                errors.add(GraphValidationError.builder()
                        .errorCode("BROKEN_SOURCE_REFERENCE")
                        .serviceId(source)
                        .message("Edge references non-existent source serviceId: " + source)
                        .build());
            }
            if (target == null || !seenIds.contains(target)) {
                errors.add(GraphValidationError.builder()
                        .errorCode("BROKEN_TARGET_REFERENCE")
                        .serviceId(target)
                        .message("Edge references non-existent target serviceId: " + target)
                        .build());
            }
            if (source != null && source.equals(target)) {
                errors.add(GraphValidationError.builder()
                        .errorCode("SELF_DEPENDENCY")
                        .serviceId(source)
                        .message("Service cannot depend on itself: " + source)
                        .build());
            }
        }

        // 3. Detect Cycles
        detectCycles(nodes, edges, errors);

        // 4. Validate Startup Order
        Set<Integer> orderSet = new HashSet<>();
        for (RepositoryNode node : nodes) {
            if (node.getStartupOrder() != null && node.getStartupOrder() <= 0) {
                warnings.add("Service " + node.getServiceId() + " has non-positive startup order: " + node.getStartupOrder());
            }
        }

        // 5. Check for Orphan Services (Nodes with zero dependencies and zero dependents when multiple nodes exist)
        if (nodes.size() > 1) {
            Set<String> connected = new HashSet<>();
            for (RepositoryEdge edge : edges) {
                connected.add(edge.getSourceServiceId());
                connected.add(edge.getTargetServiceId());
            }
            for (RepositoryNode node : nodes) {
                if (!connected.contains(node.getServiceId())) {
                    warnings.add("Service " + node.getServiceId() + " (" + node.getDisplayName() + ") is an standalone/orphan node in graph");
                }
            }
        }

        boolean isValid = errors.isEmpty();
        return GraphValidationReport.builder()
                .valid(isValid)
                .errors(errors)
                .warnings(warnings)
                .build();
    }

    private void detectCycles(List<RepositoryNode> nodes, List<RepositoryEdge> edges, List<GraphValidationError> errors) {
        Map<String, List<String>> adj = new HashMap<>();
        for (RepositoryNode n : nodes) {
            adj.put(n.getServiceId(), new ArrayList<>());
        }
        for (RepositoryEdge e : edges) {
            if (adj.containsKey(e.getSourceServiceId())) {
                adj.get(e.getSourceServiceId()).add(e.getTargetServiceId());
            }
        }

        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();

        for (RepositoryNode n : nodes) {
            if (!visited.contains(n.getServiceId())) {
                if (dfsCycle(n.getServiceId(), adj, visited, recStack)) {
                    errors.add(GraphValidationError.builder()
                            .errorCode("CIRCULAR_DEPENDENCY")
                            .serviceId(n.getServiceId())
                            .message("Circular dependency cycle detected starting at serviceId: " + n.getServiceId())
                            .build());
                    break;
                }
            }
        }
    }

    private boolean dfsCycle(String curr, Map<String, List<String>> adj, Set<String> visited, Set<String> recStack) {
        visited.add(curr);
        recStack.add(curr);

        List<String> neighbors = adj.getOrDefault(curr, Collections.emptyList());
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                if (dfsCycle(neighbor, adj, visited, recStack)) return true;
            } else if (recStack.contains(neighbor)) {
                return true;
            }
        }

        recStack.remove(curr);
        return false;
    }
}
