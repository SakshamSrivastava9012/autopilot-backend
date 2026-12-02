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
public class ConfigurationConsumptionReport {
    private String deploymentId;
    private String serviceId;
    private String serviceName;
    private List<Finding> findings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Finding {
        private String capability;
        private String expectedValue;
        private String injectedValue;
        private String consumedValue;
        private String observedBehaviour;
        private String status; // "PASSED", "FAILED"
        private String rootCause;
    }
}
