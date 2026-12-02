package com.autopilot.service.deployment.v5.migration.matrix;

import java.util.*;
import org.springframework.stereotype.Service;

/**
 * Maps every legacy component to its V5 single-engine replacement.
 *
 * @since V5.5 — ADR-014
 */
@Service
public class ReplacementMatrix {

    private final List<MappingEntry> mappings;

    public ReplacementMatrix() {
        List<MappingEntry> entries = new ArrayList<>();
        entries.add(new MappingEntry("DeploymentPipelineService", "DeploymentRuntimeEngineV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("HealthCheckService", "HealthNegotiationEngineV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("UniversalNginxGenerator", "ReverseProxyEngineV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("AssetPatcherService", "AssetRouter", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("EnvironmentResolver", "EnvironmentInjectionEngineV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("DeploymentValidationSuite", "RuntimeVerificationPlatformV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        entries.add(new MappingEntry("DependencyProvisionService", "DependencyProvisionEngineV5", "MIGRATED_VIA_ADAPTER", "Target removal: V6.0"));
        this.mappings = Collections.unmodifiableList(entries);
    }

    public List<MappingEntry> getMappings() {
        return mappings;
    }

    public static class MappingEntry {
        private final String legacyComponent;
        private final String v5Replacement;
        private final String migrationStatus;
        private final String removalPlan;

        public MappingEntry(String legacyComponent, String v5Replacement, String migrationStatus, String removalPlan) {
            this.legacyComponent = legacyComponent;
            this.v5Replacement = v5Replacement;
            this.migrationStatus = migrationStatus;
            this.removalPlan = removalPlan;
        }

        public String getLegacyComponent() { return legacyComponent; }
        public String getV5Replacement() { return v5Replacement; }
        public String getMigrationStatus() { return migrationStatus; }
        public String getRemovalPlan() { return removalPlan; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String legacyComponent;
            private String v5Replacement;
            private String migrationStatus;
            private String removalPlan;

            public Builder legacyComponent(String legacyComponent) { this.legacyComponent = legacyComponent; return this; }
            public Builder v5Replacement(String v5Replacement) { this.v5Replacement = v5Replacement; return this; }
            public Builder migrationStatus(String migrationStatus) { this.migrationStatus = migrationStatus; return this; }
            public Builder removalPlan(String removalPlan) { this.removalPlan = removalPlan; return this; }

            public MappingEntry build() {
                return new MappingEntry(legacyComponent, v5Replacement, migrationStatus, removalPlan);
            }
        }
    }
}
