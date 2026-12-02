package com.autopilot.service.deployment.v5.runtime.python;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Universal Python Runtime Discovery Engine.
 *
 * The single source of truth for all Python runtime metadata.
 * Discovers framework identity, settings modules, WSGI/ASGI entrypoints,
 * dependency managers, and startup commands dynamically from the repository tree.
 *
 * Architecture rules:
 *   - Never assume project names, package names, or folder structures.
 *   - Never hardcode config.settings, backend.settings, or any module path.
 *   - Discover everything from manage.py parsing, file tree scanning, and import resolution.
 *   - Store all discoveries in the immutable PythonRuntimeContext.
 *
 * @since V5.5 — Universal Python Runtime Discovery
 */
@Component
public class UniversalPythonRuntimeDiscoveryEngine {
    private static final Pattern DJANGO_SETTINGS_PATTERN = Pattern.compile(
            "os\\.environ\\.setdefault\\s*\\(\\s*['\"]DJANGO_SETTINGS_MODULE['\"]\\s*,\\s*['\"]([^'\"]+)['\"]",
            Pattern.DOTALL);

    private static final Pattern FLASK_APP_PATTERN = Pattern.compile(
            "(\\w+)\\s*=\\s*Flask\\s*\\(");

    private static final Pattern FASTAPI_APP_PATTERN = Pattern.compile(
            "(\\w+)\\s*=\\s*FastAPI\\s*\\(");

    private static final Pattern STARLETTE_APP_PATTERN = Pattern.compile(
            "(\\w+)\\s*=\\s*Starlette\\s*\\(");

    private static final Pattern BOTTLE_APP_PATTERN = Pattern.compile(
            "(\\w+)\\s*=\\s*Bottle\\s*\\(");

