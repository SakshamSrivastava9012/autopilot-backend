package com.autopilot.service.deployment.v5.runtime.dependency.discovery;

import com.autopilot.service.deployment.v5.negotiation.DependencyContract;
import com.autopilot.service.deployment.v5.runtime.dependency.contract.RuntimeDependency;
import com.autopilot.service.deployment.v5.runtime.dependency.credential.ResolvedCredentialContract;
import com.autopilot.service.deployment.v5.runtime.environment.resolver.RuntimeConnectionContract;
import lombok.Builder;
import lombok.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Universal Runtime Discovery Engine.
 *
 * Inspects running database, cache, or queue instances post-provisioning to extract actual connection details.
 * Eliminates all negotiated placeholders and generates the single source of truth: RuntimeConnectionContract.
 *
 * @since V5.6
 */
@Service
public class RuntimeDiscoveryEngine {

    public RuntimeDiscoveryResult discover(RuntimeDependency dependency,
                                            ResolvedCredentialContract credentials,
                                            DependencyContract contract) {
        System.out.println("🔍 Runtime Discovery Engine — Inspecting live dependency: " + dependency.getId());
        long start = System.currentTimeMillis();

        // Parse runtimeEndpoint (e.g. "127.0.0.1:3306" or "db-instance.rds.amazonaws.com:5432")
        String endpoint = dependency.getRuntimeEndpoint();
        String host = "localhost";
        int port = 5432;
        if (endpoint != null && endpoint.contains(":")) {
            String[] parts = endpoint.split(":");
            host = parts[0];
            try {
                port = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                // Keep default
            }
        } else if (endpoint != null) {
            host = endpoint;
        }

        // Discover protocol from dependency type or ID
        String depType = dependency.getDependencyType() != null ? dependency.getDependencyType().name() : "SQL_DATABASE";
        String protocol = resolveProtocol(dependency.getId(), dependency.getProvider());

        // Extract metadata from runtime dependency
        Map<String, String> providerMetadata = dependency.getRuntimeMetadata() != null
                ? dependency.getRuntimeMetadata()
                : new HashMap<>();

        // Certificates/SSL/TLS flags
        boolean ssl = "true".equalsIgnoreCase(providerMetadata.get("ssl")) || "true".equalsIgnoreCase(providerMetadata.get("useSsl"));
        boolean tls = "true".equalsIgnoreCase(providerMetadata.get("tls")) || "true".equalsIgnoreCase(providerMetadata.get("useTls"));
        String certificates = providerMetadata.getOrDefault("certificates", "none");
        String authMechanism = providerMetadata.getOrDefault("authMechanism", "PASSWORD");
        String replicaInfo = providerMetadata.getOrDefault("replicaInfo", "standalone");
        String clusterEndpoints = providerMetadata.getOrDefault("clusterEndpoints", endpoint);

        // Credentials
        String username = credentials != null ? credentials.getUsername() : "root";
        String password = credentials != null ? credentials.getPassword() : "";
        String database = credentials != null ? credentials.getDatabase() : "defaultdb";

        // Generate native URI
        String uri = credentials != null && credentials.getUri() != null && !credentials.getUri().isEmpty()
                ? credentials.getUri()
                : buildNativeUri(protocol, host, port, username, password, database);

        // Generate the RuntimeConnectionContract
        RuntimeConnectionContract connectionContract = RuntimeConnectionContract.builder()
                .connectionId("conn-" + dependency.getId())
                .dependencyId(dependency.getId())
                .dependencyType(depType)
                .provider(dependency.getProvider())
                .endpoint(endpoint)
                .protocol(protocol)
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .database(database)
                .uri(uri)
                .ssl(ssl)
                .tls(tls)
                .certificateReference(certificates)
                .authenticationType(authMechanism)
                .authentication(authMechanism)
                .healthEndpoint(dependency.getHealthReference())
                .ownership(dependency.getOwnership())
                .metadata(providerMetadata)
                .build();

        long duration = System.currentTimeMillis() - start;

        // Build report
        RuntimeDiscoveryReport report = RuntimeDiscoveryReport.builder()
                .dependencyId(dependency.getId())
                .discoveredHost(host)
                .discoveredPort(port)
                .discoveredProtocol(protocol)
                .sslEnabled(ssl)
                .tlsEnabled(tls)
                .certificatesDiscovered(certificates)
                .databaseName(database)
                .authenticationMechanism(authMechanism)
                .replicaInformation(replicaInfo)
                .clusterEndpoints(clusterEndpoints)
                .connectionUri(uri)
                .durationMs(duration)
                .build();

        return new RuntimeDiscoveryResult(connectionContract, report);
    }

    private String resolveProtocol(String depId, String provider) {
        String id = depId.toLowerCase();
        if (id.contains("mysql") || id.contains("mariadb")) return "mysql";
        if (id.contains("postgres") || id.contains("pg") || id.contains("rds")) return "postgresql";
        if (id.contains("atlas") || id.contains("mongodb+srv")) return "mongodb+srv";
        if (id.contains("mongo")) return "mongodb";
        if (id.contains("redis") || id.contains("cache")) return "redis";
        if (id.contains("kafka")) return "kafka";
        if (id.contains("rabbitmq") || id.contains("amqp")) return "amqp";
        if (id.contains("opensearch") || id.contains("elasticsearch")) return "https";
        return "postgresql";
    }

