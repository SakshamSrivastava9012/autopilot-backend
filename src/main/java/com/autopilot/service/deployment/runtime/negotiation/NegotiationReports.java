package com.autopilot.service.deployment.runtime.negotiation;

import java.util.List;

public class NegotiationReports {

    public static class StartupCrashReport {
        private int exitCode;
        private boolean oomKilled;
        private int restartCount;
        private String signal;
        private List<String> containerLogs;
        private String lastState;

        public StartupCrashReport() {}
        public StartupCrashReport(int exitCode, boolean oomKilled, int restartCount, String signal, List<String> containerLogs, String lastState) {
            this.exitCode = exitCode;
            this.oomKilled = oomKilled;
            this.restartCount = restartCount;
            this.signal = signal;
            this.containerLogs = containerLogs;
            this.lastState = lastState;
        }

        public int getExitCode() { return exitCode; }
        public void setExitCode(int exitCode) { this.exitCode = exitCode; }
        public boolean isOomKilled() { return oomKilled; }
        public void setOomKilled(boolean oomKilled) { this.oomKilled = oomKilled; }
        public int getRestartCount() { return restartCount; }
        public void setRestartCount(int restartCount) { this.restartCount = restartCount; }
        public String getSignal() { return signal; }
        public void setSignal(String signal) { this.signal = signal; }
        public List<String> getContainerLogs() { return containerLogs; }
        public void setContainerLogs(List<String> containerLogs) { this.containerLogs = containerLogs; }
        public String getLastState() { return lastState; }
        public void setLastState(String lastState) { this.lastState = lastState; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private int exitCode;
            private boolean oomKilled;
            private int restartCount;
            private String signal;
            private List<String> containerLogs;
            private String lastState;
            public Builder exitCode(int exitCode) { this.exitCode = exitCode; return this; }
            public Builder oomKilled(boolean oomKilled) { this.oomKilled = oomKilled; return this; }
            public Builder restartCount(int restartCount) { this.restartCount = restartCount; return this; }
            public Builder signal(String signal) { this.signal = signal; return this; }
            public Builder containerLogs(List<String> containerLogs) { this.containerLogs = containerLogs; return this; }
            public Builder lastState(String lastState) { this.lastState = lastState; return this; }
            public StartupCrashReport build() { return new StartupCrashReport(exitCode, oomKilled, restartCount, signal, containerLogs, lastState); }
        }
    }

    public static class EnvironmentValidationReport {
        private boolean isValid;
        private List<String> missingVars;
        private List<String> duplicateVars;
        private List<String> conflictingVars;
        private String datasourceMismatch;

        public EnvironmentValidationReport() {}
        public EnvironmentValidationReport(boolean isValid, List<String> missingVars, List<String> duplicateVars, List<String> conflictingVars, String datasourceMismatch) {
            this.isValid = isValid;
            this.missingVars = missingVars;
            this.duplicateVars = duplicateVars;
            this.conflictingVars = conflictingVars;
            this.datasourceMismatch = datasourceMismatch;
        }

        public boolean isValid() { return isValid; }
        public void setValid(boolean valid) { isValid = valid; }
        public List<String> getMissingVars() { return missingVars; }
        public void setMissingVars(List<String> missingVars) { this.missingVars = missingVars; }
        public List<String> getDuplicateVars() { return duplicateVars; }
        public void setDuplicateVars(List<String> duplicateVars) { this.duplicateVars = duplicateVars; }
        public List<String> getConflictingVars() { return conflictingVars; }
        public void setConflictingVars(List<String> conflictingVars) { this.conflictingVars = conflictingVars; }
        public String getDatasourceMismatch() { return datasourceMismatch; }
        public void setDatasourceMismatch(String datasourceMismatch) { this.datasourceMismatch = datasourceMismatch; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean isValid;
            private List<String> missingVars;
            private List<String> duplicateVars;
            private List<String> conflictingVars;
            private String datasourceMismatch;
            public Builder isValid(boolean isValid) { this.isValid = isValid; return this; }
            public Builder missingVars(List<String> missingVars) { this.missingVars = missingVars; return this; }
            public Builder duplicateVars(List<String> duplicateVars) { this.duplicateVars = duplicateVars; return this; }
            public Builder conflictingVars(List<String> conflictingVars) { this.conflictingVars = conflictingVars; return this; }
            public Builder datasourceMismatch(String datasourceMismatch) { this.datasourceMismatch = datasourceMismatch; return this; }
            public EnvironmentValidationReport build() { return new EnvironmentValidationReport(isValid, missingVars, duplicateVars, conflictingVars, datasourceMismatch); }
        }
    }

    public static class PortDiscoveryReport {
        private List<Integer> discoveredPorts;
        private String discoveryMethod; // e.g. "docker inspect", "ss", "fallback"
        private boolean isTcpListening;

        public PortDiscoveryReport() {}
        public PortDiscoveryReport(List<Integer> discoveredPorts, String discoveryMethod, boolean isTcpListening) {
            this.discoveredPorts = discoveredPorts;
            this.discoveryMethod = discoveryMethod;
            this.isTcpListening = isTcpListening;
        }

