package com.autopilot.service.deployment.v5.runtime.preparation;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;

public interface PreparationModule {
    /**
     * Returns true if this preparation module supports the current deployment context.
     */
    boolean supports(RuntimeExecutionContract contract, String sqlitePath);

    /**
     * Appends POSIX-compliant shell commands for this module to the script builder.
     */
    void appendPrepareCommands(StringBuilder script, RuntimeExecutionContract contract, String sqlitePath);
}
