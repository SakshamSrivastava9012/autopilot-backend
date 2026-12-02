package com.autopilot.service.deployment.runtime.dependency;

import java.net.URI;

public class CredentialContract {
    private String provider; // e.g. MYSQL, POSTGRESQL, MONGO, REDIS, KAFKA, RABBITMQ, ELASTICSEARCH
    private String host;
    private int port;
    private String username;
    private String password;
    private String database;
    private boolean ssl;
    private String uri;
    private String ownership; // PLATFORM_MANAGED, EXISTING_EXTERNAL, DOCKER_RUNTIME, USER_MANAGED
    private String generatedBy;
    private long expiresAt;

    public CredentialContract() {}

    public CredentialContract(String provider, String host, int port, String username, String password,
                              String database, boolean ssl, String uri, String ownership,
                              String generatedBy, long expiresAt) {
        this.provider = provider;
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.database = database;
        this.ssl = ssl;
        this.uri = uri;
        this.ownership = ownership;
        this.generatedBy = generatedBy;
        this.expiresAt = expiresAt;
    }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDatabase() { return database; }
    public void setDatabase(String database) { this.database = database; }

    public boolean isSsl() { return ssl; }
    public void setSsl(boolean ssl) { this.ssl = ssl; }

    public String getUri() { return uri; }
    public void setUri(String uri) { this.uri = uri; }

    public String getOwnership() { return ownership; }
    public void setOwnership(String ownership) { this.ownership = ownership; }

    public String getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }

    public long getExpiresAt() { return expiresAt; }
    public void setExpiresAt(long expiresAt) { this.expiresAt = expiresAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String provider;
        private String host;
        private int port;
        private String username;
        private String password;
        private String database;
        private boolean ssl;
        private String uri;
        private String ownership;
        private String generatedBy;
        private long expiresAt;

        public Builder provider(String provider) { this.provider = provider; return this; }
        public Builder host(String host) { this.host = host; return this; }
        public Builder port(int port) { this.port = port; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder password(String password) { this.password = password; return this; }
        public Builder database(String database) { this.database = database; return this; }
        public Builder ssl(boolean ssl) { this.ssl = ssl; return this; }
        public Builder uri(String uri) { this.uri = uri; return this; }
        public Builder ownership(String ownership) { this.ownership = ownership; return this; }
        public Builder generatedBy(String generatedBy) { this.generatedBy = generatedBy; return this; }
        public Builder expiresAt(long expiresAt) { this.expiresAt = expiresAt; return this; }

        public CredentialContract build() {
            return new CredentialContract(provider, host, port, username, password, database, ssl, uri, ownership, generatedBy, expiresAt);
        }
    }

    public static CredentialContract parseUri(String connectionUri, String provider) {
        if (connectionUri == null) {
            return CredentialContract.builder()
                    .provider(provider.toUpperCase())
                    .host("localhost")
                    .port(8080)
                    .ownership("EXISTING_EXTERNAL")
                    .build();
        }

        String host = "localhost";
        int port = 3306;
        String username = "root";
        String password = "";
        String database = "autopilotdb";
        boolean ssl = false;

        try {
            String cleanUri = connectionUri;
            if (cleanUri.startsWith("jdbc:")) {
                cleanUri = cleanUri.substring(5);
            }
            URI parsed = new URI(cleanUri);
            host = parsed.getHost();
            if (parsed.getPort() != -1) {
                port = parsed.getPort();
            } else {
                if (provider.equalsIgnoreCase("MYSQL")) port = 3306;
                else if (provider.equalsIgnoreCase("POSTGRESQL") || provider.equalsIgnoreCase("POSTGRES")) port = 5432;
                else if (provider.equalsIgnoreCase("MONGO") || provider.equalsIgnoreCase("MONGODB")) port = 27017;
                else if (provider.equalsIgnoreCase("REDIS")) port = 6379;
            }

            String userInfo = parsed.getUserInfo();
            if (userInfo != null && userInfo.contains(":")) {
                String[] parts = userInfo.split(":", 2);
                username = parts[0];
                password = parts[1];
            } else if (userInfo != null) {
                username = userInfo;
            }

            String path = parsed.getPath();
            if (path != null && path.startsWith("/")) {
                database = path.substring(1);
                if (database.contains("?")) {
                    database = database.split("\\?")[0];
                }
            }
            if (connectionUri.contains("ssl=true") || connectionUri.contains("useSSL=true")) {
                ssl = true;
            }
        } catch (Exception ignored) {}

        return CredentialContract.builder()
                .provider(provider.toUpperCase())
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .database(database)
                .ssl(ssl)
                .uri(connectionUri)
                .ownership("EXISTING_EXTERNAL")
                .build();
    }
}
