package com.autopilot.service.deployment.v5.runtime.contract;

public final class RuntimeExecutionContext {
    private final String containerId;
    private final String containerName;
    private final String framework;
    private final String runtime;
    private final String resolvedExecutable;
    private final String workingDirectory;
    private final String applicationRoot;
    private final String migrationCommand;
    private final String collectStaticCommand;
    private final String cacheWarmupCommand;
    private final String startupCommand;
    private final String healthCommand;

    public RuntimeExecutionContext(
            String containerId,
            String containerName,
            String framework,
            String runtime,
            String resolvedExecutable,
            String workingDirectory,
            String applicationRoot,
            String migrationCommand,
            String collectStaticCommand,
            String cacheWarmupCommand,
            String startupCommand,
            String healthCommand
    ) {
        this.containerId = containerId;
        this.containerName = containerName;
        this.framework = framework;
        this.runtime = runtime;
        this.resolvedExecutable = resolvedExecutable;
        this.workingDirectory = workingDirectory;
        this.applicationRoot = applicationRoot;
        this.migrationCommand = migrationCommand;
        this.collectStaticCommand = collectStaticCommand;
        this.cacheWarmupCommand = cacheWarmupCommand;
        this.startupCommand = startupCommand;
        this.healthCommand = healthCommand;
    }

    /**
     * Legacy constructor for backward compatibility — sets collectStaticCommand
     * and cacheWarmupCommand to null.
     */
    public RuntimeExecutionContext(
            String containerId,
            String containerName,
            String framework,
            String runtime,
            String resolvedExecutable,
            String workingDirectory,
            String applicationRoot,
            String migrationCommand,
            String startupCommand,
            String healthCommand
    ) {
        this(containerId, containerName, framework, runtime, resolvedExecutable,
                workingDirectory, applicationRoot, migrationCommand,
                null, null, startupCommand, healthCommand);
    }

    public String getContainerId() { return containerId; }
    public String getContainerName() { return containerName; }
    public String getFramework() { return framework; }
    public String getRuntime() { return runtime; }
    public String getResolvedExecutable() { return resolvedExecutable; }
    public String getWorkingDirectory() { return workingDirectory; }
    public String getApplicationRoot() { return applicationRoot; }
    public String getMigrationCommand() { return migrationCommand; }
    public String getCollectStaticCommand() { return collectStaticCommand; }
    public String getCacheWarmupCommand() { return cacheWarmupCommand; }
    public String getStartupCommand() { return startupCommand; }
    public String getHealthCommand() { return healthCommand; }

    public void validate() {
        if (framework == null || framework.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Framework cannot be null or empty");
        }
        String fwLower = framework.toLowerCase().trim();
        if (fwLower.startsWith("autopilot-")) {
            throw new RuntimeContextViolationException("Framework cannot be or contain container name: " + framework);
        }
        if (fwLower.matches(".*[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}.*")) {
            throw new RuntimeContextViolationException("Framework cannot contain a UUID/deployment ID/service ID: " + framework);
        }
        if (fwLower.matches(".*[0-9a-f]{8}-[0-9a-f]{4}.*")) {
            throw new RuntimeContextViolationException("Framework cannot contain a deployment/service identifier: " + framework);
        }
        if (fwLower.matches("^[0-9a-f]{12,64}$")) {
            throw new RuntimeContextViolationException("Framework cannot be a container ID: " + framework);
        }
        boolean isAllowedDb = fwLower.equals("mongodb") || fwLower.equals("mariadb") || fwLower.equals("cockroachdb") || fwLower.equals("dynamodb") || fwLower.equals("db2");
        if (fwLower.contains("container") || fwLower.contains("service") || (fwLower.contains("db") && !isAllowedDb)
                || fwLower.contains("image") || fwLower.contains("deployment") || fwLower.contains("generated")) {
            throw new RuntimeContextViolationException("Framework cannot contain container, service, db, image, deployment, or generated keywords: " + framework);
        }
        if (fwLower.contains("/") || fwLower.contains(":")) {
            throw new RuntimeContextViolationException("Framework cannot be an image name: " + framework);
        }

        if (containerName == null || containerName.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Container name cannot be null or empty");
        }
        if (containerId == null || containerId.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Container ID cannot be null or empty");
        }
        if (resolvedExecutable == null || resolvedExecutable.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Executable cannot be null or empty");
        }
        if (runtime == null || runtime.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Runtime cannot be null or empty");
        }
        if (workingDirectory == null || workingDirectory.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Working directory cannot be null or empty");
        }
        if (applicationRoot == null || applicationRoot.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Application root cannot be null or empty");
        }
        if (!workingDirectory.equals(applicationRoot)) {
            throw new RuntimeContextViolationException("Working directory '" + workingDirectory + "' must match application root '" + applicationRoot + "'");
        }
        if (healthCommand == null || healthCommand.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Health command/endpoint cannot be null or empty");
        }

        // Startup command must NEVER be a migration/collectstatic/cache command
        if (startupCommand != null && !startupCommand.trim().isEmpty()) {
            String scLower = startupCommand.toLowerCase().trim();
            if (scLower.contains("manage.py migrate") || scLower.contains("db:migrate")
                    || scLower.contains("artisan migrate") || scLower.contains("flyway migrate")) {
                throw new RuntimeContextViolationException(
                        "Startup command must never be a migration command. " +
                        "Migrations must run as lifecycle hooks via docker exec. " +
                        "Startup command: " + startupCommand);
            }
            if (scLower.contains("collectstatic")) {
                throw new RuntimeContextViolationException(
                        "Startup command must never be a collectstatic command. " +
                        "Collect static must run as a lifecycle hook via docker exec. " +
                        "Startup command: " + startupCommand);
            }
        }
    }

    public static RuntimeExecutionContext forDatabase(com.autopilot.service.deployment.runtime.dependency.RuntimeDatabaseConfiguration config, String provider) {
        return new RuntimeExecutionContext(
            "db-container-id-123456",
            config.containerName(),
            provider.toLowerCase(),
            provider.toLowerCase(),
            "/usr/bin/" + provider.toLowerCase(),
            "/var/lib/" + provider.toLowerCase(),
            "/var/lib/" + provider.toLowerCase(),
            "none",
            null,
            null,
            "none",
            "ping"
        );
    }

    @Override
    public String toString() {
        return "RuntimeExecutionContext{" +
                "containerId='" + containerId + '\'' +
                ", containerName='" + containerName + '\'' +
                ", framework='" + framework + '\'' +
                ", runtime='" + runtime + '\'' +
                ", resolvedExecutable='" + resolvedExecutable + '\'' +
                ", workingDirectory='" + workingDirectory + '\'' +
                ", applicationRoot='" + applicationRoot + '\'' +
                ", migrationCommand='" + migrationCommand + '\'' +
                ", collectStaticCommand='" + collectStaticCommand + '\'' +
                ", cacheWarmupCommand='" + cacheWarmupCommand + '\'' +
                ", startupCommand='" + startupCommand + '\'' +
                ", healthCommand='" + healthCommand + '\'' +
                '}';
    }
}
