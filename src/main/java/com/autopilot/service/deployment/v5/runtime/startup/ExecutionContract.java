package com.autopilot.service.deployment.v5.runtime.startup;

import java.util.*;

public final class ExecutionContract {

    private final UUID serviceId;
    private final Framework framework;
    private final Runtime runtime;
    private final String executable;
    private final List<String> arguments;
    private final Map<String, String> environment;
    private final String workingDirectory;
    private final StartupStrategy startupStrategy;
    private final ShutdownStrategy shutdownStrategy;
    private final HealthStrategy healthStrategy;
    private final MigrationStrategy migrationStrategy;
    private final VerificationStrategy verificationStrategy;
    private final boolean shellExecution;

    public ExecutionContract(Builder builder) {
        this.serviceId = builder.serviceId != null ? builder.serviceId : UUID.randomUUID();
        this.framework = builder.framework != null ? builder.framework : Framework.GENERIC;
        this.runtime = builder.runtime != null ? builder.runtime : Runtime.GENERIC;
        this.executable = builder.executable;
        this.arguments = builder.arguments != null ? Collections.unmodifiableList(new ArrayList<>(builder.arguments)) : Collections.emptyList();
        this.environment = builder.environment != null ? Collections.unmodifiableMap(new HashMap<>(builder.environment)) : Collections.emptyMap();
        this.workingDirectory = builder.workingDirectory;
        this.startupStrategy = builder.startupStrategy != null ? builder.startupStrategy : StartupStrategy.GENERIC;
        this.shutdownStrategy = builder.shutdownStrategy != null ? builder.shutdownStrategy : ShutdownStrategy.GENERIC;
        this.healthStrategy = builder.healthStrategy != null ? builder.healthStrategy : HealthStrategy.GENERIC;
        this.migrationStrategy = builder.migrationStrategy != null ? builder.migrationStrategy : MigrationStrategy.GENERIC;
        this.verificationStrategy = builder.verificationStrategy != null ? builder.verificationStrategy : VerificationStrategy.GENERIC;
        this.shellExecution = builder.shellExecution;

        validate();
    }

    private void validate() {
        if (executable == null || executable.trim().isEmpty()) {
            throw new InvalidProcessLaunchSpecificationException("Executable is empty in ExecutionContract");
        }
        if (executable.contains("=")) {
            throw new InvalidProcessLaunchSpecificationException("Executable contains '=' in ExecutionContract: " + executable);
        }
        for (String arg : arguments) {
            if (arg != null && arg.matches("^[a-zA-Z_][a-zA-Z0-9_]*=.*")) {
                throw new InvalidProcessLaunchSpecificationException("Environment variable assignment appears inside command arguments: " + arg);
            }
        }
        if (workingDirectory == null || workingDirectory.trim().isEmpty()) {
            throw new InvalidProcessLaunchSpecificationException("Working directory is empty in ExecutionContract");
        }
    }

    public UUID getServiceId() { return serviceId; }
    public Framework getFramework() { return framework; }
    public Runtime getRuntime() { return runtime; }
    public String getExecutable() { return executable; }
    public List<String> getArguments() { return arguments; }
    public Map<String, String> getEnvironment() { return environment; }
    public String getWorkingDirectory() { return workingDirectory; }
    public StartupStrategy getStartupStrategy() { return startupStrategy; }
    public ShutdownStrategy getShutdownStrategy() { return shutdownStrategy; }
    public HealthStrategy getHealthStrategy() { return healthStrategy; }
    public MigrationStrategy getMigrationStrategy() { return migrationStrategy; }
    public VerificationStrategy getVerificationStrategy() { return verificationStrategy; }
    public boolean isShellExecution() { return shellExecution; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID serviceId;
        private Framework framework;
        private Runtime runtime;
        private String executable;
        private List<String> arguments = new ArrayList<>();
        private Map<String, String> environment = new HashMap<>();
        private String workingDirectory = "/app";
        private StartupStrategy startupStrategy;
        private ShutdownStrategy shutdownStrategy;
        private HealthStrategy healthStrategy;
        private MigrationStrategy migrationStrategy;
        private VerificationStrategy verificationStrategy;
        private boolean shellExecution;

        public Builder serviceId(UUID serviceId) { this.serviceId = serviceId; return this; }
        public Builder framework(Framework framework) { this.framework = framework; return this; }
        public Builder runtime(Runtime runtime) { this.runtime = runtime; return this; }
        public Builder executable(String executable) { this.executable = executable; return this; }
        public Builder arguments(List<String> arguments) {
            if (arguments != null) {
                this.arguments = new ArrayList<>(arguments);
            }
            return this;
        }
        public Builder argument(String arg) {
            if (arg != null) {
                this.arguments.add(arg);
            }
            return this;
        }
        public Builder environment(Map<String, String> environment) {
            if (environment != null) {
                this.environment = new HashMap<>(environment);
            }
            return this;
        }
        public Builder envVar(String key, String val) {
            if (key != null) {
                this.environment.put(key, val);
            }
            return this;
        }
        public Builder workingDirectory(String workingDirectory) { this.workingDirectory = workingDirectory; return this; }
        public Builder startupStrategy(StartupStrategy startupStrategy) { this.startupStrategy = startupStrategy; return this; }
        public Builder shutdownStrategy(ShutdownStrategy shutdownStrategy) { this.shutdownStrategy = shutdownStrategy; return this; }
        public Builder healthStrategy(HealthStrategy healthStrategy) { this.healthStrategy = healthStrategy; return this; }
        public Builder migrationStrategy(MigrationStrategy migrationStrategy) { this.migrationStrategy = migrationStrategy; return this; }
        public Builder verificationStrategy(VerificationStrategy verificationStrategy) { this.verificationStrategy = verificationStrategy; return this; }
        public Builder shellExecution(boolean shellExecution) { this.shellExecution = shellExecution; return this; }

        public ExecutionContract build() {
            return new ExecutionContract(this);
        }
    }
}