    public Optional<PythonRuntimeContext> discover(Path serviceRoot, String framework) {
        if (serviceRoot == null || !Files.isDirectory(serviceRoot)) {
            return Optional.empty();
        }
        String fw = framework != null ? framework.toLowerCase(Locale.ROOT) : "python";
        if (!isPythonFramework(fw) && !containsPythonMarkers(serviceRoot)) {
            return Optional.empty();
        }

        Path root = serviceRoot.toAbsolutePath().normalize();

        // Auto-detect framework from source code if framework is generic
        if (fw.equals("python") || fw.isBlank()) {
            String detected = detectFrameworkFromSource(root);
            if (detected != null) {
                fw = detected;
                framework = detected;
                System.out.println("🐍 Auto-detected Python framework: " + detected);
            }
        }
        Path projectRoot = root;
        Path managePy = null;
        List<Path> managePyFiles = findNamedFiles(root, "manage.py");
        if (!managePyFiles.isEmpty()) {
            managePy = managePyFiles.stream()
                    .min(Comparator.comparingInt(p -> distance(root, p.getParent())))
                    .orElse(managePyFiles.get(0));
            projectRoot = managePy.getParent();
        } else {
            Path entryPoint = findFirstEntryPoint(root);
            if (entryPoint != null) {
                projectRoot = entryPoint.getParent();
            }
        }

        Path dependencyFile = resolveDependencyFile(projectRoot);
        if (dependencyFile == null && !projectRoot.equals(root)) {
            dependencyFile = resolveDependencyFile(root);
        }
        String dependencyManager = resolveDependencyManager(dependencyFile);
        String buildCommand = resolveBuildCommand(root, dependencyFile, dependencyManager);
        int port = defaultPort(fw);

        String settingsModule = null;
        String packageName = null;
        String wsgiModule = null;
        String asgiModule = null;

        if (managePy != null || fw.contains("django")) {
            settingsModule = parseSettingsModule(managePy).orElse(null);
            if (settingsModule == null) {
                settingsModule = resolveDjangoSettingsFromTree(projectRoot, managePy).orElse(null);
            }
            packageName = packageFromSettings(settingsModule);
            wsgiModule = resolveApplicationModule(projectRoot, "wsgi.py", packageName).orElse(null);
            asgiModule = resolveApplicationModule(projectRoot, "asgi.py", packageName).orElse(null);
        }

        String startCommand = resolveStartCommand(projectRoot, fw, managePy, settingsModule, wsgiModule, asgiModule, port);
        String strategy = resolveStartupStrategy(fw, asgiModule, wsgiModule, managePy);

        Map<String, String> env = new LinkedHashMap<>();
        env.put("PYTHONUNBUFFERED", "1");
        if (settingsModule != null) {
            env.put("DJANGO_SETTINGS_MODULE", settingsModule);
        }

        com.autopilot.service.deployment.v5.runtime.startup.Framework contractFw = com.autopilot.service.deployment.v5.runtime.startup.Framework.GENERIC;
        if (fw.contains("django")) contractFw = com.autopilot.service.deployment.v5.runtime.startup.Framework.DJANGO;
        else if (fw.contains("fastapi")) contractFw = com.autopilot.service.deployment.v5.runtime.startup.Framework.FASTAPI;
        else if (fw.contains("flask")) contractFw = com.autopilot.service.deployment.v5.runtime.startup.Framework.FLASK;

        String executable = "python";
        List<String> arguments = new ArrayList<>();
        if (contractFw == com.autopilot.service.deployment.v5.runtime.startup.Framework.DJANGO) {
            arguments.add("manage.py");
            arguments.add("runserver");
            arguments.add("0.0.0.0:" + port);
        } else if (contractFw == com.autopilot.service.deployment.v5.runtime.startup.Framework.FASTAPI) {
            executable = "uvicorn";
            arguments.add("main:app");
            arguments.add("--host");
            arguments.add("0.0.0.0");
            arguments.add("--port");
            arguments.add(String.valueOf(port));
        } else {
            if (Files.isRegularFile(projectRoot.resolve("app.py"))) {
                arguments.add("app.py");
            } else if (Files.isRegularFile(projectRoot.resolve("main.py"))) {
                arguments.add("main.py");
            } else {
                arguments.add("-m");
                arguments.add("app");
            }
        }

        String relativeProjectRoot = root.relativize(projectRoot).toString().replace('\\', '/');
        String workingDir = relativeProjectRoot.isEmpty() ? "/app" : "/app/" + relativeProjectRoot;

        com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract contract = com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract.builder()
                .framework(contractFw)
                .runtime(com.autopilot.service.deployment.v5.runtime.startup.Runtime.PYTHON)
                .executable(executable)
                .arguments(arguments)
                .environment(env)
                .workingDirectory(workingDir)
                .startupStrategy(com.autopilot.service.deployment.v5.runtime.startup.StartupStrategy.RUN)
                .shutdownStrategy(com.autopilot.service.deployment.v5.runtime.startup.ShutdownStrategy.SIGTERM)
                .healthStrategy(com.autopilot.service.deployment.v5.runtime.startup.HealthStrategy.HTTP_GET)
                .migrationStrategy(contractFw == com.autopilot.service.deployment.v5.runtime.startup.Framework.DJANGO
                        ? com.autopilot.service.deployment.v5.runtime.startup.MigrationStrategy.DJANGO_MIGRATE
                        : com.autopilot.service.deployment.v5.runtime.startup.MigrationStrategy.NONE)
                .verificationStrategy(com.autopilot.service.deployment.v5.runtime.startup.VerificationStrategy.HTTP_PING)
                .shellExecution(false)
                .build();

        return Optional.of(PythonRuntimeContext.builder()
                .framework(framework)
                .resolvedPythonExecutable("python")
                .resolvedProjectRoot(projectRoot.toString())
                .resolvedPackageName(packageName)
                .resolvedSettingsModule(settingsModule)
                .resolvedManagePy(toRelativeString(root, managePy))
                .resolvedWsgiModule(wsgiModule)
                .resolvedAsgiModule(asgiModule)
                .resolvedRequirementsFile(toRelativeString(root, dependencyFile))
                .resolvedDependencyManager(dependencyManager)
                .resolvedStartupStrategy(strategy)
                .resolvedBuildCommand(buildCommand)
                .resolvedStartCommand(startCommand)
                .resolvedContainerPort(port)
                .environment(env)
                .executionContract(contract)
                .build());
    }

    private Path findFirstEntryPoint(Path root) {
        List<String> entryNames = List.of("main.py", "app.py", "api.py", "server.py", "wsgi.py", "asgi.py");
        for (String name : entryNames) {
            List<Path> matches = findNamedFiles(root, name);
            if (!matches.isEmpty()) {
                return matches.stream()
                        .min(Comparator.comparingInt(p -> distance(root, p.getParent())))
                        .orElse(matches.get(0));
            }
        }
        return null;
    }

