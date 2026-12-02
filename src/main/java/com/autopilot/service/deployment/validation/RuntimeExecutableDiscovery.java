package com.autopilot.service.deployment.validation;

import com.autopilot.analyzer.model.ServiceConfig;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class RuntimeExecutableDiscovery {

    public static class DiscoveryResult {
        public final boolean success;
        public final String resolvedExecutable;
        public final String reason;

        public DiscoveryResult(boolean success, String resolvedExecutable, String reason) {
            this.success = success;
            this.resolvedExecutable = resolvedExecutable;
            this.reason = reason;
        }
    }

    public DiscoveryResult discover(String imageName, ServiceConfig service) {
        String lang = service.getLanguage() != null ? service.getLanguage().toLowerCase() : "";
        String framework = service.getFramework() != null ? service.getFramework().toLowerCase() : "";

        // Determine candidates based on language
        List<String> candidates = new ArrayList<>();
        boolean isGo = lang.contains("go");
        boolean isRust = lang.contains("rust");
        boolean isDotNet = lang.contains("dotnet") || framework.contains("dotnet");

        if (lang.contains("python") || framework.contains("django") || framework.contains("flask")) {
            candidates.add("python");
            candidates.add("python3");
            candidates.add("/usr/local/bin/python");
            candidates.add("/usr/local/bin/python3");
        } else if (lang.contains("node") || lang.contains("javascript") || lang.contains("typescript") || framework.contains("react") || framework.contains("next")) {
            candidates.add("node");
            candidates.add("/usr/local/bin/node");
        } else if (lang.contains("java") || framework.contains("spring")) {
            candidates.add("java");
            candidates.add("/usr/bin/java");
        } else if (isGo) {
            // Go: Use ENTRYPOINT if present
            String entrypoint = getEntrypointFromInspect(imageName);
            if (entrypoint != null && !entrypoint.isBlank()) {
                return new DiscoveryResult(true, entrypoint, "Discovered Go entrypoint: " + entrypoint);
            }
            candidates.add("./server");
            candidates.add("server");
        } else if (isDotNet) {
            candidates.add("dotnet");
        } else if (isRust) {
            // Rust: Use generated binary or entrypoint/cmd
            String entrypoint = getEntrypointFromInspect(imageName);
            if (entrypoint != null && !entrypoint.isBlank()) {
                return new DiscoveryResult(true, entrypoint, "Discovered Rust entrypoint: " + entrypoint);
            }
            candidates.add("./app");
            candidates.add("app");
        } else {
            // Generic fallback candidates
            candidates.add("python");
            candidates.add("python3");
            candidates.add("node");
            candidates.add("java");
        }

        // Test each candidate in the image
        for (String candidate : candidates) {
            if (isExecutablePresent(imageName, candidate)) {
                return new DiscoveryResult(true, candidate, "Discovered executable: " + candidate);
            }
        }

        // If nothing discovered, try inspecting Entrypoint as a last resort
        String entrypoint = getEntrypointFromInspect(imageName);
        if (entrypoint != null && !entrypoint.isBlank()) {
            return new DiscoveryResult(true, entrypoint, "Fallback to Entrypoint: " + entrypoint);
        }

        // Return failed result listing candidates expected vs what was found (which is empty/none)
        return new DiscoveryResult(false, null, "Expected one of:\n" + String.join("\n", candidates) + "\n\nFound:\nNone");
    }

    public com.autopilot.service.deployment.v5.runtime.startup.ProcessLaunchSpec discoverLaunchSpec(String imageName, ServiceConfig service, java.util.Map<String, String> env) {
        DiscoveryResult result = discover(imageName, service);
        if (!result.success) {
            throw new com.autopilot.service.deployment.v5.runtime.startup.InvalidProcessLaunchSpecificationException("Failed to discover executable for " + service.getDisplayName() + ": " + result.reason);
        }

        // Build the start command by replacing the executable token
        String startCmd = service.getStartCommand();
        if (startCmd != null && !startCmd.isBlank()) {
            String firstWord = startCmd.split("\\s+")[0];
            if (firstWord.equals("python") || firstWord.equals("python3") || firstWord.equals("node") || firstWord.equals("java")) {
                startCmd = startCmd.replaceFirst(java.util.regex.Pattern.quote(firstWord), result.resolvedExecutable);
            }
        } else {
            startCmd = result.resolvedExecutable;
        }

        // Return a validated ProcessLaunchSpec!
        return com.autopilot.service.deployment.v5.runtime.startup.ProcessLaunchSpec.fromCommandString(startCmd, env, service.getServiceRoot(), false);
    }

    private boolean isExecutablePresent(String imageName, String candidate) {
        // Try shell test first
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                "docker run --rm --entrypoint /bin/sh " + imageName + " -c 'command -v " + candidate + " || which " + candidate + "'");
            Process p = pb.start();
            int exit = p.waitFor();
            if (exit == 0) {
                return true;
            }
        } catch (Exception ignored) {}

        // Fallback: direct execution
        try {
            String flag = candidate.contains("java") ? "-version" : "--version";
            ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                "docker run --rm --entrypoint " + candidate + " " + imageName + " " + flag);
            Process p = pb.start();

            BufferedReader r = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            String line;
            boolean notFound = false;
            while ((line = r.readLine()) != null) {
                if (line.contains("executable file not found") || line.contains("no such file or directory")) {
                    notFound = true;
                }
            }
            int exit = p.waitFor();
            if (exit == 127 || exit == 125) {
                notFound = true;
            }
            return !notFound;
        } catch (Exception e) {
            return false;
        }
    }

    private String getEntrypointFromInspect(String imageName) {
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                "docker inspect --format='{{json .Config.Entrypoint}}' " + imageName);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            p.waitFor();
            if (line != null && !line.equals("null") && !line.equals("[]")) {
                line = line.replace("[", "").replace("]", "").replace("\"", "");
                String[] parts = line.split(",");
                if (parts.length > 0) {
                    return parts[0].trim();
                }
            }
        } catch (Exception ignored) {}
        return null;
    }
}
