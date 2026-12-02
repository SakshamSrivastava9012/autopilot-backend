package com.autopilot.service.deployment.v5.runtime.contract;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.PrintWriter;
import java.io.StringWriter;

public class RuntimeContractAuditor {
    private static final Logger log = LoggerFactory.getLogger(RuntimeContractAuditor.class);

    public static void audit(
        String stage,
        String state,
        String startupCommand,
        String entrypoint,
        String cmd,
        String runtimeExecutable,
        String workingDirectory,
        String framework,
        String preStartupCommands,
        String migrationCommands,
        String postStartupCommands
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n[AUDIT] Stage: ").append(stage).append(" (").append(state).append(")\n");
        sb.append("  - startupCommand: ").append(startupCommand).append("\n");
        sb.append("  - entrypoint: ").append(entrypoint).append("\n");
        sb.append("  - cmd: ").append(cmd).append("\n");
        sb.append("  - runtimeExecutable: ").append(runtimeExecutable).append("\n");
        sb.append("  - workingDirectory: ").append(workingDirectory).append("\n");
        sb.append("  - framework: ").append(framework).append("\n");
        sb.append("  - preStartupCommands: ").append(preStartupCommands).append("\n");
        sb.append("  - migrationCommands: ").append(migrationCommands).append("\n");
        sb.append("  - postStartupCommands: ").append(postStartupCommands).append("\n");
        String output = sb.toString();
        log.info("{}", output);
        System.out.print(output);
    }

    public static void assertImmutable(
        String stage,
        String fieldName,
        String oldValue,
        String newValue
    ) {
        if (oldValue != null && !oldValue.equals(newValue)) {
            StringWriter sw = new StringWriter();
            new Throwable().printStackTrace(new PrintWriter(sw));
            throw new RuntimeContractMutationException(stage, oldValue, newValue, "RuntimeContractAuditor", sw.toString());
        }
    }
}