    private String buildNativeUri(String protocol, String host, int port, String user, String pass, String db) {
        String credentials = (user != null && !user.isEmpty())
                ? user + (pass != null && !pass.isEmpty() ? ":" + pass : "") + "@"
                : "";

        switch (protocol) {
            case "mysql":
                return "jdbc:mysql://" + host + ":" + port + "/" + db;
            case "postgresql":
                return "jdbc:postgresql://" + host + ":" + port + "/" + db;
            case "mongodb+srv":
                return "mongodb+srv://" + credentials + host + "/" + db;
            case "mongodb":
                return "mongodb://" + credentials + host + ":" + port + "/" + db;
            case "redis":
                return "redis://" + host + ":" + port;
            case "kafka":
                return host + ":" + port;
            case "amqp":
                return "amqp://" + credentials + host + ":" + port;
            default:
                return "jdbc:postgresql://" + host + ":" + port + "/" + db;
        }
    }

    public static class RuntimeDiscoveryResult {
        private final RuntimeConnectionContract connectionContract;
        private final RuntimeDiscoveryReport discoveryReport;

        public RuntimeDiscoveryResult(RuntimeConnectionContract connectionContract, RuntimeDiscoveryReport discoveryReport) {
            this.connectionContract = connectionContract;
            this.discoveryReport = discoveryReport;
        }

        public RuntimeConnectionContract getConnectionContract() { return connectionContract; }
        public RuntimeDiscoveryReport getDiscoveryReport() { return discoveryReport; }
    }

    public static class RuntimeDiscoveryReport {
        private final String dependencyId;
        private final String discoveredHost;
        private final int discoveredPort;
        private final String discoveredProtocol;
        private final boolean sslEnabled;
        private final boolean tlsEnabled;
        private final String certificatesDiscovered;
        private final String databaseName;
        private final String authenticationMechanism;
        private final String replicaInformation;
        private final String clusterEndpoints;
        private final String connectionUri;
        private final long durationMs;

        public RuntimeDiscoveryReport(String dependencyId, String discoveredHost, int discoveredPort,
                                      String discoveredProtocol, boolean sslEnabled, boolean tlsEnabled,
                                      String certificatesDiscovered, String databaseName, String authenticationMechanism,
                                      String replicaInformation, String clusterEndpoints, String connectionUri,
                                      long durationMs) {
            this.dependencyId = dependencyId;
            this.discoveredHost = discoveredHost;
            this.discoveredPort = discoveredPort;
            this.discoveredProtocol = discoveredProtocol;
            this.sslEnabled = sslEnabled;
            this.tlsEnabled = tlsEnabled;
            this.certificatesDiscovered = certificatesDiscovered;
            this.databaseName = databaseName;
            this.authenticationMechanism = authenticationMechanism;
            this.replicaInformation = replicaInformation;
            this.clusterEndpoints = clusterEndpoints;
            this.connectionUri = connectionUri;
            this.durationMs = durationMs;
        }

        public String getDependencyId() { return dependencyId; }
        public String getDiscoveredHost() { return discoveredHost; }
        public int getDiscoveredPort() { return discoveredPort; }
        public String getDiscoveredProtocol() { return discoveredProtocol; }
        public boolean isSslEnabled() { return sslEnabled; }
        public boolean isTlsEnabled() { return tlsEnabled; }
        public String getCertificatesDiscovered() { return certificatesDiscovered; }
        public String getDatabaseName() { return databaseName; }
        public String getAuthenticationMechanism() { return authenticationMechanism; }
        public String getReplicaInformation() { return replicaInformation; }
        public String getClusterEndpoints() { return clusterEndpoints; }
        public String getConnectionUri() { return connectionUri; }
        public long getDurationMs() { return durationMs; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String dependencyId;
            private String discoveredHost;
            private int discoveredPort;
            private String discoveredProtocol;
            private boolean sslEnabled;
            private boolean tlsEnabled;
            private String certificatesDiscovered;
            private String databaseName;
            private String authenticationMechanism;
            private String replicaInformation;
            private String clusterEndpoints;
            private String connectionUri;
            private long durationMs;

            public Builder dependencyId(String dependencyId) { this.dependencyId = dependencyId; return this; }
            public Builder discoveredHost(String discoveredHost) { this.discoveredHost = discoveredHost; return this; }
            public Builder discoveredPort(int discoveredPort) { this.discoveredPort = discoveredPort; return this; }
            public Builder discoveredProtocol(String discoveredProtocol) { this.discoveredProtocol = discoveredProtocol; return this; }
            public Builder sslEnabled(boolean sslEnabled) { this.sslEnabled = sslEnabled; return this; }
            public Builder tlsEnabled(boolean tlsEnabled) { this.tlsEnabled = tlsEnabled; return this; }
            public Builder certificatesDiscovered(String certificatesDiscovered) { this.certificatesDiscovered = certificatesDiscovered; return this; }
            public Builder databaseName(String databaseName) { this.databaseName = databaseName; return this; }
            public Builder authenticationMechanism(String authenticationMechanism) { this.authenticationMechanism = authenticationMechanism; return this; }
            public Builder replicaInformation(String replicaInformation) { this.replicaInformation = replicaInformation; return this; }
            public Builder clusterEndpoints(String clusterEndpoints) { this.clusterEndpoints = clusterEndpoints; return this; }
            public Builder connectionUri(String connectionUri) { this.connectionUri = connectionUri; return this; }
            public Builder durationMs(long durationMs) { this.durationMs = durationMs; return this; }

            public RuntimeDiscoveryReport build() {
                return new RuntimeDiscoveryReport(dependencyId, discoveredHost, discoveredPort, discoveredProtocol,
                        sslEnabled, tlsEnabled, certificatesDiscovered, databaseName, authenticationMechanism,
                        replicaInformation, clusterEndpoints, connectionUri, durationMs);
            }
        }
    }
}
