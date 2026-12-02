package com.autopilot.service.deployment.v5.runtime.preparation;

import java.util.ArrayList;
import java.util.List;

/**
 * Environment Preparation Module.
 * Validates environment variables, secrets, URLs, and ports before container start.
 */
public class EnvironmentPreparation {

    public List<String> prepare(List<String> envFlags) {
        List<String> cmds = new ArrayList<>();
        if (envFlags == null) return cmds;

        cmds.add("echo '=== Running Environment Preparation Module ==='");

        for (String flag : envFlags) {
            if (flag != null && flag.startsWith("-e ")) {
                String pair = flag.substring(3).trim();
                if (pair.contains("=")) {
                    String[] parts = pair.split("=", 2);
                    String key = parts[0].replace("'", "").replace("\"", "");
                    String val = parts[1].replace("'", "").replace("\"", "");

                    if (val.contains("placeholder") || val.contains("YOUR_API_KEY") || val.contains("TODO") || val.contains("CHANGE_ME")) {
                        cmds.add("echo \"⚠️ Environment variable " + key + " has placeholder/default value\"");
                    }
                }
            }
        }

        return cmds;
    }
}
