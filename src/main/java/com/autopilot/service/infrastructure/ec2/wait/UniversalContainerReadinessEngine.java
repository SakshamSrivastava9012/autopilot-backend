package com.autopilot.service.infrastructure.ec2.wait;

/**
 * Evaluates container readiness from a {@link ContainerStateSnapshot}
 * using weighted signals. No single signal decides readiness.
 *
 * Signal weights:
 *   Running + PID alive:   +20
 *   TCP port listening:    +20
 *   HTTP success:          +20
 *   Docker HEALTHCHECK:    +20
 *   No crash indicators:   +10
 *   Low restart count:     +10
 *   Total possible:        100
 *   Ready threshold:       70
 *
 * @since V5.1 — Universal Container Readiness Engine
 */
public final class UniversalContainerReadinessEngine {

    private UniversalContainerReadinessEngine() {}

    /**
     * Evaluate readiness from the structured state snapshot and probe results.
     *
     * @param snapshot       Container state from docker inspect
     * @param tcpConnected   Whether TCP connection to the host port succeeded
     * @param portBound      Whether docker port mapping is active
     * @param httpCode       HTTP response code from health probe (-1 if not probed)
     * @param httpOk         Whether the HTTP code matches expected status codes
     * @param strategy       Negotiated health strategy (e.g. HTTP_ROOT, TCP, DOCKER_HEALTHCHECK)
     * @param healthPath     Negotiated health endpoint path
     * @param http5xxCount   Running count of 5xx responses
     * @return ReadinessEvaluation with confidence score and readiness verdict
     */
    public static ReadinessEvaluation evaluate(
            ContainerStateSnapshot snapshot,
            boolean tcpConnected,
            boolean portBound,
            int httpCode,
            boolean httpOk,
            String strategy,
            String healthPath,
            int http5xxCount
    ) {
        if (snapshot == null) {
            return ReadinessEvaluation.notReady("ContainerNotFound");
        }

        int confidence = 0;

        // Signal 1: Running + PID alive (+20)
        if (snapshot.running() && snapshot.pid() > 0) {
            confidence += 20;
        }

        // Signal 2: Port listening (+20)
        if (tcpConnected || portBound) {
            confidence += 20;
        }

        // Signal 3: HTTP or TCP health (+20)
        if (strategy != null && strategy.contains("HTTP")) {
            if (httpOk) confidence += 20;
        } else {
            if (tcpConnected) confidence += 20;
        }

        // Signal 4: Docker HEALTHCHECK (+20)
        if (snapshot.hasHealthCheck()) {
            if (snapshot.isHealthy()) confidence += 20;
        } else {
            // No healthcheck configured — grant this signal if running
            if (snapshot.running()) confidence += 20;
        }

        // Signal 5: No crash indicators (+10)
        if (!snapshot.oomKilled() && snapshot.exitCode() == 0) {
            confidence += 10;
        }

        // Signal 6: Stable restart count (+10)
        if (snapshot.restartCount() <= 1) {
            confidence += 10;
        }

        boolean ready = confidence >= ReadinessEvaluation.READY_THRESHOLD;
        if (http5xxCount > 2) {
            ready = false;
        }

        // Classification for diagnostics
        String classification;
        if (ready) {
            classification = "READY";
        } else if (!snapshot.running()) {
            classification = "NOT_RUNNING";
        } else if (!tcpConnected && !portBound) {
            classification = "PORT_NOT_BOUND";
        } else if (http5xxCount > 2) {
            classification = "HTTP_5XX";
        } else {
            classification = "STARTING";
        }

        return new ReadinessEvaluation(
                confidence, ready, strategy != null ? strategy : "UNKNOWN",
                healthPath != null ? healthPath : "/",
                httpCode, tcpConnected, portBound, classification
        );
    }
}
