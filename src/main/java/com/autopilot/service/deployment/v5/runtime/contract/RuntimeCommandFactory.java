package com.autopilot.service.deployment.v5.runtime.contract;

import com.autopilot.service.deployment.validation.PipelineLogger;
import java.util.*;

public class RuntimeCommandFactory {

    public enum CommandType {
        STARTUP,
        MIGRATION,
        HEALTH_CHECK,
        COLLECT_STATIC,
        CACHE_WARMUP,
        BUILD,
        COMPILE,
        SEED,
        SMOKE_TEST,
        WORKER,
        BACKGROUND_JOB
    }

    public static List<String> generate(RuntimeExecutionContract contract, CommandType type) {
        PipelineLogger.logEnter("RuntimeCommandFactory", "generate", contract, type);
        String exec = contract.getResolvedExecutable();
        if (exec == null || exec.trim().isEmpty()) {
            throw new IllegalArgumentException("No resolved executable in contract");
        }

        String framework = contract.getFramework() != null ? contract.getFramework().toLowerCase() : "";

        List<String> command = switch (type) {
            case STARTUP -> {
                List<String> baseCmd = null;
                if (contract.getStartupCommand() != null && !contract.getStartupCommand().isEmpty()) {
                    baseCmd = contract.getStartupCommand();
                } else if (contract.getStartupArguments() != null && !contract.getStartupArguments().isEmpty()) {
                    baseCmd = new ArrayList<>();
                    baseCmd.add(exec);
                    baseCmd.addAll(contract.getStartupArguments());
                } else if (contract.getResolvedCmd() != null && !contract.getResolvedCmd().isEmpty()) {
                    baseCmd = contract.getResolvedCmd();
                }

                if (baseCmd != null) {
                    yield ensureStartsWithExecutable(baseCmd, exec);
                }

                if (framework.contains("django")) {
                    yield List.of(exec, "manage.py", "runserver", "0.0.0.0:8000");
                } else if (framework.contains("fastapi")) {
                    yield List.of(exec, "-m", "uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000");
                } else if (framework.contains("flask")) {
                    yield List.of(exec, "app.py");
                } else if (framework.contains("spring") || framework.contains("quarkus")) {
                    yield List.of(exec, "-jar", "app.jar");
                } else if (framework.contains("express") || framework.contains("nest")) {
                    yield List.of(exec, "server.js");
                } else if (framework.contains("next")) {
                    yield List.of(exec, "node_modules/.bin/next", "start");
                } else if (framework.contains("laravel")) {
                    yield List.of(exec, "artisan", "serve", "--host=0.0.0.0", "--port=8000");
                } else if (framework.contains("rails")) {
                    yield List.of(exec, "exec", "rails", "server", "-b", "0.0.0.0");
                }
                yield List.of(exec);
            }
            case MIGRATION -> {
                if (contract.getMigrationCommand() != null && !contract.getMigrationCommand().isBlank()) {
                    List<String> list = List.of(contract.getMigrationCommand().trim().split("\\s+"));
                    yield ensureStartsWithExecutable(list, exec);
                }
                if (framework.contains("django")) {
                    yield List.of(exec, "manage.py", "migrate", "--noinput");
                } else if (framework.contains("rails")) {
                    yield List.of(exec, "exec", "rails", "db:migrate");
                } else if (framework.contains("laravel")) {
                    yield List.of(exec, "artisan", "migrate", "--force");
                }
                yield null;
            }
            case HEALTH_CHECK -> {
                if (framework.contains("django")) {
                    yield List.of(exec, "manage.py", "check");
                }
                yield (contract.getHealthCommand() != null && !contract.getHealthCommand().isBlank())
                    ? ensureStartsWithExecutable(List.of(contract.getHealthCommand().trim().split("\\s+")), exec) : null;
            }
            case COLLECT_STATIC -> {
                if (contract.getCollectStaticCommand() != null && !contract.getCollectStaticCommand().isBlank()) {
                    List<String> list = List.of(contract.getCollectStaticCommand().trim().split("\\s+"));
                    yield ensureStartsWithExecutable(list, exec);
                }
                if (framework.contains("django")) {
                    yield List.of(exec, "manage.py", "collectstatic", "--noinput");
                }
                yield null;
            }
            case CACHE_WARMUP -> {
                if (contract.getCacheWarmupCommand() != null && !contract.getCacheWarmupCommand().isBlank()) {
                    List<String> list = List.of(contract.getCacheWarmupCommand().trim().split("\\s+"));
                    yield ensureStartsWithExecutable(list, exec);
                }
                yield null;
            }
            case SMOKE_TEST -> {
                String flag = exec.contains("java") ? "-version" : "--version";
                yield List.of(exec, flag);
            }
            default -> List.of(exec);
        };

        if (command != null) {
            verifyCommand("RuntimeCommandFactory", "generate", String.join(" ", command), contract);
        }
        PipelineLogger.logExit("RuntimeCommandFactory", "generate", command);
        return command;
    }

