package com.autopilot.graph;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a directed dependency edge between two services identified by serviceId.
 */
public class RepositoryEdge {
    private final String sourceServiceId;
    private final String targetServiceId;
    private final DependencyType dependencyType;
    private final boolean required;
    private final Map<String, String> metadata;

    public RepositoryEdge(String sourceServiceId, String targetServiceId, DependencyType dependencyType, boolean required, Map<String, String> metadata) {
        this.sourceServiceId = sourceServiceId;
        this.targetServiceId = targetServiceId;
        this.dependencyType = dependencyType;
        this.required = required;
        this.metadata = metadata;
    }

    public String getSourceServiceId() { return sourceServiceId; }
    public String getTargetServiceId() { return targetServiceId; }
    public DependencyType getDependencyType() { return dependencyType; }
    public boolean isRequired() { return required; }

    public Map<String, String> getMetadata() {
        return metadata != null ? Collections.unmodifiableMap(metadata) : Collections.emptyMap();
    }

    public static Builder builder() { return new Builder(); }

    public Builder toBuilder() {
        return new Builder()
                .sourceServiceId(this.sourceServiceId)
                .targetServiceId(this.targetServiceId)
                .dependencyType(this.dependencyType)
                .required(this.required)
                .metadata(this.metadata);
    }

    public static class Builder {
        private String sourceServiceId;
        private String targetServiceId;
        private DependencyType dependencyType;
        private boolean required;
        private Map<String, String> metadata;

        public Builder sourceServiceId(String sourceServiceId) { this.sourceServiceId = sourceServiceId; return this; }
        public Builder targetServiceId(String targetServiceId) { this.targetServiceId = targetServiceId; return this; }
        public Builder dependencyType(DependencyType dependencyType) { this.dependencyType = dependencyType; return this; }
        public Builder required(boolean required) { this.required = required; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        public RepositoryEdge build() {
            return new RepositoryEdge(sourceServiceId, targetServiceId, dependencyType, required, metadata);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RepositoryEdge edge = (RepositoryEdge) o;
        return required == edge.required &&
                Objects.equals(sourceServiceId, edge.sourceServiceId) &&
                Objects.equals(targetServiceId, edge.targetServiceId) &&
                dependencyType == edge.dependencyType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceServiceId, targetServiceId, dependencyType, required);
    }
}
