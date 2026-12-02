package com.autopilot.graph;

import com.autopilot.analyzer.model.ServiceConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of RepositoryGraphEngine facade.
 */
@Service
public class RepositoryGraphEngineImpl implements RepositoryGraphEngine {

    private final RepositoryGraphBuilder builder;

    @Autowired
    public RepositoryGraphEngineImpl(RepositoryGraphBuilder builder) {
        this.builder = builder;
    }

    @Override
    public RepositoryGraph build(List<ServiceConfig> serviceConfigs) {
        return builder.build(serviceConfigs);
    }
}
