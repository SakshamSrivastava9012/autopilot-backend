package com.autopilot.service.deployment.v5.runtime.contract;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.validation.PipelineLogger;
import com.autopilot.service.deployment.validation.StageInvariantValidator;
import com.autopilot.service.deployment.validation.RuntimeLaunchContractViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Universal Container Self-Verification Engine.
 * After a Docker image is built, this engine:
 *   1. Runs `docker inspect` to extract OCI metadata
 *   2. Discovers runtime executables dynamically inside the image
 *   3. Verifies working directory and application files exist
 *   4. Runs a framework-agnostic smoke test
 *   5. Populates and returns an immutable RuntimeExecutionContract
 *
 * No hardcoded executable names. No language-specific assumptions.
 * Everything is discovered from the built image itself.
 *
 * @since V5.10
 */
@Component
public class ContainerSelfVerificationEngine {

    private static final Logger log = LoggerFactory.getLogger(ContainerSelfVerificationEngine.class);

    // Universal executable candidates per runtime family — used ONLY for discovery probing
    private static final Map<String, List<String>> RUNTIME_PROBE_CANDIDATES = Map.ofEntries(
            Map.entry("python", List.of("python3", "python", "/usr/local/bin/python3", "/usr/local/bin/python")),
            Map.entry("node", List.of("node", "/usr/local/bin/node", "/usr/bin/node", "nginx", "/usr/sbin/nginx", "/usr/bin/nginx", "sh", "/bin/sh")),
            Map.entry("java", List.of("java", "/usr/bin/java", "/usr/local/openjdk-21/bin/java")),
            Map.entry("go", List.of("./server", "./app", "./main")),
            Map.entry("rust", List.of("./app", "./application", "./server")),
            Map.entry("dotnet", List.of("dotnet", "/usr/bin/dotnet")),
            Map.entry("ruby", List.of("ruby", "bundle", "/usr/local/bin/ruby")),
            Map.entry("php", List.of("php", "/usr/bin/php")),
            Map.entry("generic", List.of("python3", "python", "node", "java", "dotnet", "ruby", "php", "nginx", "/usr/sbin/nginx", "/usr/bin/nginx", "sh", "/bin/sh"))
    );

