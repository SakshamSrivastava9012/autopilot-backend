package com.autopilot.analyzer.runtime;

import java.util.Set;

public class RuntimeCapabilities {
    private Set<CapabilityType> types;

    public RuntimeCapabilities() {}

    public RuntimeCapabilities(Set<CapabilityType> types) {
        this.types = types;
    }

    public Set<CapabilityType> getTypes() { return types; }
    public void setTypes(Set<CapabilityType> types) { this.types = types; }

    public boolean has(CapabilityType type) {
        return types != null && types.contains(type);
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Set<CapabilityType> types;

        public Builder types(Set<CapabilityType> types) { this.types = types; return this; }

        public RuntimeCapabilities build() {
            return new RuntimeCapabilities(types);
        }
    }
}
