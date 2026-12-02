package com.autopilot.service.deployment.v5.runtime.startup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ProcessLaunchSpec {

    private final List<String> command;
    private final Map<String, String> environment;
    private final String workingDirectory;
    private final boolean useShell;

    public ProcessLaunchSpec(List<String> command, Map<String, String> environment, String workingDirectory, boolean useShell) {
        this.command = command != null ? Collections.unmodifiableList(new ArrayList<>(command)) : Collections.emptyList();
        this.environment = environment != null ? Collections.unmodifiableMap(new HashMap<>(environment)) : Collections.emptyMap();
        this.workingDirectory = workingDirectory;
        this.useShell = useShell;
        validate();
    }

    public static ProcessLaunchSpec fromCommandString(String commandStr, Map<String, String> environment, String workingDirectory, boolean useShell) {
        if (commandStr == null || commandStr.trim().isEmpty()) {
            throw new InvalidProcessLaunchSpecificationException("Command string is empty");
        }
        String[] tokens = commandStr.trim().split("\\s+");
        Map<String, String> envCopy = new HashMap<>(environment != null ? environment : Collections.emptyMap());

        int idx = 0;
        while (idx < tokens.length && tokens[idx].contains("=")) {
            String[] envPart = tokens[idx].split("=", 2);
            if (envPart.length == 2) {
                envCopy.put(envPart[0], envPart[1]);
            }
            idx++;
        }

        List<String> cmdList = new ArrayList<>();
        for (int i = idx; i < tokens.length; i++) {
            cmdList.add(tokens[i]);
        }
        return new ProcessLaunchSpec(cmdList, envCopy, workingDirectory, useShell);
    }

    private void validate() {
        if (command.isEmpty()) {
            throw new InvalidProcessLaunchSpecificationException("Command list is empty");
        }
        String executable = command.get(0);
        if (executable == null || executable.trim().isEmpty()) {
            throw new InvalidProcessLaunchSpecificationException("Executable is empty");
        }
        if (executable.contains("=")) {
            throw new InvalidProcessLaunchSpecificationException("First command token contains '=': " + executable);
        }
        for (String token : command) {
            if (token != null && token.matches("^[a-zA-Z_][a-zA-Z0-9_]*=.*")) {
                throw new InvalidProcessLaunchSpecificationException("Environment variable assignment appears inside command: " + token);
            }
        }
    }

    public List<String> getCommand() {
        return command;
    }

    public Map<String, String> getEnvironment() {
        return environment;
    }

    public String getWorkingDirectory() {
        return workingDirectory;
    }

    public boolean isUseShell() {
        return useShell;
    }

    @Override
    public String toString() {
        return "ProcessLaunchSpec{" +
                "command=" + command +
                ", environment=" + environment +
                ", workingDirectory='" + workingDirectory + '\'' +
                ", useShell=" + useShell +
                '}';
    }
}
