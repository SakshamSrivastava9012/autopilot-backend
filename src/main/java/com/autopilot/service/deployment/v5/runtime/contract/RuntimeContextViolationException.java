package com.autopilot.service.deployment.v5.runtime.contract;

public class RuntimeContextViolationException extends RuntimeException {
    public RuntimeContextViolationException(String message) {
        super(message);
    }
}
