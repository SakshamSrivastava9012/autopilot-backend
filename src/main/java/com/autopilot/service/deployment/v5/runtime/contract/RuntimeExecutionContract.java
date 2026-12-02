package com.autopilot.service.deployment.v5.runtime.contract;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
public class RuntimeExecutionContract {
    private String resolvedExecutable;
    @Builder.Default
    private List<String> resolvedEntrypoint = new ArrayList<>();
    @Builder.Default
    private List<String> resolvedCmd = new ArrayList<>();
    private String workingDirectory;
    private String startupType;
    private String framework;
    private String runtimeVersion;
    private String migrationCommand;
    private String collectStaticCommand;
    private String cacheWarmupCommand;
    private String healthCommand;
    @Builder.Default
    private List<Integer> exposedPorts = new ArrayList<>();
    @Builder.Default
    private List<String> startupArguments = new ArrayList<>();
    private String applicationRoot;
    @Builder.Default
    private boolean validated = true;

    // Added fields for V5.3 structured phases
    @Builder.Default
    private List<String> imageEntrypoint = new ArrayList<>();
    @Builder.Default
    private List<String> imageCommand = new ArrayList<>();
    private List<List<String>> preStartCommands = new ArrayList<>();
    private List<String> startupCommand = new ArrayList<>();
    private List<List<String>> postStartCommands = new ArrayList<>();

    // Legacy fields for backward compatibility
    private String preStartupCommands;
    private String postStartupCommands;
    private String migrationCommands;

    // Lock system
    private boolean locked;
    private String originalResolvedExecutable;
    private List<String> originalResolvedEntrypoint;
    private List<String> originalResolvedCmd;
    private String originalWorkingDirectory;
    private String originalFramework;
    private List<String> originalStartupCommand;
    private String buildRuntime;
    private String imageRuntime;
    private String deploymentRuntime;
    private String originalBuildRuntime;
    private String originalImageRuntime;
    private String originalDeploymentRuntime;

