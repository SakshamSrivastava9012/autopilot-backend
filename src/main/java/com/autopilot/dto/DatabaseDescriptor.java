package com.autopilot.dto;

public class DatabaseDescriptor {
    private String engine; // e.g., POSTGRES, MONGO, MYSQL, SQLITE
    private String provider; // e.g., ATLAS, AWS_RDS, SUPABASE, INTERNAL, LOCAL_VOLUME
    private String connectionString;
    private String username;
    private String password;
    private boolean isExternal;
    private boolean requiresProvisioning;

    // SQLite/V5 volume fields
    private String databaseType;         // e.g. "SQLITE"
    private String persistenceStrategy;  // e.g. "LOCAL_VOLUME"
    private String volumeName;
    private String mountPath;
    private String storageDriver;        // e.g. "local"

    public DatabaseDescriptor() {}

    public DatabaseDescriptor(String engine, String provider, String connectionString, String username,
                              String password, boolean isExternal, boolean requiresProvisioning,
                              String databaseType, String persistenceStrategy, String volumeName,
                              String mountPath, String storageDriver) {
        this.engine = engine;
        this.provider = provider;
        this.connectionString = connectionString;
        this.username = username;
        this.password = password;
        this.isExternal = isExternal;
        this.requiresProvisioning = requiresProvisioning;
        this.databaseType = databaseType;
        this.persistenceStrategy = persistenceStrategy;
        this.volumeName = volumeName;
        this.mountPath = mountPath;
        this.storageDriver = storageDriver;
    }

    public String getEngine() { return engine; }
    public void setEngine(String engine) { this.engine = engine; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getConnectionString() { return connectionString; }
    public void setConnectionString(String connectionString) { this.connectionString = connectionString; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isExternal() { return isExternal; }
    public void setExternal(boolean isExternal) { this.isExternal = isExternal; }

    public boolean isRequiresProvisioning() { return requiresProvisioning; }
    public void setRequiresProvisioning(boolean requiresProvisioning) { this.requiresProvisioning = requiresProvisioning; }

    public String getDatabaseType() { return databaseType; }
    public void setDatabaseType(String databaseType) { this.databaseType = databaseType; }

    public String getPersistenceStrategy() { return persistenceStrategy; }
    public void setPersistenceStrategy(String persistenceStrategy) { this.persistenceStrategy = persistenceStrategy; }

    public String getVolumeName() { return volumeName; }
    public void setVolumeName(String volumeName) { this.volumeName = volumeName; }

    public String getMountPath() { return mountPath; }
    public void setMountPath(String mountPath) { this.mountPath = mountPath; }

    public String getStorageDriver() { return storageDriver; }
    public void setStorageDriver(String storageDriver) { this.storageDriver = storageDriver; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String engine;
        private String provider;
        private String connectionString;
        private String username;
        private String password;
        private boolean isExternal;
        private boolean requiresProvisioning;
        private String databaseType;
        private String persistenceStrategy;
        private String volumeName;
        private String mountPath;
        private String storageDriver;

        public Builder engine(String engine) { this.engine = engine; return this; }
        public Builder provider(String provider) { this.provider = provider; return this; }
        public Builder connectionString(String connectionString) { this.connectionString = connectionString; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public Builder isExternal(boolean isExternal) { this.isExternal = isExternal; return this; }
        public Builder requiresProvisioning(boolean requiresProvisioning) { this.requiresProvisioning = requiresProvisioning; return this; }
        public Builder databaseType(String databaseType) { this.databaseType = databaseType; return this; }
        public Builder persistenceStrategy(String persistenceStrategy) { this.persistenceStrategy = persistenceStrategy; return this; }
        public Builder volumeName(String volumeName) { this.volumeName = volumeName; return this; }
        public Builder mountPath(String mountPath) { this.mountPath = mountPath; return this; }
        public Builder storageDriver(String storageDriver) { this.storageDriver = storageDriver; return this; }

        public DatabaseDescriptor build() {
            return new DatabaseDescriptor(engine, provider, connectionString, username, password, isExternal,
                    requiresProvisioning, databaseType, persistenceStrategy, volumeName, mountPath, storageDriver);
        }
    }
}