    private boolean isPythonFramework(String fw) {
        return fw.contains("django") || fw.contains("flask") || fw.contains("fastapi") ||
                fw.contains("starlette") || fw.contains("quart") || fw.contains("falcon") ||
                fw.contains("bottle") || fw.contains("pyramid") || fw.contains("tornado") ||
                fw.contains("python");
    }

    private boolean containsPythonMarkers(Path root) {
        return firstExisting(root, "requirements.txt", "pyproject.toml", "Pipfile", "poetry.lock", "uv.lock", "manage.py") != null;
    }

    private Path firstExisting(Path root, String... names) {
        for (String name : names) {
            Path p = root.resolve(name);
            if (Files.isRegularFile(p)) {
                return p;
            }
        }
        return null;
    }

    private Path resolveDependencyFile(Path root) {
        return firstExisting(root, "uv.lock", "poetry.lock", "requirements.txt", "pyproject.toml", "Pipfile", "setup.py");
    }

    private String resolveDependencyManager(Path dependencyFile) {
        if (dependencyFile == null) return "pip";
        String name = dependencyFile.getFileName().toString();
        if (name.equals("uv.lock")) return "uv";
        if (name.equals("poetry.lock")) return "poetry";
        if (name.equals("Pipfile")) return "pipenv";
        if (name.equals("pyproject.toml")) return "pyproject";
        if (name.equals("setup.py")) return "pip";
        return "pip";
    }

    private String resolveBuildCommand(Path root, Path dependencyFile, String manager) {
        if ("uv".equals(manager)) return "pip install uv && uv sync --frozen";
        if ("poetry".equals(manager)) return "pip install poetry && poetry install --only main --no-root";
        if ("pipenv".equals(manager)) return "pip install pipenv && pipenv install --system --deploy";
        if ("pyproject".equals(manager)) return "pip install .";
        if (dependencyFile != null) return "pip install -r " + root.relativize(dependencyFile).toString().replace('\\', '/');
        return "pip install .";
    }

