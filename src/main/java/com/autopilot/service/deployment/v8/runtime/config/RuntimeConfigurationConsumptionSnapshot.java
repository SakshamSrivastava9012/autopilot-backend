package com.autopilot.service.deployment.v8.runtime.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuntimeConfigurationConsumptionSnapshot {
    private List<String> hostValidation;
    private Boolean reverseProxy;
    private List<String> secrets;
    private String databaseUrl;
    private String cacheUrl; // Add cacheUrl for database/caching support
    private String storageUrl;
    private String authentication;
    private String sessions;
    private String cookies;
    private List<String> cors;
    private List<String> csrf;
    private Boolean tls;
    private String logging;
    private String metrics;
    private String tracing;
    private String health;
}
