package com.autopilot.service.deployment.intelligence;

import com.autopilot.analyzer.model.RepoAnalysisResult;

public class ProjectAnalysis {
    private RepoAnalysisResult repoAnalysis;
    private Integer expectedUsers;

    public ProjectAnalysis() {}

    public ProjectAnalysis(RepoAnalysisResult repoAnalysis, Integer expectedUsers) {
        this.repoAnalysis = repoAnalysis;
        this.expectedUsers = expectedUsers;
    }

    public RepoAnalysisResult getRepoAnalysis() { return repoAnalysis; }
    public void setRepoAnalysis(RepoAnalysisResult repoAnalysis) { this.repoAnalysis = repoAnalysis; }

    public Integer getExpectedUsers() { return expectedUsers; }
    public void setExpectedUsers(Integer expectedUsers) { this.expectedUsers = expectedUsers; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private RepoAnalysisResult repoAnalysis;
        private Integer expectedUsers;

        public Builder repoAnalysis(RepoAnalysisResult repoAnalysis) { this.repoAnalysis = repoAnalysis; return this; }
        public Builder expectedUsers(Integer expectedUsers) { this.expectedUsers = expectedUsers; return this; }

        public ProjectAnalysis build() {
            return new ProjectAnalysis(repoAnalysis, expectedUsers);
        }
    }
}