    private Optional<String> parseSettingsModule(Path managePy) {
        if (managePy == null || !Files.isRegularFile(managePy)) return Optional.empty();
        try {
            Matcher matcher = DJANGO_SETTINGS_PATTERN.matcher(Files.readString(managePy));
            return matcher.find() ? Optional.of(matcher.group(1).trim()) : Optional.empty();
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private Optional<String> resolveDjangoSettingsFromTree(Path root, Path managePy) {
        List<Path> settings = findNamedFiles(root, "settings.py");
        if (settings.isEmpty()) return Optional.empty();
        if (settings.size() == 1) return moduleName(root, settings.get(0));

        List<Path> applicationBacked = settings.stream()
                .filter(s -> Files.isRegularFile(s.getParent().resolve("wsgi.py")) || Files.isRegularFile(s.getParent().resolve("asgi.py")))
                .toList();
        if (applicationBacked.size() == 1) return moduleName(root, applicationBacked.get(0));

        Path manageDir = managePy != null ? managePy.getParent() : root;
        List<Path> importable = settings.stream()
                .filter(s -> isImportablePackage(root, s.getParent()))
                .sorted(Comparator.comparingInt(s -> distance(manageDir, s.getParent())))
                .toList();
        if (importable.size() == 1) return moduleName(root, importable.get(0));
        if (!importable.isEmpty()) {
            int bestDistance = distance(manageDir, importable.get(0).getParent());
            List<Path> best = importable.stream()
                    .filter(s -> distance(manageDir, s.getParent()) == bestDistance)
                    .toList();
            if (best.size() == 1) return moduleName(root, best.get(0));
        }
        return Optional.empty();
    }

    private Optional<String> resolveApplicationModule(Path root, String fileName, String packageName) {
        List<Path> files = findNamedFiles(root, fileName);
        if (files.isEmpty()) return Optional.empty();
        if (packageName != null) {
            for (Path file : files) {
                Optional<String> mod = moduleName(root, file);
                if (mod.isPresent() && mod.get().equals(packageName + "." + stripPy(fileName))) {
                    return Optional.of(mod.get() + ":application");
                }
            }
        }
        if (files.size() == 1) {
            return moduleName(root, files.get(0)).map(m -> m + ":application");
        }
        return Optional.empty();
    }

    private String resolveStartCommand(Path root, String fw, Path managePy, String settingsModule,
                                       String wsgiModule, String asgiModule, int port) {
        if (fw.contains("django") || managePy != null) {
            String env = settingsModule != null ? "DJANGO_SETTINGS_MODULE=" + settingsModule + " " : "";
            if (asgiModule != null) {
                return env + "python -m uvicorn " + asgiModule + " --host 0.0.0.0 --port " + port;
            }
            if (wsgiModule != null) {
                return env + "gunicorn " + wsgiModule + " --bind 0.0.0.0:" + port;
            }
            return env + "python manage.py runserver 0.0.0.0:" + port;
        }
        if (fw.contains("fastapi") || fw.contains("starlette")) {
            return resolveAsgiApp(root).map(app -> "uvicorn " + app + " --host 0.0.0.0 --port " + port)
                    .orElse("uvicorn main:app --host 0.0.0.0 --port " + port);
        }
        if (fw.contains("flask") || fw.contains("quart") || fw.contains("bottle")) {
            return resolveWsgiApp(root, FLASK_APP_PATTERN)
                    .map(app -> "gunicorn " + app + " --bind 0.0.0.0:" + port)
                    .orElse("gunicorn app:app --bind 0.0.0.0:" + port);
        }
        if (fw.contains("tornado")) {
            if (Files.isRegularFile(root.resolve("main.py"))) return "python main.py";
            if (Files.isRegularFile(root.resolve("app.py"))) return "python app.py";
            return "python -m app";
        }
        if (fw.contains("pyramid")) {
            if (Files.isRegularFile(root.resolve("setup.py"))) return "pserve production.ini";
            return "gunicorn --paste production.ini --bind 0.0.0.0:" + port;
        }
        if (fw.contains("falcon")) {
            return resolveWsgiApp(root, Pattern.compile("(\\w+)\\s*=\\s*(?:falcon\\.App|falcon\\.API)\\s*\\("))
                    .map(app -> "gunicorn " + app + " --bind 0.0.0.0:" + port)
                    .orElse("gunicorn app:app --bind 0.0.0.0:" + port);
        }
        if (Files.isRegularFile(root.resolve("app.py"))) return "python app.py";
        if (Files.isRegularFile(root.resolve("main.py"))) return "python main.py";
        return "python -m app";
    }

    private Optional<String> resolveAsgiApp(Path root) {
        for (String candidate : List.of("main.py", "app.py", "api.py")) {
            Path file = root.resolve(candidate);
            if (Files.isRegularFile(file)) {
                try {
                    String content = Files.readString(file);
                    if (content.contains("FastAPI(") || content.contains("Starlette(") || content.contains("app =")) {
                        return Optional.of(stripPy(candidate) + ":app");
                    }
                } catch (IOException ignored) {}
            }
        }
        return Optional.empty();
    }

    private String resolveStartupStrategy(String fw, String asgiModule, String wsgiModule, Path managePy) {
        if (asgiModule != null || fw.contains("fastapi") || fw.contains("starlette")) return "ASGI";
        if (wsgiModule != null || fw.contains("django") || fw.contains("flask")) return "WSGI";
        if (managePy != null) return "DJANGO_DEVELOPMENT";
        return "GENERIC_PYTHON";
    }

    private int defaultPort(String fw) {
        if (fw.contains("flask") || fw.contains("quart") || fw.contains("bottle")) return 5000;
        return 8000;
    }

    private List<Path> findNamedFiles(Path root, String fileName) {
        List<Path> matches = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(root, 8)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals(fileName))
                    .filter(p -> !isIgnored(root.relativize(p)))
                    .forEach(matches::add);
        } catch (IOException ignored) {}
        return matches;
    }

    private boolean isIgnored(Path relative) {
        for (Path part : relative) {
            String n = part.toString();
            if (n.equals(".git") || n.equals("venv") || n.equals(".venv") || n.equals("__pycache__") ||
                    n.equals("site-packages") || n.equals("node_modules") || n.equals("target") || n.equals("build")) {
                return true;
            }
        }
        return false;
    }

