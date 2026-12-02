package com.autopilot.service.deployment.v5.runtime.environment.report;

import com.autopilot.service.deployment.v5.runtime.environment.resolver.RuntimeConnectionContract;
import java.util.List;

/**
 * Audit report for negotiated runtime connection contracts.
 *
 * @since V5.6
 */
public class RuntimeConnectionReport {
    private String environmentId;
    private int connectionContractsCount;
    private List<RuntimeConnectionContract> connectionContracts;
    private long generationTimeMs;

    public RuntimeConnectionReport() {}

    public RuntimeConnectionReport(String environmentId, int connectionContractsCount,
                                   List<RuntimeConnectionContract> connectionContracts, long generationTimeMs) {
        this.environmentId = environmentId;
        this.connectionContractsCount = connectionContractsCount;
        this.connectionContracts = connectionContracts;
        this.generationTimeMs = generationTimeMs;
    }

    public String getEnvironmentId() { return environmentId; }
    public void setEnvironmentId(String environmentId) { this.environmentId = environmentId; }

    public int getConnectionContractsCount() { return connectionContractsCount; }
    public void setConnectionContractsCount(int connectionContractsCount) { this.connectionContractsCount = connectionContractsCount; }

    public List<RuntimeConnectionContract> getConnectionContracts() { return connectionContracts; }
    public void setConnectionContracts(List<RuntimeConnectionContract> connectionContracts) { this.connectionContracts = connectionContracts; }

    public long getGenerationTimeMs() { return generationTimeMs; }
    public void setGenerationTimeMs(long generationTimeMs) { this.generationTimeMs = generationTimeMs; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String environmentId;
        private int connectionContractsCount;
        private List<RuntimeConnectionContract> connectionContracts;
        private long generationTimeMs;

        public Builder environmentId(String environmentId) { this.environmentId = environmentId; return this; }
        public Builder connectionContractsCount(int connectionContractsCount) { this.connectionContractsCount = connectionContractsCount; return this; }
        public Builder connectionContracts(List<RuntimeConnectionContract> connectionContracts) { this.connectionContracts = connectionContracts; return this; }
        public Builder generationTimeMs(long generationTimeMs) { this.generationTimeMs = generationTimeMs; return this; }

        public RuntimeConnectionReport build() {
            return new RuntimeConnectionReport(environmentId, connectionContractsCount, connectionContracts, generationTimeMs);
        }
    }
}
