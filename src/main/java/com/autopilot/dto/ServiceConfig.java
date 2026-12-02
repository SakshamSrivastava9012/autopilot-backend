package com.autopilot.dto;

import lombok.Data;

@Data
public class ServiceConfig {

    private String serviceId;
    private String displayName;
    private String name;
    private String framework;
    private String path;
    private String buildCommand;
    private String startCommand;
    private Integer port;
    private String role;

    public String getServiceId() {
        return serviceId != null ? serviceId : name;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : name;
    }

    public String getStartCommand() {
        String key = this.serviceId != null ? this.serviceId : this.name;
        if (com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthority.isBuildCompleted(key)) {
            throw new com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthorityViolationException("Accessing ServiceConfig.startCommand after build completion is forbidden.");
        }
        return startCommand;
    }
}