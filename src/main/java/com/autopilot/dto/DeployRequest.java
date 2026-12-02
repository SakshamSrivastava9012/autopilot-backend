package com.autopilot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DeployRequest {

    private String repoUrl;
    private String branch;
    private String projectName;

    // MANAGED (deploy on Autopilot's AWS) | BYOC (user provides their own AWS ARN)
    // Defaults to BYOC for backward compatibility
    private String deploymentMode;

    private String buildCommand;
    private String startCommand;

    private Integer port;
    private String environment;

    // traffic estimate
    private Integer expectedUsers;   // e.g. 100, 1000, 10000

    // AWS config (required for BYOC, ignored for MANAGED)
    private String awsRoleArn;
    private String awsRegion;

    // Custom environment variables
    private Map<String, String> envVars;

    private String instanceTypeOverride;

    public String getRepoUrl() { return repoUrl; }
    public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getDeploymentMode() { return deploymentMode; }
    public void setDeploymentMode(String deploymentMode) { this.deploymentMode = deploymentMode; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }

    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }

    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }

    public Integer getExpectedUsers() { return expectedUsers; }
    public void setExpectedUsers(Integer expectedUsers) { this.expectedUsers = expectedUsers; }

    public String getAwsRoleArn() { return awsRoleArn; }
    public void setAwsRoleArn(String awsRoleArn) { this.awsRoleArn = awsRoleArn; }

    public String getAwsRegion() { return awsRegion; }
    public void setAwsRegion(String awsRegion) { this.awsRegion = awsRegion; }

    public Map<String, String> getEnvVars() { return envVars; }
    public void setEnvVars(Map<String, String> envVars) { this.envVars = envVars; }

    public String getInstanceTypeOverride() { return instanceTypeOverride; }
    public void setInstanceTypeOverride(String instanceTypeOverride) { this.instanceTypeOverride = instanceTypeOverride; }
}