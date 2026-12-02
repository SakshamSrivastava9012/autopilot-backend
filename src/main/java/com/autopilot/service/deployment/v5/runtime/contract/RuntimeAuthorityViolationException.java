package com.autopilot.service.deployment.v5.runtime.contract;

public class RuntimeAuthorityViolationException extends RuntimeException {
    public RuntimeAuthorityViolationException(String message) {
        super(message);
    }
}
