package com.autopilot.graph.detector;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.RepositoryEdge;

import java.util.List;

/**
 * Pluggable detector interface for framework-specific dependency discovery.
 */
public interface DependencyDetector {

    /**
     * Returns true if this detector supports the given service.
     */
    boolean supports(ServiceConfig config);

    /**
     * Detects outgoing dependency edges from source service to other services in the workspace.
     */
    List<RepositoryEdge> detectDependencies(ServiceConfig source, List<ServiceConfig> allServices);
}