    public static List<String> ensureStartsWithExecutable(List<String> command, String exec) {
        if (command == null || command.isEmpty()) {
            return List.of(exec);
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i < command.size(); i++) {
            String token = command.get(i);
            if (i > 0 && (command.get(i-1).equals("&&") || command.get(i-1).equals("||") || command.get(i-1).equals(";"))) {
                if (token.equals("python") || token.equals("python3") || token.equals("node") || token.equals("java") || token.equals("dotnet") || token.equals("ruby") || token.equals("php") || token.equals("bundle")) {
                    result.add(exec);
                } else if (token.equals("gunicorn") && (exec.contains("python") || exec.contains("py"))) {
                    result.add(exec);
                    result.add("-m");
                    result.add("gunicorn");
                } else if (token.equals("uvicorn") && (exec.contains("python") || exec.contains("py"))) {
                    result.add(exec);
                    result.add("-m");
                    result.add("uvicorn");
                } else {
                    result.add(token);
                }
            } else {
                if (i == 0) {
                    if (token.equals("python") || token.equals("python3") || token.equals("node") || token.equals("java") || token.equals("dotnet") || token.equals("ruby") || token.equals("php") || token.equals("bundle")) {
                        result.add(exec);
                    } else if (token.equals("gunicorn") && (exec.contains("python") || exec.contains("py"))) {
                        result.add(exec);
                        result.add("-m");
                        result.add("gunicorn");
                    } else if (token.equals("uvicorn") && (exec.contains("python") || exec.contains("py"))) {
                        result.add(exec);
                        result.add("-m");
                        result.add("uvicorn");
                    } else if (!token.equals(exec) && !token.startsWith(exec)) {
                        String expectedName = exec.substring(exec.lastIndexOf('/') + 1);
                        String firstWordName = token.substring(token.lastIndexOf('/') + 1);
                        if (!firstWordName.equals(expectedName)) {
                            result.add(exec);
                            result.add(token);
                        } else {
                            result.add(token);
                        }
                    } else {
                        result.add(token);
                    }
                } else {
                    result.add(token);
                }
            }
        }
        return result;
    }

    public static void verifyCommand(String className, String methodName, String generatedCommand, RuntimeExecutionContract contract) {
        PipelineLogger.logEnter("RuntimeCommandFactory", "verifyCommand", className, methodName, generatedCommand, contract);
        if (contract == null) {
            PipelineLogger.logExit("RuntimeCommandFactory", "verifyCommand", null);
            return;
        }
        String expected = contract.getResolvedExecutable();
        if (expected == null || expected.isBlank()) {
            PipelineLogger.logExit("RuntimeCommandFactory", "verifyCommand", null);
            return;
        }

        String trimmed = generatedCommand.trim();
        String[] tokens = trimmed.split("\\s+");
        int idx = 0;
        while (idx < tokens.length && tokens[idx].contains("=")) {
            idx++;
        }
        if (idx >= tokens.length) {
            throw new RuntimeContractViolationException(className, methodName, generatedCommand, expected, "");
        }
        String actual = tokens[idx];
        String expectedName = expected.substring(expected.lastIndexOf('/') + 1);
        String actualName = actual.substring(actual.lastIndexOf('/') + 1);
        if (!actualName.equals(expectedName) && !actual.equals(expected)) {
            throw new RuntimeContractViolationException(className, methodName, generatedCommand, expected, actual);
        }
        PipelineLogger.logExit("RuntimeCommandFactory", "verifyCommand", null);
    }
}
