package com.autopilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "deployments")
public class Deployment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /**
     * The user who owns this deployment.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    /**
     * Denormalized userId for quick queries without joining.
     */
    @Column(name = "user_id", insertable = false, updatable = false)
    private String userId;

    private String projectName;

    private String repoUrl;
    private String accessUrl;
    private String branch;

    private String status;

    @Column(columnDefinition = "LONGTEXT")
    private String logs;
    private Integer port;

    private String environment;

    @Column(columnDefinition = "LONGTEXT")
    private String customEnvVarsJson;

    // traffic estimate
    private Integer expectedUsers;

    // AWS configuration
    private String awsRoleArn;

    private String awsRegion;

    // MANAGED or BYOC
    @Column(name = "deployment_mode")
    private String deploymentMode;

    private String awsAccountId;

    private String ec2KeyPath;

    // Docker / ECR
    private String imageUri;

    // Infrastructure
    private String publicIp;

    // NEW FIELD
    private String ec2InstanceId;

    @Column(name = "instance_type_override")
    private String instanceTypeOverride;

    @Column(name = "assigned_port")
    private Integer assignedPort;

    @Column(name = "base_path")
    private String basePath;

    @Column(name = "strategy_used")
    private String strategyUsed;

    @Column(name = "build_command")
    private String buildCommand;

    @Column(name = "start_command")
    private String startCommand;

    @Column(name = "runtime_version")
    private String runtimeVersion;

    // Config Intelligence results
    @Column(name = "detected_databases")
    private String detectedDatabases; // comma-separated: "mysql,postgres"

    @Column(name = "detected_caches")
    private String detectedCaches; // comma-separated: "redis,kafka"

    @Column(name = "secret_count")
    private Integer secretCount;

    @Column(name = "env_var_count")
    private Integer envVarCount;

    @Column(name = "secrets_arn")
    private String secretsArn; // AWS Secrets Manager ARN

    @Column(name = "rds_endpoint")
    private String rdsEndpoint; // auto-provisioned RDS endpoint

    @Column(name = "deployed_services_json", columnDefinition = "LONGTEXT")
    private String deployedServicesJson;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getRepoUrl() { return repoUrl; }
    public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }

    public String getAccessUrl() { return accessUrl; }
    public void setAccessUrl(String accessUrl) { this.accessUrl = accessUrl; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLogs() { return logs; }
    public void setLogs(String logs) { this.logs = logs; }

    public Integer getPort() { return port; }
    public void setPort(Integer port) { this.port = port; }

    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }

    public String getCustomEnvVarsJson() { return customEnvVarsJson; }
    public void setCustomEnvVarsJson(String customEnvVarsJson) { this.customEnvVarsJson = customEnvVarsJson; }

    public Integer getExpectedUsers() { return expectedUsers; }
    public void setExpectedUsers(Integer expectedUsers) { this.expectedUsers = expectedUsers; }

    public String getAwsRoleArn() { return awsRoleArn; }
    public void setAwsRoleArn(String awsRoleArn) { this.awsRoleArn = awsRoleArn; }

    public String getAwsRegion() { return awsRegion; }
    public void setAwsRegion(String awsRegion) { this.awsRegion = awsRegion; }

    public String getDeploymentMode() { return deploymentMode; }
    public void setDeploymentMode(String deploymentMode) { this.deploymentMode = deploymentMode; }

    public String getAwsAccountId() { return awsAccountId; }
    public void setAwsAccountId(String awsAccountId) { this.awsAccountId = awsAccountId; }

    public String getEc2KeyPath() { return ec2KeyPath; }
    public void setEc2KeyPath(String ec2KeyPath) { this.ec2KeyPath = ec2KeyPath; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public String getPublicIp() { return publicIp; }
    public void setPublicIp(String publicIp) { this.publicIp = publicIp; }

    public String getEc2InstanceId() { return ec2InstanceId; }
    public void setEc2InstanceId(String ec2InstanceId) { this.ec2InstanceId = ec2InstanceId; }

    public String getInstanceTypeOverride() { return instanceTypeOverride; }
    public void setInstanceTypeOverride(String instanceTypeOverride) { this.instanceTypeOverride = instanceTypeOverride; }

    public Integer getAssignedPort() { return assignedPort; }
    public void setAssignedPort(Integer assignedPort) { this.assignedPort = assignedPort; }

    public String getBasePath() { return basePath; }
    public void setBasePath(String basePath) { this.basePath = basePath; }

    public String getStrategyUsed() { return strategyUsed; }
    public void setStrategyUsed(String strategyUsed) { this.strategyUsed = strategyUsed; }

    public String getBuildCommand() { return buildCommand; }
    public void setBuildCommand(String buildCommand) { this.buildCommand = buildCommand; }

    public String getStartCommand() { return startCommand; }
    public void setStartCommand(String startCommand) { this.startCommand = startCommand; }

    public String getRuntimeVersion() { return runtimeVersion; }
    public void setRuntimeVersion(String runtimeVersion) { this.runtimeVersion = runtimeVersion; }

    public String getDetectedDatabases() { return detectedDatabases; }
    public void setDetectedDatabases(String detectedDatabases) { this.detectedDatabases = detectedDatabases; }

    public String getDetectedCaches() { return detectedCaches; }
    public void setDetectedCaches(String detectedCaches) { this.detectedCaches = detectedCaches; }

    public Integer getSecretCount() { return secretCount; }
    public void setSecretCount(Integer secretCount) { this.secretCount = secretCount; }

    public Integer getEnvVarCount() { return envVarCount; }
    public void setEnvVarCount(Integer envVarCount) { this.envVarCount = envVarCount; }

    public String getSecretsArn() { return secretsArn; }
    public void setSecretsArn(String secretsArn) { this.secretsArn = secretsArn; }

    public String getRdsEndpoint() { return rdsEndpoint; }
    public void setRdsEndpoint(String rdsEndpoint) { this.rdsEndpoint = rdsEndpoint; }

    public String getDeployedServicesJson() { return deployedServicesJson; }
    public void setDeployedServicesJson(String deployedServicesJson) { this.deployedServicesJson = deployedServicesJson; }
}