    public RuntimeExecutionContract(String resolvedExecutable, List<String> resolvedEntrypoint, List<String> resolvedCmd,
                                    String workingDirectory, String startupType, String framework, String runtimeVersion,
                                    String migrationCommand, String collectStaticCommand, String cacheWarmupCommand,
                                    String healthCommand, List<Integer> exposedPorts, List<String> startupArguments,
                                    String applicationRoot, boolean validated, List<String> imageEntrypoint,
                                    List<String> imageCommand, List<List<String>> preStartCommands,
                                    List<String> startupCommand, List<List<String>> postStartCommands,
                                    String preStartupCommands, String postStartupCommands, String migrationCommands,
                                    boolean locked, String originalResolvedExecutable, List<String> originalResolvedEntrypoint,
                                    List<String> originalResolvedCmd, String originalWorkingDirectory, String originalFramework,
                                    List<String> originalStartupCommand, String buildRuntime, String imageRuntime, String deploymentRuntime,
                                    String originalBuildRuntime, String originalImageRuntime, String originalDeploymentRuntime) {
        if (resolvedExecutable == null || resolvedExecutable.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RuntimeExecutionContract", "resolvedExecutable", "resolvedExecutable is required");
        }
        if (workingDirectory == null || workingDirectory.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RuntimeExecutionContract", "workingDirectory", "workingDirectory is required");
        }
        if (framework == null || framework.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("RuntimeExecutionContract", "framework", "framework is required");
        }

        this.resolvedExecutable = resolvedExecutable;
        this.resolvedEntrypoint = resolvedEntrypoint != null ? resolvedEntrypoint : new ArrayList<>();
        this.resolvedCmd = resolvedCmd != null ? resolvedCmd : new ArrayList<>();
        this.workingDirectory = workingDirectory;
        this.startupType = startupType;
        this.framework = framework;
        this.runtimeVersion = runtimeVersion;
        this.migrationCommand = migrationCommand;
        this.collectStaticCommand = collectStaticCommand;
        this.cacheWarmupCommand = cacheWarmupCommand;
        this.healthCommand = healthCommand;
        this.exposedPorts = exposedPorts != null ? exposedPorts : new ArrayList<>();
        this.startupArguments = startupArguments != null ? startupArguments : new ArrayList<>();
        this.applicationRoot = applicationRoot;
        this.validated = validated;

        this.imageEntrypoint = (imageEntrypoint != null && !imageEntrypoint.isEmpty()) ? imageEntrypoint : new ArrayList<>(this.resolvedEntrypoint);
        this.imageCommand = (imageCommand != null && !imageCommand.isEmpty()) ? imageCommand : new ArrayList<>(this.resolvedCmd);
        this.preStartCommands = preStartCommands != null ? preStartCommands : new ArrayList<>();

        if (startupCommand != null) {
            this.startupCommand = startupCommand;
        } else if (startupArguments != null && !startupArguments.isEmpty()) {
            List<String> list = new ArrayList<>();
            list.add(resolvedExecutable);
            list.addAll(startupArguments);
            this.startupCommand = list;
        } else {
            this.startupCommand = new ArrayList<>();
        }

        this.postStartCommands = postStartCommands != null ? postStartCommands : new ArrayList<>();

        this.preStartupCommands = preStartupCommands;
        this.postStartupCommands = postStartupCommands;
        this.migrationCommands = migrationCommands;

        // Strict validation: Reject shell operators in process commands
        if (this.validated) {
            validateNoShellOperators(this.imageEntrypoint, "imageEntrypoint");
            validateNoShellOperators(this.imageCommand, "imageCommand");
            validateNoShellOperators(this.startupCommand, "startupCommand");
            if (this.preStartCommands != null) {
                for (List<String> subCmd : this.preStartCommands) {
                    validateNoShellOperators(subCmd, "preStartCommands");
                }
            }
            if (this.postStartCommands != null) {
                for (List<String> subCmd : this.postStartCommands) {
                    validateNoShellOperators(subCmd, "postStartCommands");
                }
            }
        }

        this.locked = locked;
        this.originalResolvedExecutable = originalResolvedExecutable;
        this.originalResolvedEntrypoint = originalResolvedEntrypoint;
        this.originalResolvedCmd = originalResolvedCmd;
        this.originalWorkingDirectory = originalWorkingDirectory;
        this.originalFramework = originalFramework;
        this.originalStartupCommand = originalStartupCommand;
        this.buildRuntime = buildRuntime;
        this.imageRuntime = imageRuntime;
        this.deploymentRuntime = deploymentRuntime;
        this.originalBuildRuntime = originalBuildRuntime;
        this.originalImageRuntime = originalImageRuntime;
        this.originalDeploymentRuntime = originalDeploymentRuntime;
    }

    private void validateNoShellOperators(List<String> cmd, String fieldName) {
        if (cmd == null || cmd.isEmpty()) return;
        String executable = cmd.get(0);
        if (executable == null || executable.isBlank()) {
            executable = this.resolvedExecutable;
        }
        if (executable == null || executable.isBlank()) {
            return;
        }

        String exeLower = executable.toLowerCase();
        boolean isShell = exeLower.equals("bash") || exeLower.equals("sh") || exeLower.equals("cmd") || exeLower.equals("powershell")
                || exeLower.endsWith("/bash") || exeLower.endsWith("/sh") || exeLower.endsWith("/cmd") || exeLower.endsWith("/powershell");

        if (isShell) {
            return;
        }

        for (String token : cmd) {
            if (token != null) {
                String t = token.trim();
                if (t.equals("&&") || t.equals(";") || t.equals("||")) {
                    throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException(
                        "RuntimeExecutionContract", fieldName,
                        "Shell syntax or operator '" + token + "' is forbidden as a standalone separator in non-shell process: " + cmd
                    );
                }
            }
        }
    }

    private void checkLock() {
        if (locked) {
            throw new com.autopilot.service.deployment.validation.RuntimeLaunchContractViolationException(
                "RuntimeExecutionContract is locked and cannot be modified."
            );
        }
    }

