package com.autopilot.service.deployment.validation;

import com.autopilot.service.deployment.configurer.ImmutableEnvironmentContract;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.Collections;

public class ResolvedDeploymentContract {
    private final Map<String, ImmutableEnvironmentContract> serviceContracts;
    private final Set<String> activeFrameworks;
    private final Set<String> activeDatabases;
    private final Set<String> activeCaches;
    private final List<com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor> dependencies;

    public ResolvedDeploymentContract(
            Map<String, ImmutableEnvironmentContract> serviceContracts,
            Set<String> activeFrameworks,
            Set<String> activeDatabases,
            Set<String> activeCaches) {
        this(serviceContracts, activeFrameworks, activeDatabases, activeCaches, Collections.emptyList());
    }

    public ResolvedDeploymentContract(
            Map<String, ImmutableEnvironmentContract> serviceContracts,
            Set<String> activeFrameworks,
            Set<String> activeDatabases,
            Set<String> activeCaches,
            List<com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor> dependencies) {
        this.serviceContracts = serviceContracts;
        this.activeFrameworks = activeFrameworks;
        this.activeDatabases = activeDatabases;
        this.activeCaches = activeCaches;
        this.dependencies = dependencies != null ? dependencies : Collections.emptyList();
    }

    public Map<String, ImmutableEnvironmentContract> getServiceContracts() {
        return serviceContracts;
    }

    public Set<String> getActiveFrameworks() {
        return activeFrameworks;
    }

    public Set<String> getActiveDatabases() {
        return activeDatabases;
    }

    public Set<String> getActiveCaches() {
        return activeCaches;
    }

    public List<com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor> getDependencies() {
        return dependencies;
    }
}
