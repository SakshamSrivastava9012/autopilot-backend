package com.autopilot.service.deployment.v7.uce.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable end-to-end connectivity report for a deployment.
 * Contains reports for every service in the deployment,
 * plus a global verdict that ALL services and ALL edges pass.
 */
public class EndToEndConnectivityReport {
    private final String deploymentId;
    private final boolean success;
    private final List<ConnectivityReport> serviceReports;
    private final List<ConnectivityHop> globalHops;
    private final String rootCauseSummary;

    public EndToEndConnectivityReport(
            String deploymentId,
            boolean success,
            List<ConnectivityReport> serviceReports,
            List<ConnectivityHop> globalHops,
            String rootCauseSummary) {
        this.deploymentId = deploymentId;
        this.success = success;
        this.serviceReports = serviceReports != null ? List.copyOf(serviceReports) : List.of();
        this.globalHops = globalHops != null ? List.copyOf(globalHops) : List.of();
        this.rootCauseSummary = rootCauseSummary;
    }

    public String getDeploymentId() { return deploymentId; }
    public boolean isSuccess() { return success; }
    public List<ConnectivityReport> getServiceReports() { return serviceReports; }
    public List<ConnectivityHop> getGlobalHops() { return globalHops; }
    public String getRootCauseSummary() { return rootCauseSummary; }
}
