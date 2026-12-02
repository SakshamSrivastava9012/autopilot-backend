package com.autopilot.analyzer.model;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthority;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthorityViolationException;
import java.util.List;

public class RepoAnalysisResult {

    public String getStartCommand() {
        if (RuntimeAuthority.isBuildCompleted()) {
            throw new RuntimeAuthorityViolationException("Accessing RepositoryAnalysis.startCommand after build completion is forbidden.");
        }
        return null;
    }

    private List<ServiceConfig> services;
    private boolean dockerized;
    private boolean monoRepo;

    public RepoAnalysisResult() {}

    public RepoAnalysisResult(List<ServiceConfig> services, boolean dockerized, boolean monoRepo) {
        this.services = services;
        this.dockerized = dockerized;
        this.monoRepo = monoRepo;
    }

    public List<ServiceConfig> getServices() { return services; }
    public void setServices(List<ServiceConfig> services) { this.services = services; }

    public boolean isDockerized() { return dockerized; }
    public void setDockerized(boolean dockerized) { this.dockerized = dockerized; }

    public boolean isMonoRepo() { return monoRepo; }
    public void setMonoRepo(boolean monoRepo) { this.monoRepo = monoRepo; }
}