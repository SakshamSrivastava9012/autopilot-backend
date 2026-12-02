package com.autopilot.service.deployment.runtime.lifecycle;

public class RuntimeLifecycleReport {
    private boolean isHealthy;
    private ApplicationRuntimeState currentState;
    private RuntimeReadinessContract readinessContract;
    private StartupFailureReport failureReport;
    private RuntimeTransitionTimeline timeline;

    public RuntimeLifecycleReport() {}

    public RuntimeLifecycleReport(boolean isHealthy, ApplicationRuntimeState currentState,
                                  RuntimeReadinessContract readinessContract, StartupFailureReport failureReport,
                                  RuntimeTransitionTimeline timeline) {
        this.isHealthy = isHealthy;
        this.currentState = currentState;
        this.readinessContract = readinessContract;
        this.failureReport = failureReport;
        this.timeline = timeline;
    }

    public boolean isHealthy() { return isHealthy; }
    public void setHealthy(boolean isHealthy) { this.isHealthy = isHealthy; }

    public ApplicationRuntimeState getCurrentState() { return currentState; }
    public void setCurrentState(ApplicationRuntimeState currentState) { this.currentState = currentState; }

    public RuntimeReadinessContract getReadinessContract() { return readinessContract; }
    public void setReadinessContract(RuntimeReadinessContract readinessContract) { this.readinessContract = readinessContract; }

    public StartupFailureReport getFailureReport() { return failureReport; }
    public void setFailureReport(StartupFailureReport failureReport) { this.failureReport = failureReport; }

    public RuntimeTransitionTimeline getTimeline() { return timeline; }
    public void setTimeline(RuntimeTransitionTimeline timeline) { this.timeline = timeline; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private boolean isHealthy;
        private ApplicationRuntimeState currentState;
        private RuntimeReadinessContract readinessContract;
        private StartupFailureReport failureReport;
        private RuntimeTransitionTimeline timeline;

        public Builder isHealthy(boolean isHealthy) { this.isHealthy = isHealthy; return this; }
        public Builder currentState(ApplicationRuntimeState currentState) { this.currentState = currentState; return this; }
        public Builder readinessContract(RuntimeReadinessContract readinessContract) { this.readinessContract = readinessContract; return this; }
        public Builder failureReport(StartupFailureReport failureReport) { this.failureReport = failureReport; return this; }
        public Builder timeline(RuntimeTransitionTimeline timeline) { this.timeline = timeline; return this; }

        public RuntimeLifecycleReport build() {
            return new RuntimeLifecycleReport(isHealthy, currentState, readinessContract, failureReport, timeline);
        }
    }
}
