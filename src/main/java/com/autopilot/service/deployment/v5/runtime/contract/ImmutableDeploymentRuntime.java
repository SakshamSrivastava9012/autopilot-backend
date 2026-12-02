package com.autopilot.service.deployment.v5.runtime.contract;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ImmutableDeploymentRuntime {

    private final RuntimeFamily runtimeFamily;
    private final RuntimeEngine runtimeEngine;
    private final Framework framework;
    private final String executable;
    private final List<String> arguments;
    private final List<String> entrypoint;
    private final Path workingDirectory;
    private final List<Integer> ports;
    private final Map<String, String> environment;
    private final HealthStrategy healthStrategy;
    private final ContainerCapabilities capabilities;
    private final RuntimeInspection inspection;
    private final ImageMetadata imageMetadata;

    // Process launch and lifecycle commands
    private final List<String> startupCommand;
    private final List<List<String>> preStartCommands;
    private final List<List<String>> postStartCommands;

    public ImmutableDeploymentRuntime(
            RuntimeFamily runtimeFamily,
            RuntimeEngine runtimeEngine,
            Framework framework,
            String executable,
            List<String> arguments,
            List<String> entrypoint,
            Path workingDirectory,
            List<Integer> ports,
            Map<String, String> environment,
            HealthStrategy healthStrategy,
            ContainerCapabilities capabilities,
            RuntimeInspection inspection,
            ImageMetadata imageMetadata,
            List<String> startupCommand,
            List<List<String>> preStartCommands,
            List<List<String>> postStartCommands) {

        // Universal Invariants validation
        if (runtimeFamily == null) {
            throw new RuntimeContextViolationException("Exactly one runtime family is required");
        }
        if (runtimeEngine == null) {
            throw new RuntimeContextViolationException("Exactly one runtime engine is required");
        }
        if (framework == null) {
            throw new RuntimeContextViolationException("Exactly one framework is required");
        }
        if (executable == null || executable.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Exactly one executable is required");
        }
        if (workingDirectory == null) {
            throw new RuntimeContextViolationException("Exactly one working directory is required");
        }

        this.runtimeFamily = runtimeFamily;
        this.runtimeEngine = runtimeEngine;
        this.framework = framework;
        this.executable = executable;
        this.arguments = arguments != null ? List.copyOf(arguments) : List.of();
        this.entrypoint = entrypoint != null ? List.copyOf(entrypoint) : List.of();
        this.workingDirectory = workingDirectory;
        this.ports = ports != null ? List.copyOf(ports) : List.of();
        this.environment = environment != null ? Map.copyOf(environment) : Map.of();
        this.healthStrategy = healthStrategy != null ? healthStrategy : HealthStrategy.HTTP;
        this.capabilities = capabilities != null ? capabilities : new ContainerCapabilities(null);
        this.inspection = inspection;
        this.imageMetadata = imageMetadata;

        this.startupCommand = startupCommand != null ? List.copyOf(startupCommand) : List.of();
        this.preStartCommands = preStartCommands != null ? copyListOfLists(preStartCommands) : List.of();
        this.postStartCommands = postStartCommands != null ? copyListOfLists(postStartCommands) : List.of();
    }

    private static List<List<String>> copyListOfLists(List<List<String>> list) {
        List<List<String>> copy = new ArrayList<>();
        for (List<String> subList : list) {
            copy.add(subList != null ? List.copyOf(subList) : List.of());
        }
        return List.copyOf(copy);
    }

    public static ImmutableDeploymentRuntime construct(ContainerVerificationReport report) {
        RuntimeExecutionContract contract = report.getContract();
        ContainerInspectionResult inspection = report.getInspectionResult();
        if (contract == null || inspection == null) {
            return null;
        }

        // Determine executable
        String executable = contract.getResolvedExecutable();
        if (executable == null || executable.isBlank()) {
            executable = inspection.effectiveExecutable();
        }
        if (executable == null || executable.isBlank()) {
            executable = "unknown";
        }

        // Resolve runtime family and engine based on executable and inspect cmd/entrypoint
        String execLower = executable.toLowerCase();
        RuntimeFamily family = RuntimeFamily.fromString(execLower);
        RuntimeEngine engine = RuntimeEngine.fromString(execLower);

        // Special check: React built on Node and deployed on Nginx reports Runtime=NGINX and Executable=nginx
        if (execLower.contains("nginx")) {
            family = RuntimeFamily.NGINX;
            engine = RuntimeEngine.NGINX;
        }

        // Framework resolution
        String originalFramework = contract.getFramework();
        Framework framework = Framework.fromString(originalFramework);

        // Path resolution
        Path workingDirectory = Paths.get(
            contract.getWorkingDirectory() != null ? contract.getWorkingDirectory() : "/"
        );

        // Environment
        Map<String, String> envMap = new HashMap<>();
        if (inspection.getEnv() != null) {
            for (String envVar : inspection.getEnv()) {
                int eqIdx = envVar.indexOf('=');
                if (eqIdx > 0) {
                    envMap.put(envVar.substring(0, eqIdx), envVar.substring(eqIdx + 1));
                }
            }
        }

        // Ports
        List<Integer> ports = contract.getExposedPorts();

        // Health Strategy
        HealthStrategy healthStrategy = HealthStrategy.HTTP;
        if (contract.getHealthCommand() != null) {
            String hc = contract.getHealthCommand().toLowerCase();
            if (hc.contains("http") || hc.contains("curl") || hc.contains("wget")) {
                healthStrategy = HealthStrategy.HTTP;
            } else if (hc.contains("nc ") || hc.contains("telnet") || hc.contains("tcp")) {
                healthStrategy = HealthStrategy.TCP;
            } else {
                healthStrategy = HealthStrategy.COMMAND;
            }
        }

        // Capabilities
        Set<String> caps = new HashSet<>();
        // Inspect behavior and framework to populate capabilities
        if (framework == Framework.REACT_VITE || framework == Framework.VUE || framework == Framework.ANGULAR || framework == Framework.STATIC_HTML) {
            caps.add("SPA");
            caps.add("STATIC_SITE");
            caps.add("STATIC_ASSETS");
            caps.add("HISTORY_FALLBACK");
        } else if (framework == Framework.NEXTJS) {
            caps.add("SSR");
            caps.add("NODE");
        } else if (framework == Framework.DJANGO || framework == Framework.FASTAPI || framework == Framework.FLASK) {
            caps.add("API");
            caps.add("PYTHON");
        } else if (framework == Framework.SPRING_BOOT) {
            caps.add("API");
            caps.add("JAVA");
        } else {
            // General defaults based on runtime family
            if (family == RuntimeFamily.NGINX || family == RuntimeFamily.APACHE) {
                caps.add("STATIC_SITE");
                caps.add("STATIC_ASSETS");
            } else {
                caps.add("API");
            }
        }
        ContainerCapabilities capabilities = new ContainerCapabilities(caps);

        // RuntimeInspection
        RuntimeInspection runtimeInspection = new RuntimeInspection(inspection);

        // ImageMetadata
        ImageMetadata imageMetadata = new ImageMetadata(
            inspection.getImageName(),
            inspection.getImageSize(),
            inspection.getArchitecture(),
            inspection.getOs()
        );

        // Arguments & Entrypoint
        List<String> entrypoint = contract.getImageEntrypoint() != null ? contract.getImageEntrypoint() : inspection.getEntrypoint();
        List<String> arguments = contract.getImageCommand() != null ? contract.getImageCommand() : inspection.getCmd();

        // Process launch spec
        List<String> startupCommand = contract.getStartupCommand();
        List<List<String>> preStartCommands = contract.getPreStartCommands();
        List<List<String>> postStartCommands = contract.getPostStartCommands();

        return new ImmutableDeploymentRuntime(
            family,
            engine,
            framework,
            executable,
            arguments,
            entrypoint,
            workingDirectory,
            ports,
            envMap,
            healthStrategy,
            capabilities,
            runtimeInspection,
            imageMetadata,
            startupCommand,
            preStartCommands,
            postStartCommands
        );
    }

    public RuntimeFamily getRuntimeFamily() { return runtimeFamily; }
    public RuntimeEngine getRuntimeEngine() { return runtimeEngine; }
    public Framework getFramework() { return framework; }
    public String getExecutable() { return executable; }
    public List<String> getArguments() { return arguments; }
    public List<String> getEntrypoint() { return entrypoint; }
    public Path getWorkingDirectory() { return workingDirectory; }
    public List<Integer> getPorts() { return ports; }
    public Map<String, String> getEnvironment() { return environment; }
    public HealthStrategy getHealthStrategy() { return healthStrategy; }
    public ContainerCapabilities getCapabilities() { return capabilities; }
    public RuntimeInspection getInspection() { return inspection; }
    public ImageMetadata getImageMetadata() { return imageMetadata; }

    public List<String> getStartupCommand() { return startupCommand; }
    public List<List<String>> getPreStartCommands() { return preStartCommands; }
    public List<List<String>> getPostStartCommands() { return postStartCommands; }

    @Override
    public String toString() {
        return "ImmutableDeploymentRuntime{" +
                "runtimeFamily=" + runtimeFamily +
                ", runtimeEngine=" + runtimeEngine +
                ", framework=" + framework +
                ", executable='" + executable + '\'' +
                ", workingDirectory=" + workingDirectory +
                ", ports=" + ports +
                ", healthStrategy=" + healthStrategy +
                ", capabilities=" + capabilities +
                '}';
    }
}
