package com.autopilot.service.deployment.v5.runtime.contract;

public class RuntimeContractMutationException extends RuntimeException {
    private final String stage;
    private final String oldValue;
    private final String newValue;
    private final String caller;
    private final String stackTraceStr;

    public RuntimeContractMutationException(String stage, String oldValue, String newValue, String caller, String stackTraceStr) {
        super(String.format("Runtime Contract Mutation Violation in Stage [%s]! Old value: '%s', New value: '%s'. Caller: %s\nStacktrace:\n%s",
                stage, oldValue, newValue, caller, stackTraceStr));
        this.stage = stage;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.caller = caller;
        this.stackTraceStr = stackTraceStr;
    }

    public String getStage() { return stage; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public String getCaller() { return caller; }
    public String getStackTraceStr() { return stackTraceStr; }
}
