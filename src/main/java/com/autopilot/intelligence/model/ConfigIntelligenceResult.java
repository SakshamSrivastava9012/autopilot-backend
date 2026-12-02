package com.autopilot.intelligence.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Complete output of the Configuration Intelligence Pipeline.
 * Contains every detected config, secret, dependency, and the injection plan.
 */
public class ConfigIntelligenceResult {

    private List<ConfigEntry> entries = new ArrayList<>();
    private List<String> referencedEnvVars = new ArrayList<>();
    private List<String> databases = new ArrayList<>();
    private List<String> caches = new ArrayList<>();
    private Map<String, String> envMap = new HashMap<>();
    private List<String> dockerEnvFlags = new ArrayList<>();
    private List<String> sanitizedFiles = new ArrayList<>();
    private List<String> configFiles = new ArrayList<>();

    public ConfigIntelligenceResult() {}

    public ConfigIntelligenceResult(List<ConfigEntry> entries, List<String> referencedEnvVars, List<String> databases,
                                  List<String> caches, Map<String, String> envMap, List<String> dockerEnvFlags,
                                  List<String> sanitizedFiles, List<String> configFiles) {
        this.entries = entries != null ? entries : new ArrayList<>();
        this.referencedEnvVars = referencedEnvVars != null ? referencedEnvVars : new ArrayList<>();
        this.databases = databases != null ? databases : new ArrayList<>();
        this.caches = caches != null ? caches : new ArrayList<>();
        this.envMap = envMap != null ? envMap : new HashMap<>();
        this.dockerEnvFlags = dockerEnvFlags != null ? dockerEnvFlags : new ArrayList<>();
        this.sanitizedFiles = sanitizedFiles != null ? sanitizedFiles : new ArrayList<>();
        this.configFiles = configFiles != null ? configFiles : new ArrayList<>();
    }

    public List<ConfigEntry> getEntries() { return entries; }
    public void setEntries(List<ConfigEntry> entries) { this.entries = entries; }

    public List<String> getReferencedEnvVars() { return referencedEnvVars; }
    public void setReferencedEnvVars(List<String> referencedEnvVars) { this.referencedEnvVars = referencedEnvVars; }

    public List<String> getDatabases() { return databases; }
    public void setDatabases(List<String> databases) { this.databases = databases; }

    public List<String> getCaches() { return caches; }
    public void setCaches(List<String> caches) { this.caches = caches; }

    public Map<String, String> getEnvMap() { return envMap; }
    public void setEnvMap(Map<String, String> envMap) { this.envMap = envMap; }

    public List<String> getDockerEnvFlags() { return dockerEnvFlags; }
    public void setDockerEnvFlags(List<String> dockerEnvFlags) { this.dockerEnvFlags = dockerEnvFlags; }

    public List<String> getSanitizedFiles() { return sanitizedFiles; }
    public void setSanitizedFiles(List<String> sanitizedFiles) { this.sanitizedFiles = sanitizedFiles; }

    public List<String> getConfigFiles() { return configFiles; }
    public void setConfigFiles(List<String> configFiles) { this.configFiles = configFiles; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private List<ConfigEntry> entries = new ArrayList<>();
        private List<String> referencedEnvVars = new ArrayList<>();
        private List<String> databases = new ArrayList<>();
        private List<String> caches = new ArrayList<>();
        private Map<String, String> envMap = new HashMap<>();
        private List<String> dockerEnvFlags = new ArrayList<>();
        private List<String> sanitizedFiles = new ArrayList<>();
        private List<String> configFiles = new ArrayList<>();

        public Builder entries(List<ConfigEntry> entries) { this.entries = entries; return this; }
        public Builder referencedEnvVars(List<String> referencedEnvVars) { this.referencedEnvVars = referencedEnvVars; return this; }
        public Builder databases(List<String> databases) { this.databases = databases; return this; }
        public Builder caches(List<String> caches) { this.caches = caches; return this; }
        public Builder envMap(Map<String, String> envMap) { this.envMap = envMap; return this; }
        public Builder dockerEnvFlags(List<String> dockerEnvFlags) { this.dockerEnvFlags = dockerEnvFlags; return this; }
        public Builder sanitizedFiles(List<String> sanitizedFiles) { this.sanitizedFiles = sanitizedFiles; return this; }
        public Builder configFiles(List<String> configFiles) { this.configFiles = configFiles; return this; }

        public ConfigIntelligenceResult build() {
            return new ConfigIntelligenceResult(entries, referencedEnvVars, databases, caches, envMap, dockerEnvFlags, sanitizedFiles, configFiles);
        }
    }
}