    private Optional<String> moduleName(Path root, Path pyFile) {
        Path rel = root.relativize(pyFile);
        String module = rel.toString().replace('\\', '/');
        if (!module.endsWith(".py")) return Optional.empty();
        return Optional.of(module.substring(0, module.length() - 3).replace('/', '.'));
    }

    private boolean isImportablePackage(Path root, Path dir) {
        Path current = dir;
        while (current != null && current.startsWith(root) && !current.equals(root)) {
            if (!Files.isRegularFile(current.resolve("__init__.py"))) {
                return false;
            }
            current = current.getParent();
        }
        return true;
    }

    private int distance(Path a, Path b) {
        try {
            return a.relativize(b).getNameCount();
        } catch (Exception e) {
            return Math.abs(a.getNameCount() - b.getNameCount());
        }
    }

    private String packageFromSettings(String settingsModule) {
        if (settingsModule == null || !settingsModule.contains(".")) return null;
        return settingsModule.substring(0, settingsModule.lastIndexOf('.'));
    }

    private String stripPy(String fileName) {
        return fileName.endsWith(".py") ? fileName.substring(0, fileName.length() - 3) : fileName;
    }

    private String toRelativeString(Path root, Path file) {
        if (file == null) return null;
        return root.relativize(file).toString().replace('\\', '/');
    }

    /**
     * Auto-detect Python framework from source code when the framework is "python" (generic).
     * Scans top-level .py files for framework import patterns.
     */
    private String detectFrameworkFromSource(Path root) {
        // Check manage.py first — definitive Django indicator
        if (Files.isRegularFile(root.resolve("manage.py"))) return "django";

        // Scan top-level Python files for framework imports
        for (String candidate : List.of("main.py", "app.py", "api.py", "server.py", "application.py", "wsgi.py", "asgi.py")) {
            Path file = root.resolve(candidate);
            if (!Files.isRegularFile(file)) continue;
            try {
                String content = Files.readString(file);
                if (content.contains("from fastapi") || content.contains("import fastapi") || content.contains("FastAPI(")) return "fastapi";
                if (content.contains("from flask") || content.contains("import flask") || content.contains("Flask(")) return "flask";
                if (content.contains("from starlette") || content.contains("import starlette") || content.contains("Starlette(")) return "starlette";
                if (content.contains("from django") || content.contains("import django")) return "django";
                if (content.contains("from quart") || content.contains("import quart") || content.contains("Quart(")) return "quart";
                if (content.contains("from falcon") || content.contains("import falcon") || content.contains("falcon.App(") || content.contains("falcon.API(")) return "falcon";
                if (content.contains("from bottle") || content.contains("import bottle") || content.contains("Bottle(")) return "bottle";
                if (content.contains("from pyramid") || content.contains("import pyramid")) return "pyramid";
                if (content.contains("from tornado") || content.contains("import tornado")) return "tornado";
            } catch (IOException ignored) {}
        }

        // Check requirements.txt for framework dependencies
        Path reqs = root.resolve("requirements.txt");
        if (Files.isRegularFile(reqs)) {
            try {
                String content = Files.readString(reqs).toLowerCase();
                if (content.contains("django")) return "django";
                if (content.contains("fastapi")) return "fastapi";
                if (content.contains("flask")) return "flask";
                if (content.contains("starlette")) return "starlette";
                if (content.contains("quart")) return "quart";
                if (content.contains("falcon")) return "falcon";
                if (content.contains("bottle")) return "bottle";
                if (content.contains("pyramid")) return "pyramid";
                if (content.contains("tornado")) return "tornado";
            } catch (IOException ignored) {}
        }
        return null;
    }

    /**
     * Discover WSGI app object (Flask, Bottle, Falcon) from source files.
     * Returns module:varname format for gunicorn.
     */
    private Optional<String> resolveWsgiApp(Path root, Pattern appPattern) {
        for (String candidate : List.of("app.py", "main.py", "application.py", "api.py", "server.py", "wsgi.py")) {
            Path file = root.resolve(candidate);
            if (!Files.isRegularFile(file)) continue;
            try {
                String content = Files.readString(file);
                Matcher matcher = appPattern.matcher(content);
                if (matcher.find()) {
                    String varName = matcher.group(1);
                    return Optional.of(stripPy(candidate) + ":" + varName);
                }
            } catch (IOException ignored) {}
        }
        return Optional.empty();
    }
}
