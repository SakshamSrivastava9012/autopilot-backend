package com.autopilot.service.infrastructure.ec2.wait;

/**
 * Weighted readiness evaluation result produced by {@link UniversalContainerReadinessEngine}.
 * Every signal contributes a score. No single signal decides readiness.
 *
 * @since V5.1
 */
public record ReadinessEvaluation(
        int confidence,
        boolean ready,
        String strategy,
        String healthPath,
        int httpCode,
        boolean tcpConnected,
        boolean portBound,
        String classification
) {
    /** Confidence threshold for readiness. */
    public static final int READY_THRESHOLD = 70;

    public static ReadinessEvaluation notReady(String classification) {
        return new ReadinessEvaluation(0, false, "NONE", "/", -1, false, false, classification);
    }
}
