package com.autopilot.service.deployment.runtime.dependency;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContextViolationException;

public class WaitEngine {
    private final RuntimeExecutionContext context;

    public WaitEngine(RuntimeExecutionContext context) {
        if (context == null) {
            throw new RuntimeContextViolationException("RuntimeExecutionContext cannot be null");
        }
        context.validate();
        this.context = context;
    }

    public void waitForReady() {
        System.out.println("⏳ WaitEngine waiting for container: " + context.getContainerName());
    }
}
