package com.autopilot.service.deployment.v7.uce.model;

import java.util.List;

public class ConnectivityReport {
    private final String serviceName;
    private final String framework;
    private final boolean success;
    private final List<ConnectivityHop> hops;
    private final ConnectivityFailure failure;

    public ConnectivityReport(
            String serviceName,
            String framework,
            boolean success,
            List<ConnectivityHop> hops,
            ConnectivityFailure failure) {
        this.serviceName = serviceName;
        this.framework = framework;
        this.success = success;
        this.hops = hops != null ? List.copyOf(hops) : List.of();
        this.failure = failure;
    }

    public String getServiceName() { return serviceName; }
    public String getFramework() { return framework; }
    public boolean isSuccess() { return success; }
    public List<ConnectivityHop> getHops() { return hops; }
    public ConnectivityFailure getFailure() { return failure; }
}