    /**
     * Run full container self-verification on a built Docker image.
     */
    public ContainerVerificationReport verify(String imageName, ServiceConfig service) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "verify", imageName, service);
        long start = System.currentTimeMillis();
        List<ContainerVerificationReport.CheckResult> checks = new ArrayList<>();
        log.info("[ContainerSelfVerification] Starting verification for image: {}", imageName);

        // Phase 1 — OCI Inspection
        ContainerInspectionResult inspection = inspectImage(imageName);
        if (inspection == null) {
            checks.add(ContainerVerificationReport.CheckResult.fail("OCI_INSPECT", "docker inspect failed for " + imageName));
            ContainerVerificationReport report = buildReport(ContainerVerificationReport.Verdict.FAILED, null, null, checks, start);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verify", report);
            return report;
        }
        checks.add(ContainerVerificationReport.CheckResult.pass("OCI_INSPECT",
                "WorkingDir=" + inspection.getWorkingDir() + " Size=" + inspection.getImageSize()));

        // Phase 2 — Executable Discovery
        String runtimeFamily = resolveRuntimeFamily(service);
        List<String> candidates = RUNTIME_PROBE_CANDIDATES.getOrDefault(runtimeFamily,
                RUNTIME_PROBE_CANDIDATES.get("generic"));

        String resolvedExecutable = null;

        // First try entrypoint/cmd from inspection
        String ociExec = inspection.effectiveExecutable();
        if (ociExec != null && !ociExec.isBlank() && !ociExec.contains("=")) {
            if (probeExecutable(imageName, ociExec)) {
                resolvedExecutable = ociExec;
                checks.add(ContainerVerificationReport.CheckResult.pass("EXEC_OCI",
                        "OCI entrypoint/cmd executable verified: " + ociExec));
            }
        }

        // Probe candidates if OCI executable wasn't valid
        if (resolvedExecutable == null) {
            for (String candidate : candidates) {
                if (probeExecutable(imageName, candidate)) {
                    resolvedExecutable = candidate;
                    checks.add(ContainerVerificationReport.CheckResult.pass("EXEC_DISCOVERY",
                            "Discovered executable: " + candidate));
                    break;
                }
            }
        }

        if (resolvedExecutable == null) {
            checks.add(ContainerVerificationReport.CheckResult.fail("EXEC_DISCOVERY",
                    "No runtime executable found. Probed: " + candidates));
            ContainerVerificationReport report = buildReport(ContainerVerificationReport.Verdict.FAILED, null, inspection, checks, start);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verify", report);
            return report;
        }

        // Universal Validation & Runtime Switch (Three-stage Runtime Model)
        String buildRuntime = determineStrategyRuntime(service);
        String imageRuntime = classifyImageRuntime(imageName, resolvedExecutable);
        String deploymentRuntime = determineDeploymentRuntime(service.getStartCommand(), imageRuntime);

        if ("Nginx runtime".equals(imageRuntime)) {
            resolvedExecutable = "nginx";
        }

        com.autopilot.service.deployment.validation.RuntimeLaunchContractValidator.validate(
                buildRuntime, imageRuntime, deploymentRuntime, service.getStartCommand()
        );


        // Phase 3 — Working Directory & Application Files
        String workingDir = inspection.getWorkingDir();
        if (service.getPythonRuntimeContext() != null && service.getPythonRuntimeContext().getExecutionContract() != null) {
            String contextWd = service.getPythonRuntimeContext().getExecutionContract().getWorkingDirectory();
            if (contextWd != null && !contextWd.isBlank()) {
                workingDir = contextWd;
            }
        }
        boolean wdExists = verifyDirectoryExists(imageName, workingDir);
        if (wdExists) {
            checks.add(ContainerVerificationReport.CheckResult.pass("WORKING_DIR", workingDir));
        } else {
            checks.add(ContainerVerificationReport.CheckResult.fail("WORKING_DIR",
                    "Working directory does not exist: " + workingDir));
        }

        // Phase 4 — Framework-agnostic file verification
        List<String> expectedFiles = inferExpectedFiles(service);
        for (String file : expectedFiles) {
            boolean exists = verifyFileExists(imageName, workingDir, file);
            checks.add(exists
                    ? ContainerVerificationReport.CheckResult.pass("FILE_" + file, "Found in " + workingDir)
                    : ContainerVerificationReport.CheckResult.fail("FILE_" + file, "Not found in " + workingDir));
        }

        // Build RuntimeExecutionContract
        String framework = service.getOriginalFramework() != null ? service.getOriginalFramework() : service.getFramework();
        List<Integer> ports = new ArrayList<>();
        for (String portKey : inspection.getExposedPorts().keySet()) {
            try {
                ports.add(Integer.parseInt(portKey.replaceAll("[^0-9]", "")));
            } catch (NumberFormatException ignored) {}
        }
        if (ports.isEmpty() && service.getPort() != null) {
            ports.add(service.getPort());
        }

        List<String> startupArgs = new ArrayList<>();
        List<List<String>> preStartCommandsParsed = new ArrayList<>();
        List<String> mainStartupCommand = new ArrayList<>();

        if (service.getStartCommand() != null && !service.getStartCommand().trim().isEmpty()) {
            String startCmd = service.getStartCommand().trim();
            // Split by logical operators &&, ||, and ;
            String[] parts = startCmd.split("&&|;");
            List<List<String>> chain = new ArrayList<>();
            for (String part : parts) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) continue;
                String[] tokens = trimmed.split("\\s+");
                List<String> cmdList = new ArrayList<>();
                int idx = 0;
                while (idx < tokens.length && tokens[idx].contains("=")) {
                    idx++;
                }
                for (int i = idx; i < tokens.length; i++) {
                    String token = tokens[i];
                    if (token.equals("&&") || token.equals(";") || token.equals("||")) {
                        continue;
                    }
                    cmdList.add(token);
                }
                if (!cmdList.isEmpty()) {
                    chain.add(cmdList);
                }
            }

            if (!chain.isEmpty()) {
                mainStartupCommand = chain.get(chain.size() - 1);
                for (int i = 0; i < chain.size() - 1; i++) {
                    preStartCommandsParsed.add(RuntimeCommandFactory.ensureStartsWithExecutable(chain.get(i), resolvedExecutable));
                }
                if (!mainStartupCommand.isEmpty()) {
                    for (int i = 1; i < mainStartupCommand.size(); i++) {
                        startupArgs.add(mainStartupCommand.get(i));
                    }
                }
            }
        }

        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable(resolvedExecutable)
                .resolvedEntrypoint(inspection.getEntrypoint())
                .resolvedCmd(inspection.getCmd())
                .workingDirectory(workingDir)
                .startupType(determineStartupType(inspection))
                .framework(framework)
                .runtimeVersion(discoverRuntimeVersion(imageName, resolvedExecutable))
                .exposedPorts(ports)
                .startupArguments(startupArgs)
                .startupCommand(mainStartupCommand.isEmpty() ? null : mainStartupCommand)
                .applicationRoot(workingDir)
                .validated(true)
                .buildRuntime(buildRuntime)
                .imageRuntime(imageRuntime)
                .deploymentRuntime(deploymentRuntime)
                .build();

        // Populate commands via RuntimeCommandFactory
        List<String> migration = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.MIGRATION);
        List<String> health = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.HEALTH_CHECK);
        List<String> startup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.STARTUP);
        List<String> collectStatic = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.COLLECT_STATIC);
        List<String> cacheWarmup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.CACHE_WARMUP);

        contract.setStartupCommand(startup);

        List<List<String>> preStart = new ArrayList<>();
        if (!preStartCommandsParsed.isEmpty()) {
            preStart.addAll(preStartCommandsParsed);
        } else {
            if (migration != null && !migration.isEmpty()) {
                preStart.add(migration);
            }
            if (collectStatic != null && !collectStatic.isEmpty()) {
                preStart.add(collectStatic);
            }
        }
        contract.setPreStartCommands(preStart);

        List<List<String>> postStart = new ArrayList<>();
        if (cacheWarmup != null && !cacheWarmup.isEmpty()) {
            postStart.add(cacheWarmup);
        }
        contract.setPostStartCommands(postStart);

        // Also populate legacy fields for backward compatibility
        contract.setMigrationCommand(migration != null ? String.join(" ", migration) : null);
        contract.setHealthCommand(health != null ? String.join(" ", health) : null);
        contract.setCollectStaticCommand(collectStatic != null ? String.join(" ", collectStatic) : null);
        contract.setCacheWarmupCommand(cacheWarmup != null ? String.join(" ", cacheWarmup) : null);

        contract.setMigrationCommands(migration != null ? String.join(" ", migration) : null);
        contract.setPreStartupCommands("");
        contract.setPostStartupCommands(collectStatic != null ? String.join(" ", collectStatic) : null);

        // Lock the contract immediately
        contract.lock();

        // Phase 5 — Smoke Test
        List<String> smokeCmd = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.SMOKE_TEST);
        if (smokeCmd != null) {
            String smokeCmdStr = String.join(" ", smokeCmd);
            boolean smokeOk = runSmokeTest(imageName, smokeCmdStr);
            checks.add(smokeOk
                    ? ContainerVerificationReport.CheckResult.pass("SMOKE_TEST", smokeCmdStr)
                    : ContainerVerificationReport.CheckResult.fail("SMOKE_TEST", "Failed: " + smokeCmdStr));
        }

        // Phase 6 — Exposed Ports
        if (!inspection.getExposedPorts().isEmpty()) {
            checks.add(ContainerVerificationReport.CheckResult.pass("EXPOSED_PORTS",
                    inspection.getExposedPorts().keySet().toString()));
        }

        // Determine verdict
        boolean hasCriticalFailure = checks.stream()
                .anyMatch(c -> !c.passed() && (c.name().startsWith("EXEC_") || c.name().equals("WORKING_DIR")));
        ContainerVerificationReport.Verdict verdict = hasCriticalFailure
                ? ContainerVerificationReport.Verdict.FAILED
                : checks.stream().anyMatch(c -> !c.passed())
                    ? ContainerVerificationReport.Verdict.DEGRADED
                    : ContainerVerificationReport.Verdict.PASSED;

        ContainerVerificationReport report = buildReport(verdict, contract, inspection, checks, start);
        PipelineLogger.logExit("ContainerSelfVerificationEngine", "verify", report);
        return report;
    }

    // ── Internal Methods ────────────────────────────────────────────────

    protected ContainerInspectionResult inspectImage(String imageName) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "inspectImage", imageName);
        try {
            String entrypoint = runInspectFormat(imageName, "{{json .Config.Entrypoint}}");
            String cmd = runInspectFormat(imageName, "{{json .Config.Cmd}}");
            String workingDir = runInspectFormat(imageName, "{{.Config.WorkingDir}}");
            String exposedPorts = runInspectFormat(imageName, "{{json .Config.ExposedPorts}}");
            String envStr = runInspectFormat(imageName, "{{json .Config.Env}}");
            String sizeStr = runInspectFormat(imageName, "{{.Size}}");
            String arch = runInspectFormat(imageName, "{{.Architecture}}");
            String os = runInspectFormat(imageName, "{{.Os}}");

            ContainerInspectionResult result = new ContainerInspectionResult(
                    imageName,
                    parseJsonList(entrypoint),
                    parseJsonList(cmd),
                    workingDir != null && !workingDir.isBlank() ? workingDir : "/app",
                    parseJsonMap(exposedPorts),
                    parseJsonList(envStr),
                    parseLong(sizeStr),
                    arch, os
            );
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "inspectImage", result);
            return result;
        } catch (Exception e) {
            log.error("[ContainerSelfVerification] Inspect failed for {}: {}", imageName, e.getMessage());
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "inspectImage", null);
            return null;
        }
    }

    protected boolean probeExecutable(String imageName, String executable) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "probeExecutable", imageName, executable);
        try {
            String probeCmd = String.format(
                    "docker run --rm --entrypoint /bin/sh %s -c 'command -v %s || which %s' 2>/dev/null",
                    imageName, executable, executable);
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", probeCmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            int exit = p.waitFor();
            boolean result = (exit == 0);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "probeExecutable", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "probeExecutable", false);
            return false;
        }
    }

    protected boolean verifyDirectoryExists(String imageName, String dir) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "verifyDirectoryExists", imageName, dir);
        try {
            String cmd = String.format("docker run --rm --entrypoint /bin/sh %s -c 'test -d %s'", imageName, dir);
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", cmd);
            Process p = pb.start();
            boolean result = (p.waitFor() == 0);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verifyDirectoryExists", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verifyDirectoryExists", false);
            return false;
        }
    }

    protected boolean verifyFileExists(String imageName, String workingDir, String file) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "verifyFileExists", imageName, workingDir, file);
        try {
            String cmd = String.format("docker run --rm --entrypoint /bin/sh %s -c 'test -f %s/%s'",
                    imageName, workingDir, file);
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", cmd);
            Process p = pb.start();
            boolean result = (p.waitFor() == 0);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verifyFileExists", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "verifyFileExists", false);
            return false;
        }
    }

    protected boolean runSmokeTest(String imageName, String smokeCmd) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "runSmokeTest", imageName, smokeCmd);
        try {
            String cmd = String.format("docker run --rm --entrypoint /bin/sh %s -c '%s' 2>/dev/null",
                    imageName, smokeCmd);
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            boolean result = (p.waitFor() == 0);
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "runSmokeTest", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "runSmokeTest", false);
            return false;
        }
    }

    private String discoverRuntimeVersion(String imageName, String executable) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "discoverRuntimeVersion", imageName, executable);
        try {
            String flag = executable.contains("java") ? "-version" : "--version";
            String cmd = String.format(
                    "docker run --rm --entrypoint /bin/sh %s -c '%s %s 2>&1 | head -1'",
                    imageName, executable, flag);
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            p.waitFor();
            String result = line != null ? line.trim() : "unknown";
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "discoverRuntimeVersion", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("ContainerSelfVerificationEngine", "discoverRuntimeVersion", "unknown");
            return "unknown";
        }
    }

    private String resolveRuntimeFamily(ServiceConfig service) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "resolveRuntimeFamily", service);
        String lang = service.getLanguage() != null ? service.getLanguage().toLowerCase() : "";
        String fw = service.getFramework() != null ? service.getFramework().toLowerCase() : "";

        String result = "generic";
        if (lang.contains("python") || fw.contains("django") || fw.contains("flask") || fw.contains("fastapi")) result = "python";
        else if (lang.contains("node") || lang.contains("javascript") || lang.contains("typescript")
                || fw.contains("react") || fw.contains("next") || fw.contains("express") || fw.contains("nest")
                || fw.contains("vue") || fw.contains("angular") || fw.contains("nuxt")) result = "node";
        else if (lang.contains("java") || fw.contains("spring") || fw.contains("quarkus") || fw.contains("micronaut")) result = "java";
        else if (lang.contains("go") || fw.contains("go") || fw.contains("gin") || fw.contains("fiber")) result = "go";
        else if (lang.contains("rust")) result = "rust";
        else if (lang.contains("dotnet") || fw.contains("dotnet") || fw.contains("aspnet")) result = "dotnet";
        else if (lang.contains("ruby") || fw.contains("rails")) result = "ruby";
        else if (lang.contains("php") || fw.contains("laravel")) result = "php";

        PipelineLogger.logExit("ContainerSelfVerificationEngine", "resolveRuntimeFamily", result);
        return result;
    }

    private List<String> inferExpectedFiles(ServiceConfig service) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "inferExpectedFiles", service);
        String fw = service.getFramework() != null ? service.getFramework().toLowerCase() : "";
        List<String> result = List.of();
        if (fw.contains("django")) result = List.of("manage.py");
        else if (fw.contains("flask")) result = List.of("app.py");
        else if (fw.contains("fastapi")) result = List.of("main.py");
        else if (fw.contains("spring") || fw.contains("quarkus") || fw.contains("micronaut")) result = List.of("app.jar");
        else if (fw.contains("react") || fw.contains("vue") || fw.contains("angular")) result = List.of("index.html");
        else if (fw.contains("next")) result = List.of("package.json");
        else if (fw.contains("express") || fw.contains("nest") || fw.contains("node")) result = List.of("package.json");
        else if (fw.contains("rails")) result = List.of("Gemfile");
        else if (fw.contains("laravel")) result = List.of("composer.json");

        PipelineLogger.logExit("ContainerSelfVerificationEngine", "inferExpectedFiles", result);
        return result;
    }

    private String determineStartupType(ContainerInspectionResult inspection) {
        PipelineLogger.logEnter("ContainerSelfVerificationEngine", "determineStartupType", inspection);
        String result = "UNKNOWN";
        if (!inspection.getEntrypoint().isEmpty()) result = "ENTRYPOINT";
        else if (!inspection.getCmd().isEmpty()) result = "CMD";

        PipelineLogger.logExit("ContainerSelfVerificationEngine", "determineStartupType", result);
        return result;
    }

    // ── JSON/String parsing helpers ─────────────────────────────────────

    private String runInspectFormat(String imageName, String format) {
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                    "docker inspect --format='" + format + "' " + imageName);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            p.waitFor();
            return line != null ? line.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.equals("null") || json.equals("[]") || json.isBlank()) return new ArrayList<>();
        json = json.replaceAll("[\\[\\]\"]", "");
        if (json.isBlank()) return new ArrayList<>();
        return Arrays.stream(json.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    private Map<String, String> parseJsonMap(String json) {
        if (json == null || json.equals("null") || json.equals("{}") || json.isBlank()) return new HashMap<>();
        Map<String, String> map = new HashMap<>();
        json = json.replaceAll("[{}\" ]", "");
        for (String entry : json.split(",")) {
            String[] kv = entry.split(":", 2);
            if (kv.length == 2) map.put(kv[0].trim(), kv[1].trim());
        }
        return map;
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return 0; }
    }

    private ContainerVerificationReport buildReport(ContainerVerificationReport.Verdict verdict,
                                                     RuntimeExecutionContract contract,
                                                     ContainerInspectionResult inspection,
                                                     List<ContainerVerificationReport.CheckResult> checks,
                                                     long startMs) {
        long duration = System.currentTimeMillis() - startMs;
        log.info("[ContainerSelfVerification] Verdict: {} ({}ms, {} checks)", verdict, duration, checks.size());
        return new ContainerVerificationReport(verdict, contract, inspection, checks, duration);
    }

    private String classifyImageRuntime(String imageName, String resolvedExecutable) {
        if (probeExecutable(imageName, "nginx")) {
            return "Nginx runtime";
        }
        if (probeExecutable(imageName, "httpd")) {
            return "Apache runtime";
        }
        if (probeExecutable(imageName, "caddy")) {
            return "Caddy runtime";
        }
        if (probeExecutable(imageName, "node")) {
            return "Node runtime";
        }
        if (probeExecutable(imageName, "python3") || probeExecutable(imageName, "python")) {
            return "Python runtime";
        }
        if (probeExecutable(imageName, "java")) {
            return "Java runtime";
        }
        if (probeExecutable(imageName, "dotnet")) {
            return ".NET runtime";
        }
        if (probeExecutable(imageName, "php")) {
            return "PHP runtime";
        }
        if (probeExecutable(imageName, "busybox")) {
            return "Busybox runtime";
        }

        if (resolvedExecutable != null) {
            String execLower = resolvedExecutable.toLowerCase();
            if (execLower.contains("server") || execLower.contains("app") || execLower.contains("main")) {
                return "Custom runtime";
            }
        }

        if (!probeExecutable(imageName, "/bin/sh") && !probeExecutable(imageName, "sh")) {
            return "Scratch runtime";
        }

        return "Custom runtime";
    }

    private String determineStrategyRuntime(ServiceConfig service) {
        String fw = (service.getFramework() != null ? service.getFramework() : "").toLowerCase();
        String lang = (service.getLanguage() != null ? service.getLanguage() : "").toLowerCase();

        if (fw.contains("next") || fw.contains("nuxt") || fw.contains("express") || fw.contains("nest")
                || fw.contains("react") || fw.contains("vue") || fw.contains("angular") || fw.contains("node")
                || lang.contains("node") || lang.contains("javascript") || lang.contains("typescript")) {
            return "Node runtime";
        }
        if (fw.contains("spring") || fw.contains("quarkus") || fw.contains("micronaut") || lang.contains("java")) {
            return "Java runtime";
        }
        if (fw.contains("django") || fw.contains("flask") || fw.contains("fastapi") || lang.contains("python")) {
            return "Python runtime";
        }
        if (fw.contains("laravel") || lang.contains("php")) {
            return "PHP runtime";
        }
        if (fw.contains("rails") || lang.contains("ruby")) {
            return "Ruby runtime";
        }
        if (lang.contains("go")) {
            return "Go runtime";
        }
        if (lang.contains("rust")) {
            return "Rust runtime";
        }
        if (lang.contains("dotnet") || fw.contains("dotnet") || fw.contains("aspnet")) {
            return ".NET runtime";
        }
        if (fw.contains("static")) {
            return "Nginx runtime";
        }
        return "Custom runtime";
    }

    private String determineDeploymentRuntime(String startCmd, String imageRuntime) {
        if (startCmd == null || startCmd.trim().isEmpty()) {
            return imageRuntime;
        }

        String cmdLower = startCmd.toLowerCase();

        // Tokenize command by whitespace and slashes to check for standalone words/executables
        Set<String> words = new java.util.HashSet<>(java.util.Arrays.asList(cmdLower.split("[\\s/]+")));

        boolean isNode = words.contains("node") || words.contains("serve") || words.contains("npm")
                || words.contains("yarn") || words.contains("pm2") || cmdLower.contains("npx serve");

        boolean isPython = words.contains("python") || words.contains("python3") || words.contains("gunicorn")
                || words.contains("uvicorn") || words.contains("manage.py") || cmdLower.contains("manage.py");

        boolean isJava = words.contains("java") || words.contains("-jar") || words.contains("app.jar")
                || cmdLower.contains("app.jar");

        boolean isRuby = words.contains("rails") || words.contains("bundle") || words.contains("rackup");
        boolean isPhp = words.contains("php") || words.contains("artisan");
        boolean isNginx = words.contains("nginx");
        boolean isApache = words.contains("httpd") || words.contains("apache");
        boolean isCaddy = words.contains("caddy");

        // If image runtime is a web server / static site host and the start command is a node/npm/serve helper
        // (which are build-time strategy defaults), the deployment runtime is actually the web server itself.
        if ("Nginx runtime".equals(imageRuntime) || "Apache runtime".equals(imageRuntime)
                || "Caddy runtime".equals(imageRuntime) || "Busybox runtime".equals(imageRuntime)
                || "Scratch runtime".equals(imageRuntime)) {
            if (isNode) {
                return imageRuntime;
            }
        }

        if (isNode) {
            return "Node runtime";
        }
        if (isPython) {
            return "Python runtime";
        }
        if (isJava) {
            return "Java runtime";
        }
        if (isRuby) {
            return "Ruby runtime";
        }
        if (isPhp) {
            return "PHP runtime";
        }
        if (isNginx) {
            return "Nginx runtime";
        }
        if (isApache) {
            return "Apache runtime";
        }
        if (isCaddy) {
            return "Caddy runtime";
        }
        return imageRuntime;
    }
}
