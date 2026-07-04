package com.autopilot.service.deployment.v5.runtime.verification.engine;

import lombok.Data;
import java.util.List;

@Data
public class PuppeteerResult {
    private String finalUrl;
    private Integer pageStatus;
    private String navigationError;
    private List<PuppeteerRequest> requests;
    private List<PuppeteerConsoleError> consoleErrors;

    @Data
    public static class PuppeteerRequest {
        private String url;
        private String resourceType;
        private boolean failed;
        private String failureMessage;
        private Integer status;
    }

    @Data
    public static class PuppeteerConsoleError {
        private String type;
        private String message;
    }
}
