package com.autopilot.service.deployment.runtime.dependency;

import java.util.Map;

public class DependencyDescriptor {
    private String type; // PostgreSQL, MySQL, Redis, Kafka, etc.
    private String name;
    private boolean required;
    private boolean optional;

    private String provider; // EXISTING, PLATFORM_MANAGED, DOCKER_RUNTIME, AUTOMATIC
    private String version;
    private String connectionUri; // E.g., mongodb+srv://...
    private Map<String, String> credentials;

    private String network;
    private String healthStrategy;
    private int startupOrder;

    private boolean persistent;
    private boolean shared;
    private String backupPolicy;

    public DependencyDescriptor() {}

    public DependencyDescriptor(String type, String name, boolean required, boolean optional, String provider,
                                String version, String connectionUri, Map<String, String> credentials,
                                String network, String healthStrategy, int startupOrder, boolean persistent,
                                boolean shared, String backupPolicy) {
        this.type = type;
        this.name = name;
        this.required = required;
        this.optional = optional;
        this.provider = provider;
        this.version = version;
        this.connectionUri = connectionUri;
        this.credentials = credentials;
        this.network = network;
        this.healthStrategy = healthStrategy;
        this.startupOrder = startupOrder;
        this.persistent = persistent;
        this.shared = shared;
        this.backupPolicy = backupPolicy;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }

    public boolean isOptional() { return optional; }
    public void setOptional(boolean optional) { this.optional = optional; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getConnectionUri() { return connectionUri; }
    public void setConnectionUri(String connectionUri) { this.connectionUri = connectionUri; }

    public Map<String, String> getCredentials() { return credentials; }
    public void setCredentials(Map<String, String> credentials) { this.credentials = credentials; }

    public String getNetwork() { return network; }
    public void setNetwork(String network) { this.network = network; }

    public String getHealthStrategy() { return healthStrategy; }
    public void setHealthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; }

    public int getStartupOrder() { return startupOrder; }
    public void setStartupOrder(int startupOrder) { this.startupOrder = startupOrder; }

    public boolean isPersistent() { return persistent; }
    public void setPersistent(boolean persistent) { this.persistent = persistent; }

    public boolean isShared() { return shared; }
    public void setShared(boolean shared) { this.shared = shared; }

    public String getBackupPolicy() { return backupPolicy; }
    public void setBackupPolicy(String backupPolicy) { this.backupPolicy = backupPolicy; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String type;
        private String name;
        private boolean required;
        private boolean optional;
        private String provider;
        private String version;
        private String connectionUri;
        private Map<String, String> credentials;
        private String network;
        private String healthStrategy;
        private int startupOrder;
        private boolean persistent;
        private boolean shared;
        private String backupPolicy;

        public Builder type(String type) { this.type = type; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder required(boolean required) { this.required = required; return this; }
        public Builder optional(boolean optional) { this.optional = optional; return this; }
        public Builder provider(String provider) { this.provider = provider; return this; }
        public Builder version(String version) { this.version = version; return this; }
        public Builder connectionUri(String connectionUri) { this.connectionUri = connectionUri; return this; }
        public Builder credentials(Map<String, String> credentials) { this.credentials = credentials; return this; }
        public Builder network(String network) { this.network = network; return this; }
        public Builder healthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; return this; }
        public Builder startupOrder(int startupOrder) { this.startupOrder = startupOrder; return this; }
        public Builder persistent(boolean persistent) { this.persistent = persistent; return this; }
        public Builder shared(boolean shared) { this.shared = shared; return this; }
        public Builder backupPolicy(String backupPolicy) { this.backupPolicy = backupPolicy; return this; }

        public DependencyDescriptor build() {
            return new DependencyDescriptor(type, name, required, optional, provider, version, connectionUri,
                    credentials, network, healthStrategy, startupOrder, persistent, shared, backupPolicy);
        }
    }
}
