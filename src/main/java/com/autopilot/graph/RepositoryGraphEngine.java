package com.autopilot.graph;

import com.autopilot.analyzer.model.ServiceConfig;

import java.util.List;

/**
 * Service engine responsible for building the canonical RepositoryGraph.
 */
public interface RepositoryGraphEngine {
    RepositoryGraph build(List<ServiceConfig> serviceConfigs);
}
