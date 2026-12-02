package com.autopilot.service.deployment.production.model;

/**
 * Lifecycle status of a resolved capability.
 */
public enum CapabilityStatus {
    /** The capability was resolved successfully with a production-ready value. */
    RESOLVED,

    /** The capability is required but has not been resolved yet. */
    UNRESOLVED,

    /** The capability is not applicable to this deployment. */
    NOT_APPLICABLE,

    /** The capability was resolved but contains a non-production value. */
    DEVELOPMENT_ONLY
}
