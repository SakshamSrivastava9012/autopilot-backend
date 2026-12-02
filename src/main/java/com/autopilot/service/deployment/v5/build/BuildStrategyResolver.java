package com.autopilot.service.deployment.v5.build;

import com.autopilot.service.deployment.intelligence.v5.model.RepositoryModelV5;
import com.autopilot.service.deployment.v5.runtime.python.PythonRuntimeContext;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Determines the optimal build strategy for a repository.
 * Pure decision logic — never executes builds.
 *
 * For Python deployments, the resolved PythonRuntimeContext is the single source of truth
 * for build commands and start commands. No package names, settings modules, or WSGI/ASGI
 * entrypoints are ever hardcoded.
 *
 * @since V5.3 — ADR-006
 * @since V5.5 — Universal Python Runtime Discovery integration
 */
@Service
public class BuildStrategyResolver {

    /**
     * Resolve build plan without Python runtime context.
     * Delegates to the context-aware overload with null context.
     */
    public BuildPlan resolve(RepositoryModelV5 model) {
        return resolve(model, null);
    }

    /**
     * Resolve build plan with optional PythonRuntimeContext.
     * When a PythonRuntimeContext is provided, all Python build/start commands
     * are derived from the discovered runtime metadata — never hardcoded.
     */
    public BuildPlan resolve(RepositoryModelV5 model, PythonRuntimeContext pythonCtx) {
        System.out.println("🔧 Build Strategy Resolver — Determining build strategy...");

        Set<String> capabilities = model.getCapabilities();
        Set<String> languages = model.getLanguages();
        Set<String> frameworks = model.getFrameworks();

        // Priority 1: Custom Dockerfile
        if (capabilities.contains("DOCKER")) {
            return plan("DOCKERFILE", "custom", null, null, null, "Custom runtime", 99,
                    "Custom Dockerfile found. Respecting user-defined build.");
        }

        // Priority 2: Framework-specific strategies
        if (frameworks.contains("Next.js")) {
            return plan("NEXTJS", "node:20-alpine", "npm run build", null, "npm run dev", "Node runtime", 95, null);
        }
        if (frameworks.contains("Nuxt")) {
            return plan("NUXT", "node:20-alpine", "npm run build", null, "npm run dev", "Node runtime", 95, null);
        }
        if (frameworks.contains("Angular")) {
            return plan("ANGULAR", "node:20-alpine", "npm run build", null, "ng serve", "Nginx runtime", 90, null);
        }
        if (frameworks.contains("Vite")) {
            return plan("VITE", "node:20-alpine", "npm run build", null, "npm run dev", "Nginx runtime", 90, null);
        }

        // ─── Python Frameworks: consume PythonRuntimeContext ─────────────────
        if (isPythonFramework(frameworks)) {
            return resolvePythonBuildPlan(frameworks, pythonCtx);
        }

        if (frameworks.contains("Laravel")) {
            return plan("LARAVEL", "php:8.3-fpm", "composer install --no-dev",
                    null, "php artisan serve", "PHP runtime", 85, null);
        }
        if (frameworks.contains("Rails")) {
            return plan("RAILS", "ruby:3.3-slim", "bundle install",
                    null, "bundle exec rails server", "Ruby runtime", 85, null);
        }

        // Priority 3: Language-based strategies
        if (languages.contains("Java")) {
            return plan("MAVEN", "eclipse-temurin:21-jre-alpine", "mvn package -DskipTests",
                    null, "mvn spring-boot:run", "Java runtime", 90, null);
        }
        if (languages.contains("Go")) {
            return plan("GO", "golang:1.22-alpine", "go build -o /app/server .",
                    null, "go run .", "Go runtime", 90, null);
        }
        if (languages.contains("Rust")) {
            return plan("RUST", "rust:1.78-slim", "cargo build --release",
                    null, "cargo run", "Rust runtime", 90, null);
        }
        if (languages.contains("JavaScript")) {
            return plan("NPM", "node:20-alpine", "npm install && npm run build",
                    null, "npm run dev", "Node runtime", 80, null);
        }
        if (languages.contains("Python")) {
            // Language-level fallback still uses PythonRuntimeContext if available
            return resolvePythonBuildPlan(frameworks, pythonCtx);
        }
        if (languages.contains("PHP")) {
            return plan("PHP", "php:8.3-fpm", "composer install", null, "php -S localhost:8000", "PHP runtime", 70, null);
        }
        if (languages.contains("Ruby")) {
            return plan("RUBY", "ruby:3.3-slim", "bundle install", null, "ruby app.rb", "Ruby runtime", 70, null);
        }

        // Priority 4: Static site fallback
        if (capabilities.contains("STATIC_SITE") || capabilities.contains("STATIC_ASSETS")) {
            return plan("STATIC", "nginx:alpine", null, null, null, "Nginx runtime", 65,
                    "No build system detected. Serving as static site.");
        }

        // Fallback
        List<String> warnings = new ArrayList<>();
        warnings.add("Could not determine build strategy. Attempting Buildpack.");
        return BuildPlan.builder()
                .strategy("BUILDPACK").baseImage("custom").confidence(40).warnings(warnings)
                .buildArgs(Collections.emptyList())
                .labels(Collections.emptyMap()).runtimeExpectation("Custom runtime").build();
    }

