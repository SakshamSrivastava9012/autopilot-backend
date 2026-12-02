package com.autopilot.analyzer;

import com.autopilot.analyzer.model.FrameworkMetadata;
import com.autopilot.analyzer.model.RepoAnalysisResult;
import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.analyzer.model.DeploymentManifest;
import com.autopilot.analyzer.detectors.DetectorUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RepoAnalyzerService {

    private final RepositoryDiscoveryService discoveryService;
    private final ProjectClassifier projectClassifier;
    private final ServiceClassifier serviceClassifier;
    private final com.autopilot.service.deployment.validation.StrategyResolver strategyResolver;
    private final com.autopilot.analyzer.discovery.engine.RepositoryDiscoveryEngine discoveryEngine;
    private final com.autopilot.analyzer.identity.CanonicalServiceIdGenerator serviceIdGenerator;
    private final com.autopilot.service.deployment.v5.runtime.python.UniversalPythonRuntimeDiscoveryEngine pythonRuntimeDiscoveryEngine;

    public RepoAnalysisResult analyzeWorkspace(Path workspace) throws Exception {
        com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
            "Framework Detection",
            "BEFORE",
            null, null, null, null, null, null, null, null, null
        );
        RepoAnalysisResult result = new RepoAnalysisResult();

        // 1. Log the repository tree
        System.out.println("🌳 --- REPOSITORY TREE ---");
        List<String> treeLines = new ArrayList<>();
        treeLines.add(workspace.getFileName() != null ? workspace.getFileName().toString() : "workspace");
        printDirectoryTree(workspace, "", 1, treeLines);
        treeLines.forEach(System.out::println);
        System.out.println("🌳 -----------------------");

        // 2. Discover services using Universal Repository Discovery Engine
        com.autopilot.analyzer.discovery.model.DiscoveryReport report = discoveryEngine.discover(workspace);
        if (report != null && report.getLogs() != null) {
            report.getLogs().forEach(System.out::println);
        }

        List<ServiceConfig> detectedServices = new ArrayList<>();

        if (report != null && !report.getDetectedServices().isEmpty()) {
            for (com.autopilot.analyzer.discovery.model.ServiceCandidate cand : report.getDetectedServices()) {
                ServiceConfig serviceConfig = new ServiceConfig();
                serviceConfig.setServiceId(cand.getServiceId());
                serviceConfig.setDisplayName(cand.getDisplayName());
                serviceConfig.setName(cand.getDisplayName());
                serviceConfig.setEntrypoint(cand.getStartCommand());
                serviceConfig.setServiceRoot(cand.getServiceRoot().toAbsolutePath().normalize().toString());
                serviceConfig.setRepositoryRoot(workspace.toAbsolutePath().normalize().toString());
                serviceConfig.setDockerContext(cand.getServiceRoot().toAbsolutePath().normalize().toString());
                serviceConfig.setDockerfileLocation(cand.getServiceRoot().resolve("Dockerfile").toAbsolutePath().normalize().toString());

                serviceConfig.setFramework(cand.getFramework());
                serviceConfig.setLanguage(cand.getLanguage());
                serviceConfig.setRuntimeVersion(cand.getRuntime());

                String rtStr = "GENERIC";
                String fwLower = cand.getFramework() != null ? cand.getFramework().toLowerCase() : "";
                String langLower = cand.getLanguage() != null ? cand.getLanguage().toLowerCase() : "";
                if (fwLower.contains("react") || fwLower.contains("vue") || fwLower.contains("angular")
                        || fwLower.contains("astro") || fwLower.contains("gatsby") || fwLower.contains("solidjs")
                        || fwLower.contains("preact") || fwLower.contains("lit") || fwLower.contains("static")) {
                    rtStr = "STATIC";
                } else if (fwLower.contains("next") || fwLower.contains("nuxt") || fwLower.contains("ssr") || fwLower.contains("sveltekit")) {
                    rtStr = "SSR";
                } else if (langLower.contains("javascript") || langLower.contains("node") || langLower.contains("typescript")) {
                    rtStr = "NODE_SERVER";
                } else if (langLower.contains("java")) {
                    rtStr = "JAVA_JAR";
                } else if (langLower.contains("python")) {
                    rtStr = "PYTHON";
                } else if (langLower.contains("go")) {
                    rtStr = "GO_BINARY";
                } else if (langLower.contains("rust")) {
                    rtStr = "RUST_BINARY";
                }
                serviceConfig.setRuntime(rtStr);

                serviceConfig.setBuildCommand(cand.getBuildCommand());
                serviceConfig.setStartCommand(cand.getStartCommand());
                serviceConfig.setPort(cand.getContainerPort());
                serviceConfig.setConfidence(cand.getConfidence());
                serviceConfig.setRole(cand.getRole() != null ? cand.getRole() : serviceClassifier.classifyRole(serviceConfig));
                serviceConfig.setStrategyUsed("STRATEGY_" + (cand.getFramework() != null ? cand.getFramework().toUpperCase() : "UNKNOWN"));
                applyPythonRuntimeContext(serviceConfig);

                boolean hasDockerfile = Files.exists(cand.getServiceRoot().resolve("Dockerfile"));
                serviceConfig.setDockerfileExists(hasDockerfile);

                try {
                    com.autopilot.service.deployment.validation.FrameworkStrategy strategy = strategyResolver.resolve(serviceConfig);
                    serviceConfig.setBuildContext(serviceConfig.getServiceRoot());
                    serviceConfig.setExpectedManifestFiles(strategy.expectedManifestFiles());
                    serviceConfig.setDockerStrategy(strategy.getClass().getSimpleName().replace("FrameworkStrategy", "DockerStrategy"));
                    serviceConfig.setValidatorStrategy(strategy.getClass().getSimpleName().replace("FrameworkStrategy", "Validator"));
                } catch (Exception ignored) {
                }

                DeploymentManifest manifest = DeploymentManifest.builder()
                        .framework(serviceConfig.getFramework())
                        .runtime(serviceConfig.getRuntime())
                        .buildCommand(serviceConfig.getBuildCommand())
                        .startCommand(serviceConfig.getStartCommand())
                        .healthCheckPath(cand.getHealthCheckPath())
                        .port(serviceConfig.getPort())
                        .environmentVariables(serviceConfig.getPythonRuntimeContext() != null
                                ? new HashMap<>(serviceConfig.getPythonRuntimeContext().getEnvironment())
                                : new HashMap<>())
                        .build();

                serviceConfig.setDeploymentManifest(manifest);
                detectedServices.add(serviceConfig);
            }
        }

        // Fallback to legacy discovery if engine finds no candidates (e.g. custom user Dockerfile)
        if (detectedServices.isEmpty()) {
            Set<Path> finalServiceDirs = discoveryService.discoverServiceRoots(workspace);
            System.out.println("🔍 Legacy fallback discovered service directory roots: " + finalServiceDirs);

            List<String> files = Files.walk(workspace)
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String fileName = path.getFileName() != null ? path.getFileName().toString().toLowerCase() : "";
                        if (fileName.equals("dockerfile.generated") || fileName.equals("nginx.conf") ||
                            fileName.equals("deployment-manifest.json") || fileName.equals("deployed-services.json") ||
                            fileName.equals("container-metadata.json") || fileName.equals("runtime-metadata.json") ||
                            fileName.contains(".generated.")) {
                            return false;
                        }
                        for (Path element : workspace.relativize(path)) {
                            String name = element.toString().toLowerCase();
                            if (name.equals("node_modules") || name.equals(".git") ||
                                name.equals("target") || name.equals("build") || name.equals(".gradle") ||
                                name.equals("generated") || name.equals(".generated") || name.equals("artifacts") ||
                                name.equals("deployments") || name.equals("scratch")) {
                                return false;
                            }
                        }
                        return true;
                    })
                    .map(path -> workspace.relativize(path).toString())
                    .collect(Collectors.toList());

            for (Path serviceDir : finalServiceDirs) {
                Path subWorkspace = workspace.resolve(serviceDir);
                List<String> dirFiles = new ArrayList<>();
                for (String file : files) {
                    Path filePath = Path.of(file);
                    boolean underServiceDir = serviceDir.toString().isEmpty() || filePath.startsWith(serviceDir);
                    if (underServiceDir) {
                        boolean belongsToSubService = false;
                        for (Path otherDir : finalServiceDirs) {
                            if (!otherDir.equals(serviceDir) && isNested(otherDir, serviceDir) && filePath.startsWith(otherDir)) {
                                belongsToSubService = true;
                                break;
                            }
                        }
                        if (!belongsToSubService) {
                            Path relPath = serviceDir.toString().isEmpty() ? filePath : serviceDir.relativize(filePath);
                            dirFiles.add(relPath.toString());
                        }
                    }
                }

                FrameworkMetadata metadata = projectClassifier.classifyProject(subWorkspace, dirFiles);
                if (metadata != null) {
                    ServiceConfig serviceConfig = new ServiceConfig();
                    String displayName = serviceDir.toString().isEmpty() || serviceDir.toString().equals(".")
                            ? metadata.getName()
                            : serviceDir.getFileName().toString();

                    String relPath = serviceDir.toString().isEmpty() ? "." : serviceDir.toString();
                    String canonicalId = serviceIdGenerator.generateServiceId(
                            workspace.toAbsolutePath().normalize().toString(),
                            relPath,
                            metadata.getFrameworkType().name().toLowerCase(),
                            metadata.getLanguage(),
                            metadata.getStartCommand()
                    );

                    serviceConfig.setServiceId(canonicalId);
                    serviceConfig.setDisplayName(displayName);
                    serviceConfig.setName(displayName);
                    serviceConfig.setEntrypoint(metadata.getStartCommand());
                    serviceConfig.setServiceRoot(subWorkspace.toAbsolutePath().normalize().toString());
                    serviceConfig.setRepositoryRoot(workspace.toAbsolutePath().normalize().toString());
                    serviceConfig.setDockerContext(subWorkspace.toAbsolutePath().normalize().toString());
                    serviceConfig.setDockerfileLocation(subWorkspace.resolve("Dockerfile").toAbsolutePath().normalize().toString());

                    serviceConfig.setFramework(metadata.getFrameworkType().name().toLowerCase());
                    serviceConfig.setLanguage(metadata.getLanguage());
                    serviceConfig.setRuntime(metadata.getRuntimeType().name());
                    serviceConfig.setBuildCommand(metadata.getBuildCommand());
                    serviceConfig.setStartCommand(metadata.getStartCommand());
                    serviceConfig.setPort(metadata.getPort());
                    serviceConfig.setStrategyUsed("STRATEGY_" + metadata.getFrameworkType().name());
                    serviceConfig.setRole(serviceClassifier.classifyRole(serviceConfig));
                    applyPythonRuntimeContext(serviceConfig);

                    try {
                        com.autopilot.service.deployment.validation.FrameworkStrategy strategy = strategyResolver.resolve(serviceConfig);
                        serviceConfig.setBuildContext(serviceConfig.getServiceRoot());
                        serviceConfig.setExpectedManifestFiles(strategy.expectedManifestFiles());
                        serviceConfig.setDockerStrategy(strategy.getClass().getSimpleName().replace("FrameworkStrategy", "DockerStrategy"));
                        serviceConfig.setValidatorStrategy(strategy.getClass().getSimpleName().replace("FrameworkStrategy", "Validator"));
                    } catch (Exception ignored) {
                    }

                    detectedServices.add(serviceConfig);
                }
            }
        }

        if (detectedServices.isEmpty()) {
            throw new RuntimeException("No deployable services detected in repository");
        }

        validateServices(workspace, detectedServices);

        result.setServices(detectedServices);
        result.setMonoRepo(detectedServices.size() > 1);

        for (ServiceConfig s : detectedServices) {
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
                "Framework Detection",
                "AFTER",
                s.getStartCommand(),
                s.getEntrypoint(),
                null,
                null,
                s.getServiceRoot(),
                s.getOriginalFramework() != null ? s.getOriginalFramework() : s.getFramework(),
                null,
                null,
                null
            );
        }

        System.out.println("✅ Detection complete. Found " + detectedServices.size() + " services");
        return result;
    }

    private void applyPythonRuntimeContext(ServiceConfig serviceConfig) {
        String language = serviceConfig.getLanguage() != null ? serviceConfig.getLanguage().toLowerCase() : "";
        String framework = serviceConfig.getFramework() != null ? serviceConfig.getFramework().toLowerCase() : "";
        if (!language.equals("python") && !framework.contains("django") && !framework.contains("flask")
                && !framework.contains("fastapi") && !framework.contains("starlette") && !framework.contains("python")) {
            return;
        }
        if (serviceConfig.getServiceRoot() == null || pythonRuntimeDiscoveryEngine == null) {
            return;
        }

        pythonRuntimeDiscoveryEngine.discover(Path.of(serviceConfig.getServiceRoot()), serviceConfig.getFramework())
                .ifPresent(ctx -> {
                    serviceConfig.setPythonRuntimeContext(ctx);
                    if (ctx.getResolvedBuildCommand() != null) {
                        serviceConfig.setBuildCommand(ctx.getResolvedBuildCommand());
                    }
                    if (ctx.getResolvedStartCommand() != null) {
                        serviceConfig.setStartCommand(ctx.getResolvedStartCommand());
                        serviceConfig.setEntrypoint(ctx.getResolvedStartCommand());
                    }
                    if (ctx.getResolvedContainerPort() != null) {
                        serviceConfig.setPort(ctx.getResolvedContainerPort());
                    }
                    if (ctx.getResolvedDependencyManager() != null) {
                        serviceConfig.setPackageManager(ctx.getResolvedDependencyManager());
                    }
                });
    }

    private void validateServices(Path repositoryRoot, List<ServiceConfig> services) {
        System.out.println("📋 --- WORKSPACE ISOLATION REPORT ---");
        System.out.println("Repository Root: " + repositoryRoot.toAbsolutePath().normalize());
        System.out.println("Detected Services:");

        for (ServiceConfig s : services) {
            Path root = Path.of(s.getServiceRoot()).toAbsolutePath().normalize();
            Path context = Path.of(s.getDockerContext()).toAbsolutePath().normalize();
            Path dockerfile = Path.of(s.getDockerfileLocation()).toAbsolutePath().normalize();

            List<String> manifestsFound = new ArrayList<>();
            List<String> manifestCandidates = List.of(
                    "package.json", "pom.xml", "build.gradle", "build.gradle.kts",
                    "go.mod", "requirements.txt", "Pipfile", "pyproject.toml",
                    "Cargo.toml", "composer.json", "Gemfile", "Dockerfile"
            );
            for (String manifest : manifestCandidates) {
                if (Files.exists(root.resolve(manifest))) {
                    manifestsFound.add(manifest);
                }
            }

            System.out.println("  • Service ID: " + s.getServiceId() + " [Role: " + s.getRole() + "]");
            System.out.println("    serviceRoot: " + root);
            System.out.println("    dockerContext: " + context);
            System.out.println("    dockerfile: " + dockerfile);
            System.out.println("    manifest files found: " + manifestsFound);

            if (!Files.exists(root)) {
                throw new IllegalStateException("Invariant failed: serviceRoot does not exist: " + root);
            }
            if (!Files.isDirectory(root)) {
                throw new IllegalStateException("Invariant failed: serviceRoot is not a directory: " + root);
            }
            if (!context.equals(root)) {
                throw new IllegalStateException("Invariant failed: dockerContext (" + context + ") must equal serviceRoot (" + root + ")");
            }

            validateExpectedManifest(s, root);
        }

        // Reject identical service roots
        for (int i = 0; i < services.size(); i++) {
            Path rootI = Path.of(services.get(i).getServiceRoot()).toAbsolutePath().normalize();
            for (int j = i + 1; j < services.size(); j++) {
                Path rootJ = Path.of(services.get(j).getServiceRoot()).toAbsolutePath().normalize();
                if (rootI.equals(rootJ)) {
                    throw new IllegalStateException("Invariant failed: Duplicate service roots detected between Service '"
                            + services.get(i).getServiceId() + "' and Service '"
                            + services.get(j).getServiceId() + "' (" + rootI + ")");
                }
            }
        }

        // Execute CSIS Validation Rules
        new com.autopilot.service.deployment.validation.CanonicalServiceValidator().validateServiceConfigs(repositoryRoot.toAbsolutePath().normalize().toString(), services);
        System.out.println("📋 ----------------------------------");
    }

    private boolean isIdTaken(List<ServiceConfig> services, String id) {
        if (services == null || id == null) return false;
        return services.stream().anyMatch(s -> id.equalsIgnoreCase(s.getServiceId()));
    }

    private void validateExpectedManifest(ServiceConfig service, Path root) {
        List<String> expected = service.getExpectedManifestFiles();
        if (expected == null || expected.isEmpty()) {
            return;
        }

        boolean found = false;
        for (String m : expected) {
            if (m.contains("*")) {
                try (var stream = Files.find(root, 1, (p, attr) -> p.getFileName().toString().endsWith(m.substring(1)))) {
                    if (stream.findFirst().isPresent()) {
                        found = true;
                        break;
                    }
                } catch (IOException ignored) {}
            } else {
                if (Files.exists(root.resolve(m))) {
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            throw new IllegalStateException("Invariant failed: expected manifest file (one of " + expected + ") is missing in serviceRoot: " + root);
        }
    }

    private boolean isNested(Path child, Path parent) {
        if (parent.toString().isEmpty() || parent.toString().equals(".")) {
            return !child.toString().isEmpty() && !child.toString().equals(".");
        }
        return child.startsWith(parent) && !child.equals(parent);
    }

    private void printDirectoryTree(Path dir, String prefix, int depth, List<String> treeLines) {
        if (depth > 4) return;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            List<Path> paths = new ArrayList<>();
            for (Path p : stream) {
                String name = p.getFileName().toString();
                if (!name.startsWith(".") && !name.equals("node_modules") && !name.equals("target") && !name.equals("build")) {
                    paths.add(p);
                }
            }
            paths.sort(Comparator.comparing(Path::toString));
            for (int i = 0; i < paths.size(); i++) {
                Path p = paths.get(i);
                boolean isLast = (i == paths.size() - 1);
                String line = prefix + (isLast ? "└── " : "├── ") + p.getFileName().toString();
                treeLines.add(line);
                if (Files.isDirectory(p)) {
                    printDirectoryTree(p, prefix + (isLast ? "    " : "│   "), depth + 1, treeLines);
                }
            }
        } catch (IOException ignored) {}
    }
}
