package com.autopilot.service.infrastructure.ec2.wait;

/**
 * Universal container failure classification.
 * Structured diagnosis instead of raw docker text.
 *
 * @since V5.1
 */
public enum ContainerFailureClassification {
    MISSING_EXECUTABLE("The configured executable was not found inside the container"),
    BAD_CMD("The CMD instruction produced an invalid command"),
    WRONG_ENTRYPOINT("The ENTRYPOINT does not match the expected runtime"),
    PERMISSION_DENIED("Process was denied permission to execute or bind"),
    MISSING_RUNTIME("The runtime (python/node/java/etc.) is not installed in the image"),
    MISSING_ENVIRONMENT("Required environment variables are missing"),
    DEPENDENCY_INSTALL_FAILURE("Dependency installation (pip/npm/maven) failed during startup"),
    APPLICATION_EXCEPTION("The application threw an unhandled exception during startup"),
    OOM_KILLED("The container was killed by the OOM killer (out of memory)"),
    SEGFAULT("The process received SIGSEGV (segmentation fault)"),
    PORT_BINDING_FAILURE("The application failed to bind to the expected port"),
    HEALTH_TIMEOUT("The health endpoint never became reachable within the timeout"),
    CRASH_LOOP("The container entered a crash-restart loop (3+ restarts)"),
    CONFIGURATION_ERROR("A configuration or settings error prevented startup"),
    CONTAINER_NEVER_CREATED("The container was never created by Docker"),
    HTTP_5XX("The application responded with repeated 5xx errors"),
    UNKNOWN("The failure could not be classified");

    private final String description;

    ContainerFailureClassification(String description) {
        this.description = description;
    }

    public String description() { return description; }

    /**
     * Classify a failure from a ContainerStateSnapshot.
     */
    public static ContainerFailureClassification classify(ContainerStateSnapshot snapshot) {
        if (snapshot == null) return CONTAINER_NEVER_CREATED;
        if (snapshot.oomKilled()) return OOM_KILLED;
        if (snapshot.isCrashLooping()) return CRASH_LOOP;

        int exit = snapshot.exitCode();
        if (exit == 126) return PERMISSION_DENIED;
        if (exit == 127) return MISSING_EXECUTABLE;
        if (exit == 139) return SEGFAULT;
        if (exit == 1) return APPLICATION_EXCEPTION;
        if (exit == 2) return CONFIGURATION_ERROR;

        if (!snapshot.running() && snapshot.pid() == 0) return APPLICATION_EXCEPTION;
        return UNKNOWN;
    }
}
