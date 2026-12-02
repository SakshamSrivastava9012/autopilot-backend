package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.List;

public class DockerRunCommandBuilder {

    public static String buildRunCommand(
        RuntimeExecutionContract contract,
        String imageName,
        String containerName,
        List<String> envFlags,
        int hostPort,
        int containerPort,
        String volumeMapping,
        String stage
    ) {
        // Stage Audit Before
        RuntimeContractAuditor.audit(
            stage,
            "BEFORE",
            contract.getStartupCommand() != null ? String.join(" ", contract.getStartupCommand()) : null,
            contract.getResolvedEntrypoint() != null ? String.join(" ", contract.getResolvedEntrypoint()) : null,
            contract.getResolvedCmd() != null ? String.join(" ", contract.getResolvedCmd()) : null,
            contract.getResolvedExecutable(),
            contract.getWorkingDirectory(),
            contract.getFramework(),
            contract.getPreStartupCommands(),
            contract.getMigrationCommands(),
            contract.getPostStartupCommands()
        );

        // Check for mutation before building
        contract.checkMutation(stage);

        StringBuilder sb = new StringBuilder("docker run -d");
        sb.append(" --name ").append(containerName);
        sb.append(" --network autopilot");
        sb.append(" --restart unless-stopped");
        sb.append(" -p 127.0.0.1:").append(hostPort).append(":").append(containerPort);

        if (volumeMapping != null && !volumeMapping.isBlank()) {
            sb.append(" ").append(volumeMapping);
        }

        for (String flag : envFlags) {
            if (flag != null && !flag.isBlank()) {
                String trimmed = flag.trim();
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx != -1) {
                    String val = trimmed.substring(eqIdx + 1).trim();
                    if (val.equals("''") || val.equals("\"\"") || val.isEmpty()) {
                        continue; // Skip empty variable injection
                    }
                }
                sb.append(" ").append(flag);
            }
        }

        if (contract.getWorkingDirectory() != null && !contract.getWorkingDirectory().isBlank()) {
            sb.append(" -w ").append(contract.getWorkingDirectory());
        }

        sb.append(" ").append(imageName);

        boolean hasOciMetadata = (contract.getResolvedEntrypoint() != null && !contract.getResolvedEntrypoint().isEmpty())
                || (contract.getResolvedCmd() != null && !contract.getResolvedCmd().isEmpty());

        String startupCmd = contract.getStartupCommand() != null ? String.join(" ", contract.getStartupCommand()) : null;
        if (hasOciMetadata) {
            startupCmd = null;
        }
        if (startupCmd != null && !startupCmd.trim().isEmpty()) {
            String cmdLower = startupCmd.toLowerCase();
            List<String> legacyKeywords = List.of(
                "npx serve", "serve -s", "node", "python", "gunicorn", "uvicorn", "java", "dotnet", "php", "rails"
            );
            for (String kw : legacyKeywords) {
                if (cmdLower.contains(kw) && !cmdLower.contains("/usr/local/bin") && !cmdLower.contains("/usr/bin")) {
                    throw new IllegalStateException("Assertion Failed: Post-build run command contains legacy/framework runtime command override: " + startupCmd);
                }
            }
            // Verify it does not contain migration logic or other lifecycle keywords
            verifyNoLifecycleKeywords(startupCmd);
            sb.append(" ").append(startupCmd.trim());
        }

        String finalCmd = sb.toString();

        // Stage Audit After
        RuntimeContractAuditor.audit(
            stage,
            "AFTER",
            contract.getStartupCommand() != null ? String.join(" ", contract.getStartupCommand()) : null,
            contract.getResolvedEntrypoint() != null ? String.join(" ", contract.getResolvedEntrypoint()) : null,
            contract.getResolvedCmd() != null ? String.join(" ", contract.getResolvedCmd()) : null,
            contract.getResolvedExecutable(),
            contract.getWorkingDirectory(),
            contract.getFramework(),
            contract.getPreStartupCommands(),
            contract.getMigrationCommands(),
            contract.getPostStartupCommands()
        );

        return finalCmd;
    }

    private static void verifyNoLifecycleKeywords(String cmd) {
        String lower = cmd.toLowerCase();
        if (lower.contains("migrate") || lower.contains("collectstatic") || lower.contains("flyway")
                || lower.contains("prisma") || lower.contains("artisan migrate") || lower.contains("db:migrate")
                || lower.contains("liquibase") || lower.contains("seed")) {
            throw new IllegalStateException("Assertion Failed: Docker run command contains migration or lifecycle commands! Command: " + cmd);
        }
    }
}