        public List<Integer> getDiscoveredPorts() { return discoveredPorts; }
        public void setDiscoveredPorts(List<Integer> discoveredPorts) { this.discoveredPorts = discoveredPorts; }
        public String getDiscoveryMethod() { return discoveryMethod; }
        public void setDiscoveryMethod(String discoveryMethod) { this.discoveryMethod = discoveryMethod; }
        public boolean isTcpListening() { return isTcpListening; }
        public void setTcpListening(boolean tcpListening) { isTcpListening = tcpListening; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private List<Integer> discoveredPorts;
            private String discoveryMethod;
            private boolean isTcpListening;
            public Builder discoveredPorts(List<Integer> discoveredPorts) { this.discoveredPorts = discoveredPorts; return this; }
            public Builder discoveryMethod(String discoveryMethod) { this.discoveryMethod = discoveryMethod; return this; }
            public Builder isTcpListening(boolean isTcpListening) { this.isTcpListening = isTcpListening; return this; }
            public PortDiscoveryReport build() { return new PortDiscoveryReport(discoveredPorts, discoveryMethod, isTcpListening); }
        }
    }

    public static class ContainerLifecycleReport {
        private String containerId;
        private String status;
        private String errorReason;
        private boolean isRunning;

        public ContainerLifecycleReport() {}
        public ContainerLifecycleReport(String containerId, String status, String errorReason, boolean isRunning) {
            this.containerId = containerId;
            this.status = status;
            this.errorReason = errorReason;
            this.isRunning = isRunning;
        }

        public String getContainerId() { return containerId; }
        public void setContainerId(String containerId) { this.containerId = containerId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getErrorReason() { return errorReason; }
        public void setErrorReason(String errorReason) { this.errorReason = errorReason; }
        public boolean isRunning() { return isRunning; }
        public void setRunning(boolean running) { isRunning = running; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String containerId;
            private String status;
            private String errorReason;
            private boolean isRunning;
            public Builder containerId(String containerId) { this.containerId = containerId; return this; }
            public Builder status(String status) { this.status = status; return this; }
            public Builder errorReason(String errorReason) { this.errorReason = errorReason; return this; }
            public Builder isRunning(boolean isRunning) { this.isRunning = isRunning; return this; }
            public ContainerLifecycleReport build() { return new ContainerLifecycleReport(containerId, status, errorReason, isRunning); }
        }
    }

    public static class RuntimeStartupReport {
        private StartupState currentState;
        private boolean isStalled;
        private boolean isSuccessful;
        private long durationMs;
        private StartupCrashReport crashReport;
        private PortDiscoveryReport portReport;
        private ContainerLifecycleReport lifecycleReport;
        private EnvironmentValidationReport envReport;

        public RuntimeStartupReport() {}
        public RuntimeStartupReport(StartupState currentState, boolean isStalled, boolean isSuccessful, long durationMs,
                                    StartupCrashReport crashReport, PortDiscoveryReport portReport,
                                    ContainerLifecycleReport lifecycleReport, EnvironmentValidationReport envReport) {
            this.currentState = currentState;
            this.isStalled = isStalled;
            this.isSuccessful = isSuccessful;
            this.durationMs = durationMs;
            this.crashReport = crashReport;
            this.portReport = portReport;
            this.lifecycleReport = lifecycleReport;
            this.envReport = envReport;
        }

        public StartupState getCurrentState() { return currentState; }
        public void setCurrentState(StartupState currentState) { this.currentState = currentState; }
        public boolean isStalled() { return isStalled; }
        public void setStalled(boolean stalled) { isStalled = stalled; }
        public boolean isSuccessful() { return isSuccessful; }
        public void setSuccessful(boolean successful) { isSuccessful = successful; }
        public long getDurationMs() { return durationMs; }
        public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
        public StartupCrashReport getCrashReport() { return crashReport; }
        public void setCrashReport(StartupCrashReport crashReport) { this.crashReport = crashReport; }
        public PortDiscoveryReport getPortReport() { return portReport; }
        public void setPortReport(PortDiscoveryReport portReport) { this.portReport = portReport; }
        public ContainerLifecycleReport getLifecycleReport() { return lifecycleReport; }
        public void setLifecycleReport(ContainerLifecycleReport lifecycleReport) { this.lifecycleReport = lifecycleReport; }
        public EnvironmentValidationReport getEnvReport() { return envReport; }
        public void setEnvReport(EnvironmentValidationReport envReport) { this.envReport = envReport; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private StartupState currentState;
            private boolean isStalled;
            private boolean isSuccessful;
            private long durationMs;
            private StartupCrashReport crashReport;
            private PortDiscoveryReport portReport;
            private ContainerLifecycleReport lifecycleReport;
            private EnvironmentValidationReport envReport;

            public Builder currentState(StartupState currentState) { this.currentState = currentState; return this; }
            public Builder isStalled(boolean isStalled) { this.isStalled = isStalled; return this; }
            public Builder isSuccessful(boolean isSuccessful) { this.isSuccessful = isSuccessful; return this; }
            public Builder durationMs(long durationMs) { this.durationMs = durationMs; return this; }
            public Builder crashReport(StartupCrashReport crashReport) { this.crashReport = crashReport; return this; }
            public Builder portReport(PortDiscoveryReport portReport) { this.portReport = portReport; return this; }
            public Builder lifecycleReport(ContainerLifecycleReport lifecycleReport) { this.lifecycleReport = lifecycleReport; return this; }
            public Builder envReport(EnvironmentValidationReport envReport) { this.envReport = envReport; return this; }

            public RuntimeStartupReport build() {
                return new RuntimeStartupReport(currentState, isStalled, isSuccessful, durationMs, crashReport, portReport, lifecycleReport, envReport);
            }
        }
    }
}
