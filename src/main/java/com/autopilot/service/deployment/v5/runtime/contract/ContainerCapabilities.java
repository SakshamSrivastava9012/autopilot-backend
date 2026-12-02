package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.Set;

public final class ContainerCapabilities {
    private final Set<String> capabilities;

    public ContainerCapabilities(Set<String> capabilities) {
        this.capabilities = capabilities != null ? Set.copyOf(capabilities) : Set.of();
    }

    public Set<String> getCapabilities() {
        return capabilities;
    }

    public boolean has(String capability) {
        return capabilities.contains(capability);
    }

    @Override
    public String toString() {
        return capabilities.toString();
    }
}
