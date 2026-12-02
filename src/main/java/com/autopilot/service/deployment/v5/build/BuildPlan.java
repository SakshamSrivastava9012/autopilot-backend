package com.autopilot.service.deployment.v5.build;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthority;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthorityViolationException;

import java.util.List;
import java.util.Map;

/**
 * Build strategy determined by the BuildStrategyResolver.
 * Describes HOW to build — never executes the build itself.
 *
 * @since V5.3 — ADR-006
 */
public class BuildPlan {
    private String serviceId;
    private String strategy;          // DOCKERFILE, BUILDPACK, MAVEN, GRADLE, NPM, VITE, NEXTJS, PYTHON, GO, RUST, STATIC
    private String baseImage;         // e.g. "eclipse-temurin:21-jre", "node:20-alpine"
    private String buildCommand;      // e.g. "mvn package -DskipTests", "npm run build"
    private String devCommand;        // e.g. "npm run dev", "python app.py"
    private String runtimeExpectation;// e.g. "Node runtime", "Python runtime", "Nginx runtime"
    private String dockerfilePath;    // null if auto-generated
    private boolean usesCustomDockerfile;
    private List<String> buildArgs;
    private Map<String, String> labels;
    private List<String> warnings;
    private int confidence;

    public BuildPlan() {}

    public BuildPlan(String strategy, String baseImage, String buildCommand,
                     String devCommand, String runtimeExpectation,
                     String dockerfilePath, boolean usesCustomDockerfile,
                     List<String> buildArgs, Map<String, String> labels,
                     List<String> warnings, int confidence) {
        if (strategy == null || strategy.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("BuildPlan", "strategy", "strategy is required");
        }
        if (baseImage == null || baseImage.isBlank()) {
            throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException("BuildPlan", "baseImage", "baseImage is required");
        }
        this.strategy = strategy;
        this.baseImage = baseImage;
        this.buildCommand = buildCommand;
        this.devCommand = devCommand;
        this.runtimeExpectation = runtimeExpectation;
        this.dockerfilePath = dockerfilePath;
        this.usesCustomDockerfile = usesCustomDockerfile;
        this.buildArgs = buildArgs;
        this.labels = labels;
        this.warnings = warnings;
        this.confidence = confidence;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }

    public String getStartCommand() {
        if (RuntimeAuthority.isBuildCompleted(this.serviceId)) {
            throw new RuntimeAuthorityViolationException("Accessing BuildPlan.startCommand after build completion is forbidden.");
        }
        return devCommand;
    }

    public String getBaseImage() { return baseImage; }
    public void setBaseImage(String baseImage) { this.baseImage = baseImage; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getDevCommand() { return devCommand; }
    public void setDevCommand(String devCommand) { this.devCommand = devCommand; }

    public String getRuntimeExpectation() { return runtimeExpectation; }
    public void setRuntimeExpectation(String runtimeExpectation) { this.runtimeExpectation = runtimeExpectation; }

    public String getDockerfilePath() { return dockerfilePath; }
    public void setDockerfilePath(String dockerfilePath) { this.dockerfilePath = dockerfilePath; }

    public boolean isUsesCustomDockerfile() { return usesCustomDockerfile; }
    public void setUsesCustomDockerfile(boolean usesCustomDockerfile) { this.usesCustomDockerfile = usesCustomDockerfile; }

    public List<String> getBuildArgs() { return buildArgs; }
    public void setBuildArgs(List<String> buildArgs) { this.buildArgs = buildArgs; }

    public Map<String, String> getLabels() { return labels; }
    public void setLabels(Map<String, String> labels) { this.labels = labels; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public int getConfidence() { return confidence; }
    public void setConfidence(int confidence) { this.confidence = confidence; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private String strategy;
        private String baseImage;
        private String buildCommand;
        private String devCommand;
        private String runtimeExpectation;
        private String dockerfilePath;
        private boolean usesCustomDockerfile;
        private List<String> buildArgs;
        private Map<String, String> labels;
        private List<String> warnings;
        private int confidence;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder strategy(String strategy) { this.strategy = strategy; return this; }
        public Builder baseImage(String baseImage) { this.baseImage = baseImage; return this; }
        public Builder buildCommand(String buildCommand) { this.buildCommand = buildCommand; return this; }
        public Builder devCommand(String devCommand) { this.devCommand = devCommand; return this; }
        public Builder runtimeExpectation(String runtimeExpectation) { this.runtimeExpectation = runtimeExpectation; return this; }
        public Builder dockerfilePath(String dockerfilePath) { this.dockerfilePath = dockerfilePath; return this; }
        public Builder usesCustomDockerfile(boolean usesCustomDockerfile) { this.usesCustomDockerfile = usesCustomDockerfile; return this; }
        public Builder buildArgs(List<String> buildArgs) { this.buildArgs = buildArgs; return this; }
        public Builder labels(Map<String, String> labels) { this.labels = labels; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
        public Builder confidence(int confidence) { this.confidence = confidence; return this; }

        public BuildPlan build() {
            BuildPlan plan = new BuildPlan(strategy, baseImage, buildCommand, devCommand, runtimeExpectation, dockerfilePath,
                    usesCustomDockerfile, buildArgs, labels, warnings, confidence);
            plan.setServiceId(serviceId);
            return plan;
        }
    }
}