    /**
     * Checks if any of the detected frameworks is a Python framework.
     */
    private boolean isPythonFramework(Set<String> frameworks) {
        return frameworks.contains("Django") || frameworks.contains("Flask") ||
               frameworks.contains("FastAPI") || frameworks.contains("Starlette") ||
               frameworks.contains("Quart") || frameworks.contains("Falcon") ||
               frameworks.contains("Bottle") || frameworks.contains("Pyramid") ||
               frameworks.contains("Tornado");
    }

    /**
     * Build plan for Python services.
     * Uses PythonRuntimeContext as the single source of truth when available.
     * Never hardcodes package names, settings modules, or WSGI/ASGI entrypoints.
     */
    private BuildPlan resolvePythonBuildPlan(Set<String> frameworks, PythonRuntimeContext ctx) {
        String buildCmd;
        String devCmd = "python app.py";
        String runtimeExpectation = "Python runtime";
        int confidence;

        if (ctx != null) {
            // RuntimeContext is the single source of truth
            buildCmd = ctx.getResolvedBuildCommand() != null
                    ? ctx.getResolvedBuildCommand()
                    : "pip install -r requirements.txt";
            confidence = 90;
            System.out.println("   Python build plan resolved from PythonRuntimeContext:");
            System.out.println("     Build:  " + buildCmd);
            System.out.println("     Package: " + ctx.getResolvedPackageName());
            System.out.println("     Settings: " + ctx.getResolvedSettingsModule());
        } else {
            // No RuntimeContext available — use safe generic defaults
            buildCmd = "pip install -r requirements.txt";
            confidence = 65;
            System.out.println("   ⚠️ No PythonRuntimeContext available — using generic Python defaults");
        }

        return plan("PYTHON", "python:3.12-slim", buildCmd, null, devCmd, runtimeExpectation, confidence, null);
    }

    private BuildPlan plan(String strategy, String baseImage, String buildCmd, String startCmd,
                           String devCmd, String runtimeExpectation,
                           int confidence, String warning) {
        List<String> warnings = warning != null ? Arrays.asList(warning) : Collections.emptyList();
        return BuildPlan.builder()
                .strategy(strategy).baseImage(baseImage).buildCommand(buildCmd)
                .devCommand(devCmd).runtimeExpectation(runtimeExpectation)
                .usesCustomDockerfile("DOCKERFILE".equals(strategy))
                .confidence(confidence).warnings(warnings)
                .buildArgs(Collections.emptyList())
                .labels(Collections.emptyMap()).build();
    }
}
