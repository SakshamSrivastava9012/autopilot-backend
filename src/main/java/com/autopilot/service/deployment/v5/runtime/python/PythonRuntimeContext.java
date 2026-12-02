package com.autopilot.service.deployment.v5.runtime.python;

import com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable Python runtime metadata resolved once during repository analysis.
 */
public final class PythonRuntimeContext {
    private final String framework;
    private final String resolvedPythonExecutable;
    private final String resolvedProjectRoot;
    private final String resolvedPackageName;
    private final String resolvedSettingsModule;
    private final String resolvedManagePy;
    private final String resolvedWsgiModule;
    private final String resolvedAsgiModule;
    private final String resolvedRequirementsFile;
    private final String resolvedDependencyManager;
    private final String resolvedStartupStrategy;
    private final String resolvedBuildCommand;
    private final String resolvedStartCommand;
    private final Integer resolvedContainerPort;
    private final Map<String, String> environment;
    private final ExecutionContract executionContract;

    private PythonRuntimeContext(Builder b) {
        this.framework = b.framework;
        this.resolvedPythonExecutable = b.resolvedPythonExecutable;
        this.resolvedProjectRoot = b.resolvedProjectRoot;
        this.resolvedPackageName = b.resolvedPackageName;
        this.resolvedSettingsModule = b.resolvedSettingsModule;
        this.resolvedManagePy = b.resolvedManagePy;
        this.resolvedWsgiModule = b.resolvedWsgiModule;
        this.resolvedAsgiModule = b.resolvedAsgiModule;
        this.resolvedRequirementsFile = b.resolvedRequirementsFile;
        this.resolvedDependencyManager = b.resolvedDependencyManager;
        this.resolvedStartupStrategy = b.resolvedStartupStrategy;
        this.resolvedBuildCommand = b.resolvedBuildCommand;
        this.resolvedStartCommand = b.resolvedStartCommand;
        this.resolvedContainerPort = b.resolvedContainerPort;
        this.environment = b.environment != null
                ? Collections.unmodifiableMap(new LinkedHashMap<>(b.environment))
                : Collections.emptyMap();
        this.executionContract = b.executionContract;
    }

    public String getFramework() { return framework; }
    public String getResolvedPythonExecutable() { return resolvedPythonExecutable; }
    public String getResolvedProjectRoot() { return resolvedProjectRoot; }
    public String getResolvedPackageName() { return resolvedPackageName; }
    public String getResolvedSettingsModule() { return resolvedSettingsModule; }
    public String getResolvedManagePy() { return resolvedManagePy; }
    public String getResolvedWsgiModule() { return resolvedWsgiModule; }
    public String getResolvedAsgiModule() { return resolvedAsgiModule; }
    public String getResolvedRequirementsFile() { return resolvedRequirementsFile; }
    public String getResolvedDependencyManager() { return resolvedDependencyManager; }
    public String getResolvedStartupStrategy() { return resolvedStartupStrategy; }
    public String getResolvedBuildCommand() { return resolvedBuildCommand; }
    public String getResolvedStartCommand() { return resolvedStartCommand; }
    public Integer getResolvedContainerPort() { return resolvedContainerPort; }
    public Map<String, String> getEnvironment() { return environment; }
    public ExecutionContract getExecutionContract() { return executionContract; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String framework;
        private String resolvedPythonExecutable = "python";
        private String resolvedProjectRoot;
        private String resolvedPackageName;
        private String resolvedSettingsModule;
        private String resolvedManagePy;
        private String resolvedWsgiModule;
        private String resolvedAsgiModule;
        private String resolvedRequirementsFile;
        private String resolvedDependencyManager;
        private String resolvedStartupStrategy;
        private String resolvedBuildCommand;
        private String resolvedStartCommand;
        private Integer resolvedContainerPort;
        private Map<String, String> environment;
        private ExecutionContract executionContract;

        public Builder framework(String framework) { this.framework = framework; return this; }
        public Builder resolvedPythonExecutable(String v) { this.resolvedPythonExecutable = v; return this; }
        public Builder resolvedProjectRoot(String v) { this.resolvedProjectRoot = v; return this; }
        public Builder resolvedPackageName(String v) { this.resolvedPackageName = v; return this; }
        public Builder resolvedSettingsModule(String v) { this.resolvedSettingsModule = v; return this; }
        public Builder resolvedManagePy(String v) { this.resolvedManagePy = v; return this; }
        public Builder resolvedWsgiModule(String v) { this.resolvedWsgiModule = v; return this; }
        public Builder resolvedAsgiModule(String v) { this.resolvedAsgiModule = v; return this; }
        public Builder resolvedRequirementsFile(String v) { this.resolvedRequirementsFile = v; return this; }
        public Builder resolvedDependencyManager(String v) { this.resolvedDependencyManager = v; return this; }
        public Builder resolvedStartupStrategy(String v) { this.resolvedStartupStrategy = v; return this; }
        public Builder resolvedBuildCommand(String v) { this.resolvedBuildCommand = v; return this; }
        public Builder resolvedStartCommand(String v) { this.resolvedStartCommand = v; return this; }
        public Builder resolvedContainerPort(Integer v) { this.resolvedContainerPort = v; return this; }
        public Builder environment(Map<String, String> v) { this.environment = v; return this; }
        public Builder executionContract(ExecutionContract v) { this.executionContract = v; return this; }
        public PythonRuntimeContext build() { return new PythonRuntimeContext(this); }
    }
}
