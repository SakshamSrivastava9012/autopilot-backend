package com.autopilot.service.deployment.v6.proxy;

public class RuntimeInspection {
    private final String serviceId;
    private final String containerName;
    private final int hostPort;
    private final String framework;
    private final String executable;
    private final String runtime;

    public RuntimeInspection(String serviceId, String containerName, int hostPort, String framework, String executable, String runtime) {
        this.serviceId = serviceId;
        this.containerName = containerName;
        this.hostPort = hostPort;
        this.framework = framework;
        this.executable = executable;
        this.runtime = runtime;
    }

    public String getServiceId() { return serviceId; }
    public String getContainerName() { return containerName; }
    public int getHostPort() { return hostPort; }
    public String getFramework() { return framework; }
    public String getExecutable() { return executable; }
    public String getRuntime() { return runtime; }
}
