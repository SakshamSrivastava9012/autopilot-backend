package com.autopilot.analyzer.discovery.model;

import java.util.Collections;
import java.util.List;

/**
 * Detailed discovery diagnostics report summarizing repository scanning metrics,
 * discovered service candidates, and conflict resolution logs.
 */
public class DiscoveryReport {
    private final int visitedDirectoriesCount;
    private final int ignoredDirectoriesCount;
    private final List<ServiceCandidate> detectedServices;
    private final List<String> logs;

    public DiscoveryReport(int visitedDirectoriesCount, int ignoredDirectoriesCount,
                           List<ServiceCandidate> detectedServices, List<String> logs) {
        this.visitedDirectoriesCount = visitedDirectoriesCount;
        this.ignoredDirectoriesCount = ignoredDirectoriesCount;
        this.detectedServices = detectedServices != null ? List.copyOf(detectedServices) : Collections.emptyList();
        this.logs = logs != null ? List.copyOf(logs) : Collections.emptyList();
    }

    public int getVisitedDirectoriesCount() { return visitedDirectoriesCount; }
    public int getIgnoredDirectoriesCount() { return ignoredDirectoriesCount; }
    public List<ServiceCandidate> getDetectedServices() { return detectedServices; }
    public List<String> getLogs() { return logs; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private int visitedDirectoriesCount;
        private int ignoredDirectoriesCount;
        private List<ServiceCandidate> detectedServices;
        private List<String> logs;

        public Builder visitedDirectoriesCount(int count) { this.visitedDirectoriesCount = count; return this; }
        public Builder ignoredDirectoriesCount(int count) { this.ignoredDirectoriesCount = count; return this; }
        public Builder detectedServices(List<ServiceCandidate> services) { this.detectedServices = services; return this; }
        public Builder logs(List<String> logs) { this.logs = logs; return this; }

        public DiscoveryReport build() {
            return new DiscoveryReport(visitedDirectoriesCount, ignoredDirectoriesCount, detectedServices, logs);
        }
    }
}
