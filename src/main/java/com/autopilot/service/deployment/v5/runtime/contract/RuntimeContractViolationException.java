package com.autopilot.service.deployment.v5.runtime.contract;

public class RuntimeContractViolationException extends RuntimeException {
    private final String className;
    private final String methodName;
    private final String generatedCommand;
    private final String expectedExecutable;
    private final String actualExecutable;

    public RuntimeContractViolationException(String className, String methodName, String generatedCommand,
                                             String expectedExecutable, String actualExecutable) {
        super(String.format("Runtime Contract Violation in %s.%s:\n" +
                            "  Generated Command:   %s\n" +
                            "  Expected Executable: %s\n" +
                            "  Actual Executable:   %s",
                className, methodName, generatedCommand, expectedExecutable, actualExecutable));
        this.className = className;
        this.methodName = methodName;
        this.generatedCommand = generatedCommand;
        this.expectedExecutable = expectedExecutable;
        this.actualExecutable = actualExecutable;
    }

    public String getClassName() { return className; }
    public String getMethodName() { return methodName; }
    public String getGeneratedCommand() { return generatedCommand; }
    public String getExpectedExecutable() { return expectedExecutable; }
    public String getActualExecutable() { return actualExecutable; }
}
