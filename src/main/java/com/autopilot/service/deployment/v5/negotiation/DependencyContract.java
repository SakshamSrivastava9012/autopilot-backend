package com.autopilot.service.deployment.v5.negotiation;

import java.util.List;
import java.util.Map;

/**
 * Contract describing a single runtime dependency and how it should be provisioned.
 *
 * This contract describes INTENT — it never provisions, connects, or authenticates.
 *
 * @since V5.2 — ADR-005
 */
public class DependencyContract {
    private String dependencyId;
    private String type;                      // MySQL, PostgreSQL, MongoDB, Redis, Kafka, etc.
    private String provider;                  // e.g. "aws_rds", "mongo_atlas", "docker", "neon"
    private String version;                   // e.g. "8.0", "16", "7.2" — or "unknown"

    private String databaseName;
    private String host;
    private int port;
    private String username;
    private String password;                  // Only set if sourced from repository config — never generated
    private String uri;                       // Full connection URI if detected

    private OwnershipType ownership;
    private ProviderPreference provisioningMode;
    private EndpointClassification endpointClassification;

    private boolean tls;
    private String healthStrategy;            // TCP, HTTP, REDIS_PING, MONGO_PING, SQL_QUERY, etc.
    private String migrationStrategy;         // FLYWAY, LIQUIBASE, PRISMA, ALEMBIC, NONE, etc.

    private List<String> runtimeHints;
    private Map<String, String> metadata;

    public DependencyContract() {}

    public DependencyContract(String dependencyId, String type, String provider, String version, String databaseName,
                              String host, int port, String username, String password, String uri, OwnershipType ownership,
                              ProviderPreference provisioningMode, EndpointClassification endpointClassification,
                              boolean tls, String healthStrategy, String migrationStrategy, List<String> runtimeHints,
                              Map<String, String> metadata) {
        this.dependencyId = dependencyId;
        this.type = type;
        this.provider = provider;
        this.version = version;
        this.databaseName = databaseName;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.uri = uri;
        this.ownership = ownership;
        this.provisioningMode = provisioningMode;
        this.endpointClassification = endpointClassification;
        this.tls = tls;
        this.healthStrategy = healthStrategy;
        this.migrationStrategy = migrationStrategy;
        this.runtimeHints = runtimeHints;
        this.metadata = metadata;
    }

    public String getDependencyId() { return dependencyId; }
    public void setDependencyId(String dependencyId) { this.dependencyId = dependencyId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getDatabaseName() { return databaseName; }
    public void setDatabaseName(String databaseName) { this.databaseName = databaseName; }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getUri() { return uri; }
    public void setUri(String uri) { this.uri = uri; }

    public OwnershipType getOwnership() { return ownership; }
    public void setOwnership(OwnershipType ownership) { this.ownership = ownership; }

    public ProviderPreference getProvisioningMode() { return provisioningMode; }
    public void setProvisioningMode(ProviderPreference provisioningMode) { this.provisioningMode = provisioningMode; }

    public EndpointClassification getEndpointClassification() { return endpointClassification; }
    public void setEndpointClassification(EndpointClassification endpointClassification) { this.endpointClassification = endpointClassification; }

    public boolean isTls() { return tls; }
    public void setTls(boolean tls) { this.tls = tls; }

    public String getHealthStrategy() { return healthStrategy; }
    public void setHealthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; }

    public String getMigrationStrategy() { return migrationStrategy; }
    public void setMigrationStrategy(String migrationStrategy) { this.migrationStrategy = migrationStrategy; }

    public List<String> getRuntimeHints() { return runtimeHints; }
    public void setRuntimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String dependencyId;
        private String type;
        private String provider;
        private String version;
        private String databaseName;
        private String host;
        private int port;
        private String username;
        private String password;
        private String uri;
        private OwnershipType ownership;
        private ProviderPreference provisioningMode;
        private EndpointClassification endpointClassification;
        private boolean tls;
        private String healthStrategy;
        private String migrationStrategy;
        private List<String> runtimeHints;
        private Map<String, String> metadata;

        public Builder dependencyId(String dependencyId) { this.dependencyId = dependencyId; return this; }
        public Builder type(String type) { this.type = type; return this; }
        public Builder provider(String provider) { this.provider = provider; return this; }
        public Builder version(String version) { this.version = version; return this; }
        public Builder databaseName(String databaseName) { this.databaseName = databaseName; return this; }
        public Builder host(String host) { this.host = host; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public Builder uri(String uri) { this.uri = uri; return this; }
        public Builder ownership(OwnershipType ownership) { this.ownership = ownership; return this; }
        public Builder provisioningMode(ProviderPreference provisioningMode) { this.provisioningMode = provisioningMode; return this; }
        public Builder endpointClassification(EndpointClassification endpointClassification) { this.endpointClassification = endpointClassification; return this; }
        public Builder tls(boolean tls) { this.tls = tls; return this; }
        public Builder healthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; return this; }
        public Builder migrationStrategy(String migrationStrategy) { this.migrationStrategy = migrationStrategy; return this; }
        public Builder runtimeHints(List<String> runtimeHints) { this.runtimeHints = runtimeHints; return this; }
        public Builder metadata(Map<String, String> metadata) { this.metadata = metadata; return this; }

        public DependencyContract build() {
            return new DependencyContract(dependencyId, type, provider, version, databaseName, host, port, username,
                    password, uri, ownership, provisioningMode, endpointClassification, tls, healthStrategy,
                    migrationStrategy, runtimeHints, metadata);
        }
    }
}
