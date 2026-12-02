package com.autopilot.service.deployment.runtime.lifecycle;

public class StartupFailureReport {
    private ApplicationRuntimeState lifecycleState;
    private ApplicationRuntimeState failedTransition;
    private ApplicationRuntimeState lastSuccessfulState;

    private long timestamp;
    private String dockerLogs;
    private String dockerInspect;

    private int exitCode;
    private int restartCount;
    private boolean oomKilled;

    private String cpuUsage;
    private String memoryUsage;

    public StartupFailureReport() {}

    public StartupFailureReport(ApplicationRuntimeState lifecycleState, ApplicationRuntimeState failedTransition,
                                ApplicationRuntimeState lastSuccessfulState, long timestamp, String dockerLogs,
                                String dockerInspect, int exitCode, int restartCount, boolean oomKilled,
                                String cpuUsage, String memoryUsage) {
        this.lifecycleState = lifecycleState;
        this.failedTransition = failedTransition;
        this.lastSuccessfulState = lastSuccessfulState;
        this.timestamp = timestamp;
        this.dockerLogs = dockerLogs;
        this.dockerInspect = dockerInspect;
        this.exitCode = exitCode;
        this.restartCount = restartCount;
        this.oomKilled = oomKilled;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
    }

    public ApplicationRuntimeState getLifecycleState() { return lifecycleState; }
    public void setLifecycleState(ApplicationRuntimeState lifecycleState) { this.lifecycleState = lifecycleState; }

    public ApplicationRuntimeState getFailedTransition() { return failedTransition; }
    public void setFailedTransition(ApplicationRuntimeState failedTransition) { this.failedTransition = failedTransition; }

    public ApplicationRuntimeState getLastSuccessfulState() { return lastSuccessfulState; }
    public void setLastSuccessfulState(ApplicationRuntimeState lastSuccessfulState) { this.lastSuccessfulState = lastSuccessfulState; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getDockerLogs() { return dockerLogs; }
    public void setDockerLogs(String dockerLogs) { this.dockerLogs = dockerLogs; }

    public String getDockerInspect() { return dockerInspect; }
    public void setDockerInspect(String dockerInspect) { this.dockerInspect = dockerInspect; }

    public int getExitCode() { return exitCode; }
    public void setExitCode(int exitCode) { this.exitCode = exitCode; }

    public int getRestartCount() { return restartCount; }
    public void setRestartCount(int restartCount) { this.restartCount = restartCount; }

    public boolean isOomKilled() { return oomKilled; }
    public void setOomKilled(boolean oomKilled) { this.oomKilled = oomKilled; }

    public String getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(String cpuUsage) { this.cpuUsage = cpuUsage; }

    public String getMemoryUsage() { return memoryUsage; }
    public void setMemoryUsage(String memoryUsage) { this.memoryUsage = memoryUsage; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private ApplicationRuntimeState lifecycleState;
        private ApplicationRuntimeState failedTransition;
        private ApplicationRuntimeState lastSuccessfulState;
        private long timestamp;
        private String dockerLogs;
        private String dockerInspect;
        private int exitCode;
        private int restartCount;
        private boolean oomKilled;
        private String cpuUsage;
        private String memoryUsage;

        public Builder lifecycleState(ApplicationRuntimeState lifecycleState) { this.lifecycleState = lifecycleState; return this; }
        public Builder failedTransition(ApplicationRuntimeState failedTransition) { this.failedTransition = failedTransition; return this; }
        public Builder lastSuccessfulState(ApplicationRuntimeState lastSuccessfulState) { this.lastSuccessfulState = lastSuccessfulState; return this; }
        public Builder timestamp(long timestamp) { this.timestamp = timestamp; return this; }
        public Builder dockerLogs(String dockerLogs) { this.dockerLogs = dockerLogs; return this; }
        public Builder dockerInspect(String dockerInspect) { this.dockerInspect = dockerInspect; return this; }
        public Builder exitCode(int exitCode) { this.exitCode = exitCode; return this; }
        public Builder restartCount(int restartCount) { this.restartCount = restartCount; return this; }
        public Builder oomKilled(boolean oomKilled) { this.oomKilled = oomKilled; return this; }
        public Builder cpuUsage(String cpuUsage) { this.cpuUsage = cpuUsage; return this; }
        public Builder memoryUsage(String memoryUsage) { this.memoryUsage = memoryUsage; return this; }

        public StartupFailureReport build() {
            return new StartupFailureReport(lifecycleState, failedTransition, lastSuccessfulState, timestamp, dockerLogs,
                    dockerInspect, exitCode, restartCount, oomKilled, cpuUsage, memoryUsage);
        }
    }
}
