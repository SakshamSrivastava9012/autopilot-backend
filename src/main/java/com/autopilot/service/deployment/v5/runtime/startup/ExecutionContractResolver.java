package com.autopilot.service.deployment.v5.runtime.startup;

import com.autopilot.analyzer.model.ServiceConfig;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ExecutionContractResolver {

    public ExecutionContract resolve(ServiceConfig service) {
        if (service.getPythonRuntimeContext() != null && service.getPythonRuntimeContext().getExecutionContract() != null) {
            ExecutionContract discovered = service.getPythonRuntimeContext().getExecutionContract();
            int currentPort = service.getPort() != null ? service.getPort() : 8080;
            List<String> newArgs = new ArrayList<>(discovered.getArguments());
            if (discovered.getFramework() == Framework.DJANGO) {
                for (int i = 0; i < newArgs.size(); i++) {
                    if (newArgs.get(i).startsWith("0.0.0.0:")) {
                        newArgs.set(i, "0.0.0.0:" + currentPort);
                    }
                }
            } else if (discovered.getFramework() == Framework.FASTAPI) {
                for (int i = 0; i < newArgs.size() - 1; i++) {
                    if ("--port".equals(newArgs.get(i))) {
                        newArgs.set(i + 1, String.valueOf(currentPort));
                    }
                }
            }

            Map<String, String> mergedEnv = new HashMap<>(discovered.getEnvironment());
            if (service.getPythonRuntimeContext().getEnvironment() != null) {
                mergedEnv.putAll(service.getPythonRuntimeContext().getEnvironment());
            }

            String executable = discovered.getExecutable();
            List<String> finalArgs = newArgs;
            if (service.getStartCommand() != null && !service.getStartCommand().trim().isEmpty()) {
                String custom = service.getStartCommand().trim();
                String[] parts = custom.split("\\s+");
                int idx = 0;
                while (idx < parts.length && parts[idx].contains("=")) {
                    String[] envPart = parts[idx].split("=", 2);
                    if (envPart.length == 2) {
                        mergedEnv.put(envPart[0], envPart[1]);
                    }
                    idx++;
                }
                if (idx < parts.length) {
                    executable = parts[idx];
                    finalArgs = new ArrayList<>();
                    for (int i = idx + 1; i < parts.length; i++) {
                        finalArgs.add(parts[i]);
                    }
                }
            }

            return ExecutionContract.builder()
                    .framework(discovered.getFramework())
                    .runtime(discovered.getRuntime())
                    .executable(executable)
                    .arguments(finalArgs)
                    .environment(mergedEnv)
                    .workingDirectory(discovered.getWorkingDirectory())
                    .startupStrategy(discovered.getStartupStrategy())
                    .shutdownStrategy(discovered.getShutdownStrategy())
                    .healthStrategy(discovered.getHealthStrategy())
                    .migrationStrategy(discovered.getMigrationStrategy())
                    .verificationStrategy(discovered.getVerificationStrategy())
                    .shellExecution(discovered.isShellExecution())
                    .build();
        }

        String frameworkStr = service.getFramework() != null ? service.getFramework().toUpperCase() : "GENERIC";
        String langStr = service.getLanguage() != null ? service.getLanguage().toUpperCase() : "GENERIC";

        Framework framework = Framework.GENERIC;
        Runtime runtime = Runtime.GENERIC;

        // Resolve Framework
        try {
            if (frameworkStr.contains("SPRING")) {
                framework = Framework.SPRING_BOOT;
            } else if (frameworkStr.contains("DJANGO")) {
                framework = Framework.DJANGO;
            } else if (frameworkStr.contains("FASTAPI")) {
                framework = Framework.FASTAPI;
            } else if (frameworkStr.contains("FLASK")) {
                framework = Framework.FLASK;
            } else if (frameworkStr.contains("EXPRESS")) {
                framework = Framework.EXPRESS;
            } else if (frameworkStr.contains("NEST")) {
                framework = Framework.NESTJS;
            } else if (frameworkStr.contains("NEXT")) {
                framework = Framework.NEXTJS;
            } else if (frameworkStr.contains("REACT")) {
                framework = Framework.REACT;
            } else if (frameworkStr.contains("VUE")) {
                framework = Framework.VUE;
            } else if (frameworkStr.contains("NUXT")) {
                framework = Framework.NUXT;
            } else if (frameworkStr.contains("ANGULAR")) {
                framework = Framework.ANGULAR;
            } else if (frameworkStr.contains("GO")) {
                framework = Framework.GO;
            } else if (frameworkStr.contains("RUST")) {
                framework = Framework.RUST;
            } else if (frameworkStr.contains("DOTNET") || frameworkStr.contains(".NET")) {
                framework = Framework.DOTNET;
            } else if (frameworkStr.contains("PHP") || frameworkStr.contains("LARAVEL")) {
                framework = Framework.PHP;
            } else if (frameworkStr.contains("RUBY") || frameworkStr.contains("RAILS")) {
                framework = Framework.RUBY;
            } else {
                framework = Framework.valueOf(frameworkStr.replace("-", "_"));
            }
        } catch (Exception e) {
            // fallback based on language
            if (langStr.contains("JAVASCRIPT") || langStr.contains("TYPESCRIPT") || langStr.contains("NODE") || langStr.contains("JS") || langStr.contains("TS")) framework = Framework.EXPRESS;
            else if (langStr.contains("JAVA")) framework = Framework.SPRING_BOOT;
            else if (langStr.contains("PYTHON")) framework = Framework.DJANGO;
            else if (langStr.contains("GO")) framework = Framework.GO;
            else if (langStr.contains("RUST")) framework = Framework.RUST;
        }

        // Resolve Runtime
        if (langStr.contains("JAVASCRIPT") || langStr.contains("TYPESCRIPT") || langStr.contains("NODE") || langStr.contains("JS") || langStr.contains("TS")) {
            runtime = Runtime.NODE;
        } else if (langStr.contains("JAVA")) {
            runtime = Runtime.JAVA;
        } else if (langStr.contains("PYTHON")) {
            runtime = Runtime.PYTHON;
        } else if (langStr.contains("GO")) {
            runtime = Runtime.GO;
        } else if (langStr.contains("RUST")) {
            runtime = Runtime.RUST;
        } else if (langStr.contains("DOTNET") || langStr.contains(".NET")) {
            runtime = Runtime.DOTNET;
        } else if (langStr.contains("PHP")) {
            runtime = Runtime.PHP;
        } else if (langStr.contains("RUBY")) {
            runtime = Runtime.RUBY;
        } else if (framework == Framework.DJANGO || framework == Framework.FASTAPI || framework == Framework.FLASK) {
            runtime = Runtime.PYTHON;
        } else if (framework == Framework.SPRING_BOOT || framework == Framework.QUARKUS || framework == Framework.MICRONAUT) {
            runtime = Runtime.JAVA;
        } else if (framework == Framework.EXPRESS || framework == Framework.NESTJS || framework == Framework.NEXTJS) {
            runtime = Runtime.NODE;
        }

        int port = service.getPort() != null ? service.getPort() : 8080;
        Map<String, String> env = new HashMap<>();

        if (service.getPythonRuntimeContext() != null && service.getPythonRuntimeContext().getEnvironment() != null) {
            env.putAll(service.getPythonRuntimeContext().getEnvironment());
        }

        String executable = "";
        List<String> arguments = new ArrayList<>();
        StartupStrategy startupStrategy = StartupStrategy.RUN;
        ShutdownStrategy shutdownStrategy = ShutdownStrategy.SIGTERM;
        HealthStrategy healthStrategy = HealthStrategy.HTTP_GET;
        MigrationStrategy migrationStrategy = MigrationStrategy.NONE;
        VerificationStrategy verificationStrategy = VerificationStrategy.HTTP_PING;
        boolean shellExecution = false;

        // Custom config mapping based on Framework & Runtime
        switch (framework) {
            case SPRING_BOOT:
            case SPRING:
            case QUARKUS:
            case MICRONAUT:
                executable = "java";
                arguments.addAll(Arrays.asList("-jar", "app.jar"));
                env.put("SPRING_PROFILES_ACTIVE", "production");
                migrationStrategy = MigrationStrategy.SPRING_MIGRATE;
                break;

            case DJANGO:
                executable = "python";
                arguments.addAll(Arrays.asList("manage.py", "runserver", "0.0.0.0:" + port));
                env.put("DJANGO_SETTINGS_MODULE", "backend.settings");
                migrationStrategy = MigrationStrategy.DJANGO_MIGRATE;
                break;

            case FASTAPI:
                executable = "uvicorn";
                arguments.addAll(Arrays.asList("main:app", "--host", "0.0.0.0", "--port", String.valueOf(port)));
                env.put("PYTHONUNBUFFERED", "1");
                break;

            case FLASK:
                executable = "python";
                arguments.addAll(Arrays.asList("app.py"));
                env.put("FLASK_ENV", "production");
                break;

            case EXPRESS:
            case NESTJS:
                executable = "node";
                arguments.add("server.js");
                env.put("NODE_ENV", "production");
                break;

            case NEXTJS:
                executable = "node";
                arguments.addAll(Arrays.asList("node_modules/.bin/next", "start", "-p", String.valueOf(port)));
                env.put("NODE_ENV", "production");
                break;

            case REACT:
            case VUE:
            case NUXT:
            case ANGULAR:
                executable = "nginx";
                arguments.addAll(Arrays.asList("-g", "daemon off;"));
                verificationStrategy = VerificationStrategy.HTTP_PING;
                break;

            case GO:
                executable = "./server";
                break;

            case RUST:
                executable = "./application";
                env.put("RUST_LOG", "info");
                break;

            case DOTNET:
                executable = "dotnet";
                arguments.add("Application.dll");
                env.put("ASPNETCORE_ENVIRONMENT", "Production");
                break;

            case PHP:
                executable = "php";
                arguments.addAll(Arrays.asList("artisan", "serve", "--host", "0.0.0.0", "--port", String.valueOf(port)));
                break;

            case RUBY:
                executable = "bundle";
                arguments.addAll(Arrays.asList("exec", "rails", "server", "-b", "0.0.0.0", "-p", String.valueOf(port)));
                break;

            default:
                executable = "node";
                arguments.add("index.js");
                break;
        }

        // Allow overrides if custom start command is explicitly configured
        if (service.getStartCommand() != null && !service.getStartCommand().trim().isEmpty()) {
            String custom = service.getStartCommand().trim();
            String[] parts = custom.split("\\s+");

            int idx = 0;
            while (idx < parts.length && parts[idx].contains("=")) {
                String[] envPart = parts[idx].split("=", 2);
                if (envPart.length == 2) {
                    env.put(envPart[0], envPart[1]);
                }
                idx++;
            }

            if (idx < parts.length) {
                executable = parts[idx];
                arguments.clear();
                for (int i = idx + 1; i < parts.length; i++) {
                    arguments.add(parts[i]);
                }
            }
        }

        return ExecutionContract.builder()
                .framework(framework)
                .runtime(runtime)
                .executable(executable)
                .arguments(arguments)
                .environment(env)
                .workingDirectory("/app")
                .startupStrategy(startupStrategy)
                .shutdownStrategy(shutdownStrategy)
                .healthStrategy(healthStrategy)
                .migrationStrategy(migrationStrategy)
                .verificationStrategy(verificationStrategy)
                .shellExecution(shellExecution)
                .build();
    }
}