    public void setResolvedExecutable(String resolvedExecutable) { checkLock(); this.resolvedExecutable = resolvedExecutable; }
    public void setResolvedEntrypoint(List<String> resolvedEntrypoint) { checkLock(); this.resolvedEntrypoint = resolvedEntrypoint; }
    public void setResolvedCmd(List<String> resolvedCmd) { checkLock(); this.resolvedCmd = resolvedCmd; }
    public void setWorkingDirectory(String workingDirectory) { checkLock(); this.workingDirectory = workingDirectory; }
    public void setStartupType(String startupType) { checkLock(); this.startupType = startupType; }
    public void setFramework(String framework) { checkLock(); this.framework = framework; }
    public void setRuntimeVersion(String runtimeVersion) { checkLock(); this.runtimeVersion = runtimeVersion; }
    public void setMigrationCommand(String migrationCommand) { checkLock(); this.migrationCommand = migrationCommand; }
    public void setCollectStaticCommand(String collectStaticCommand) { checkLock(); this.collectStaticCommand = collectStaticCommand; }
    public void setCacheWarmupCommand(String cacheWarmupCommand) { checkLock(); this.cacheWarmupCommand = cacheWarmupCommand; }
    public void setHealthCommand(String healthCommand) { checkLock(); this.healthCommand = healthCommand; }
    public void setExposedPorts(List<Integer> exposedPorts) { checkLock(); this.exposedPorts = exposedPorts; }
    public void setStartupArguments(List<String> startupArguments) { checkLock(); this.startupArguments = startupArguments; }
    public void setApplicationRoot(String applicationRoot) { checkLock(); this.applicationRoot = applicationRoot; }
    public void setValidated(boolean validated) { checkLock(); this.validated = validated; }
    public void setImageEntrypoint(List<String> imageEntrypoint) { checkLock(); this.imageEntrypoint = imageEntrypoint; }
    public void setImageCommand(List<String> imageCommand) { checkLock(); this.imageCommand = imageCommand; }
    public void setPreStartCommands(List<List<String>> preStartCommands) { checkLock(); this.preStartCommands = preStartCommands; }
    public void setStartupCommand(List<String> startupCommand) { checkLock(); this.startupCommand = startupCommand; }
    public void setPostStartCommands(List<List<String>> postStartCommands) { checkLock(); this.postStartCommands = postStartCommands; }
    public void setPreStartupCommands(String preStartupCommands) { checkLock(); this.preStartupCommands = preStartupCommands; }
    public void setPostStartupCommands(String postStartupCommands) { checkLock(); this.postStartupCommands = postStartupCommands; }
    public void setMigrationCommands(String migrationCommands) { checkLock(); this.migrationCommands = migrationCommands; }
    public void setBuildRuntime(String buildRuntime) { checkLock(); this.buildRuntime = buildRuntime; }
    public void setImageRuntime(String imageRuntime) { checkLock(); this.imageRuntime = imageRuntime; }
    public void setDeploymentRuntime(String deploymentRuntime) { checkLock(); this.deploymentRuntime = deploymentRuntime; }

    public void lock() {
        this.originalResolvedExecutable = this.resolvedExecutable;
        this.originalResolvedEntrypoint = this.resolvedEntrypoint != null ? new ArrayList<>(this.resolvedEntrypoint) : null;
        this.originalResolvedCmd = this.resolvedCmd != null ? new ArrayList<>(this.resolvedCmd) : null;
        this.originalWorkingDirectory = this.workingDirectory;
        this.originalFramework = this.framework;
        this.originalStartupCommand = this.startupCommand != null ? new ArrayList<>(this.startupCommand) : null;
        this.originalBuildRuntime = this.buildRuntime;
        this.originalImageRuntime = this.imageRuntime;
        this.originalDeploymentRuntime = this.deploymentRuntime;
        this.locked = true;
    }

