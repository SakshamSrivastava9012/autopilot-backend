package com.autopilot.graph;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents the immutable canonical repository graph topology.
 */
public class RepositoryGraph {

    private final List<RepositoryNode> nodes;
    private final List<RepositoryEdge> edges;
    private final Map<String, RepositoryNode> nodeMap;

    public RepositoryGraph(List<RepositoryNode> nodes, List<RepositoryEdge> edges) {
        this.nodes = Collections.unmodifiableList(nodes != null ? new ArrayList<>(nodes) : Collections.emptyList());
        this.edges = Collections.unmodifiableList(edges != null ? new ArrayList<>(edges) : Collections.emptyList());

        Map<String, RepositoryNode> map = new HashMap<>();
        for (RepositoryNode n : this.nodes) {
            if (n.getServiceId() != null) {
                map.put(n.getServiceId(), n);
            }
        }
        this.nodeMap = Collections.unmodifiableMap(map);
    }

    public List<RepositoryNode> getNodes() {
        return nodes;
    }

    public List<RepositoryEdge> getEdges() {
        return edges;
    }

    public Map<String, RepositoryNode> getNodeMap() {
        return nodeMap;
    }

    /**
     * Find node by canonical serviceId.
     */
    public Optional<RepositoryNode> findNode(String serviceId) {
        if (serviceId == null) return Optional.empty();
        return Optional.ofNullable(nodeMap.get(serviceId));
    }

    /**
     * Find all nodes that the given serviceId depends on.
     */
    public List<RepositoryNode> findDependencies(String serviceId) {
        if (serviceId == null || !nodeMap.containsKey(serviceId)) {
            return Collections.emptyList();
        }
        return edges.stream()
                .filter(e -> serviceId.equals(e.getSourceServiceId()))
                .map(e -> nodeMap.get(e.getTargetServiceId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Find all nodes that depend on the given serviceId.
     */
    public List<RepositoryNode> findDependents(String serviceId) {
        if (serviceId == null || !nodeMap.containsKey(serviceId)) {
            return Collections.emptyList();
        }
        return edges.stream()
                .filter(e -> serviceId.equals(e.getTargetServiceId()))
                .map(e -> nodeMap.get(e.getSourceServiceId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Returns all outgoing edges from the specified serviceId.
     */
    public List<RepositoryEdge> findOutgoingEdges(String serviceId) {
        if (serviceId == null) return Collections.emptyList();
        return edges.stream()
                .filter(e -> serviceId.equals(e.getSourceServiceId()))
                .collect(Collectors.toList());
    }

    /**
     * Returns all incoming edges to the specified serviceId.
     */
    public List<RepositoryEdge> findIncomingEdges(String serviceId) {
        if (serviceId == null) return Collections.emptyList();
        return edges.stream()
                .filter(e -> serviceId.equals(e.getTargetServiceId()))
                .collect(Collectors.toList());
    }

    /**
     * Computes topological deployment order using Kahn's Algorithm.
     * Independent services (e.g. Database, Cache) come first, followed by dependent services (API, Frontend).
     */
    public List<RepositoryNode> topologicalOrder() {
        Map<String, Integer> dependencyCount = new HashMap<>();
        for (RepositoryNode node : nodes) {
            dependencyCount.put(node.getServiceId(), 0);
        }

        for (RepositoryEdge edge : edges) {
            String source = edge.getSourceServiceId();
            if (dependencyCount.containsKey(source)) {
                dependencyCount.put(source, dependencyCount.get(source) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : dependencyCount.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<RepositoryNode> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String currId = queue.poll();
            RepositoryNode currNode = nodeMap.get(currId);
            if (currNode != null) {
                result.add(currNode);
            }

            // Find services that depend on currId (where targetServiceId == currId)
            for (RepositoryEdge edge : findIncomingEdges(currId)) {
                String source = edge.getSourceServiceId();
                if (dependencyCount.containsKey(source)) {
                    int updated = dependencyCount.get(source) - 1;
                    dependencyCount.put(source, updated);
                    if (updated == 0) {
                        queue.add(source);
                    }
                }
            }
        }

        if (result.size() != nodes.size()) {
            throw new IllegalStateException("Circular dependency detected in graph during topological ordering. Processed: "
                    + result.size() + " out of " + nodes.size() + " nodes.");
        }

        return result;
    }

    /**
     * Validates graph topology using RepositoryGraphValidator.
     */
    public GraphValidationReport validate() {
        return new RepositoryGraphValidator().validate(this);
    }
}
