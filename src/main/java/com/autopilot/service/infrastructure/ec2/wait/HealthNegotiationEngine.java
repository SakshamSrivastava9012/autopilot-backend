package com.autopilot.service.infrastructure.ec2.wait;

/**
 * Universal Health Negotiation Engine.
 * Determines the health check strategy without hardcoding framework endpoints.
 *
 * Priority order:
 *   1. Docker HEALTHCHECK (if configured)
 *   2. Manifest-specified endpoint
 *   3. HTTP root (/)
 *   4. TCP only
 *   5. PID only
 *   6. Container running
 *
 * @since V5.1
 */
public final class HealthNegotiationEngine {

    private HealthNegotiationEngine() {}

    public static final String DOCKER_HEALTHCHECK = "DOCKER_HEALTHCHECK";
    public static final String MANIFEST_ENDPOINT = "MANIFEST_ENDPOINT";
    public static final String HTTP_ROOT = "HTTP_ROOT";
    public static final String TCP = "TCP";
    public static final String PID_ONLY = "PID_ONLY";
    public static final String CONTAINER_RUNNING = "CONTAINER_RUNNING";

    public record NegotiatedHealth(String strategy, String path) {}

    /**
     * Negotiate health check strategy from container state and configuration.
     *
     * @param snapshot   Current container state
     * @param healthPath Manifest-configured health path (may be null or "/")
     * @param protocol   Configured protocol (HTTP/HTTPS/TCP/DB_PING)
     * @param hostPort   Host port for HTTP probing
     * @return NegotiatedHealth with strategy and path
     */
    public static NegotiatedHealth negotiate(
            ContainerStateSnapshot snapshot,
            String healthPath,
            String protocol,
            int hostPort
    ) {
        // Priority 1: Docker HEALTHCHECK
        if (snapshot != null && snapshot.hasHealthCheck()) {
            return new NegotiatedHealth(DOCKER_HEALTHCHECK, "/");
        }

        // Priority 2: Manifest-specified endpoint
        if (healthPath != null && !healthPath.isBlank() && !"/".equals(healthPath)) {
            return new NegotiatedHealth(MANIFEST_ENDPOINT, healthPath);
        }

        // Priority 3: HTTP root (for HTTP/HTTPS protocols or common web ports)
        if (isHttpProtocol(protocol) || isWebPort(hostPort)) {
            return new NegotiatedHealth(HTTP_ROOT, "/");
        }

        // Priority 4: TCP only
        if ("TCP".equalsIgnoreCase(protocol)) {
            return new NegotiatedHealth(TCP, "/");
        }

        // Priority 5: Default to TCP
        return new NegotiatedHealth(TCP, "/");
    }

    private static boolean isHttpProtocol(String protocol) {
        return protocol != null &&
                (protocol.equalsIgnoreCase("HTTP") || protocol.equalsIgnoreCase("HTTPS"));
    }

    private static boolean isWebPort(int port) {
        return port == 80 || port == 443 || port == 3000 || port == 8080
                || port == 8000 || port == 5000 || port == 4200 || port == 3001;
    }
}