    public void checkMutation(String stage) {
        if (!locked) return;
        RuntimeContractAuditor.assertImmutable(stage, "runtimeExecutable", this.originalResolvedExecutable, this.resolvedExecutable);
        RuntimeContractAuditor.assertImmutable(stage, "workingDirectory", this.originalWorkingDirectory, this.workingDirectory);
        RuntimeContractAuditor.assertImmutable(stage, "framework", this.originalFramework, this.framework);
        RuntimeContractAuditor.assertImmutable(stage, "buildRuntime", this.originalBuildRuntime, this.buildRuntime);
        RuntimeContractAuditor.assertImmutable(stage, "imageRuntime", this.originalImageRuntime, this.imageRuntime);
        RuntimeContractAuditor.assertImmutable(stage, "deploymentRuntime", this.originalDeploymentRuntime, this.deploymentRuntime);

        if (this.originalResolvedEntrypoint != null) {
            String oldEntry = String.join(" ", this.originalResolvedEntrypoint);
            String newEntry = this.resolvedEntrypoint != null ? String.join(" ", this.resolvedEntrypoint) : "";
            RuntimeContractAuditor.assertImmutable(stage, "entrypoint", oldEntry, newEntry);
        }
        if (this.originalResolvedCmd != null) {
            String oldCmd = String.join(" ", this.originalResolvedCmd);
            String newCmd = this.resolvedCmd != null ? String.join(" ", this.resolvedCmd) : "";
            RuntimeContractAuditor.assertImmutable(stage, "cmd", oldCmd, newCmd);
        }
        if (this.originalStartupCommand != null) {
            String oldStart = String.join(" ", this.originalStartupCommand);
            String newStart = this.startupCommand != null ? String.join(" ", this.startupCommand) : "";
            RuntimeContractAuditor.assertImmutable(stage, "startupCommand", oldStart, newStart);
        }
    }

    public static class RuntimeExecutionContractBuilder {
        private boolean validated = true;
        private List<String> startupCommand;
        private List<List<String>> preStartCommands;
        private List<List<String>> postStartCommands;

        public RuntimeExecutionContractBuilder startupCommand(String cmd) {
            if (cmd != null && !cmd.isBlank()) {
                this.startupCommand = List.of(cmd.trim().split("\\s+"));
            } else {
                this.startupCommand = new ArrayList<>();
            }
            return this;
        }

        public RuntimeExecutionContractBuilder startupCommand(List<String> cmd) {
            this.startupCommand = cmd;
            return this;
        }

        public RuntimeExecutionContractBuilder preStartupCommands(String cmd) {
            this.preStartupCommands = cmd;
            if (cmd != null && !cmd.isBlank()) {
                if (this.preStartCommands == null) {
                    this.preStartCommands = new ArrayList<>();
                }
                this.preStartCommands.add(List.of(cmd.trim().split("\\s+")));
            }
            return this;
        }

        public RuntimeExecutionContractBuilder postStartupCommands(String cmd) {
            this.postStartupCommands = cmd;
            if (cmd != null && !cmd.isBlank()) {
                if (this.postStartCommands == null) {
                    this.postStartCommands = new ArrayList<>();
                }
                this.postStartCommands.add(List.of(cmd.trim().split("\\s+")));
            }
            return this;
        }

        public RuntimeExecutionContractBuilder migrationCommands(String cmd) {
            this.migrationCommands = cmd;
            if (cmd != null && !cmd.isBlank()) {
                if (this.preStartCommands == null) {
                    this.preStartCommands = new ArrayList<>();
                }
                this.preStartCommands.add(List.of(cmd.trim().split("\\s+")));
            }
            return this;
        }

        public RuntimeExecutionContractBuilder migrationCommand(String cmd) {
            this.migrationCommand = cmd;
            if (cmd != null && !cmd.isBlank()) {
                if (this.preStartCommands == null) {
                    this.preStartCommands = new ArrayList<>();
                }
                this.preStartCommands.add(List.of(cmd.trim().split("\\s+")));
            }
            return this;
        }
    }
}
