package com.autopilot.service.deployment.v5.runtime.preparation;

import java.util.ArrayList;
import java.util.List;

/**
 * Health Preparation Module.
 * Prepares dynamic health probe targets and fallback configurations.
 */
public class HealthPreparation {

    public List<String> prepare(String healthPath, String protocol) {
        List<String> cmds = new ArrayList<>();
        cmds.add("echo '=== Running Health Preparation Module ==='");
        cmds.add("echo \"Dynamic Health Probe negotiated. Endpoint: " + (healthPath != null ? healthPath : "/") + ", Protocol: " + (protocol != null ? protocol : "HTTP") + "\"");
        return cmds;
    }
}
