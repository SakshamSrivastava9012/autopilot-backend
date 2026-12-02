package com.autopilot.service.deployment.v5.runtime.startup;

public enum ShutdownStrategy {
    SIGTERM, SIGKILL, GRACEFUL, GENERIC
}
