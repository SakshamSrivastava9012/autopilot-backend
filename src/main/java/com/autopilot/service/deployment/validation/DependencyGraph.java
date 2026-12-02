package com.autopilot.service.deployment.validation;

import com.autopilot.graph.RepositoryGraph;
import java.util.Set;

public class DependencyGraph {
    private final RepositoryGraph repositoryGraph;
    private final Set<String> activeServiceIds;

    public DependencyGraph(RepositoryGraph repositoryGraph, Set<String> activeServiceIds) {
        this.repositoryGraph = repositoryGraph;
        this.activeServiceIds = activeServiceIds;
    }

    public RepositoryGraph getRepositoryGraph() {
        return repositoryGraph;
    }

    public Set<String> getActiveServiceIds() {
        return activeServiceIds;
    }

    public boolean isServiceActive(String serviceId) {
        return activeServiceIds != null && activeServiceIds.contains(serviceId);
    }
}
