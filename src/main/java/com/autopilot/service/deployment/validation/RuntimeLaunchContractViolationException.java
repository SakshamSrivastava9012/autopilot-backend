package com.autopilot.service.deployment.validation;

public class RuntimeLaunchContractViolationException extends RuntimeException {
    private final String strategyRuntime;
    private final String ociRuntime;
    private final String attemptedCommand;

    public RuntimeLaunchContractViolationException(String strategyRuntime, String ociRuntime, String attemptedCommand, String message) {
        super(String.format("Runtime Launch Contract Violation: strategyRuntime='%s', ociRuntime='%s', attemptedCommand='%s'. Message: %s",
                strategyRuntime, ociRuntime, attemptedCommand, message));
        this.strategyRuntime = strategyRuntime;
        this.ociRuntime = ociRuntime;
        this.attemptedCommand = attemptedCommand;
    }

    public RuntimeLaunchContractViolationException(String message) {
        super(message);
        this.strategyRuntime = "N/A";
        this.ociRuntime = "N/A";
        this.attemptedCommand = "N/A";
    }

    public String getStrategyRuntime() {
        return strategyRuntime;
    }

    public String getOciRuntime() {
        return ociRuntime;
    }

    public String getAttemptedCommand() {
        return attemptedCommand;
    }
}
