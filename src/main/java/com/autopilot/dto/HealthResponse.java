package com.autopilot.dto;

public class HealthResponse {
    private String status;
    private String version;
    private String gitCommit;
    private String buildTimestamp;
    private String jvmPid;
    private String applicationStartTime;
    private String runningJarPath;
    private String runningJarChecksum;

    public HealthResponse() {}

    public HealthResponse(String status, String version, String gitCommit, String buildTimestamp,
                          String jvmPid, String applicationStartTime, String runningJarPath, String runningJarChecksum) {
        this.status = status;
        this.version = version;
        this.gitCommit = gitCommit;
        this.buildTimestamp = buildTimestamp;
        this.jvmPid = jvmPid;
        this.applicationStartTime = applicationStartTime;
        this.runningJarPath = runningJarPath;
        this.runningJarChecksum = runningJarChecksum;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getGitCommit() { return gitCommit; }
    public void setGitCommit(String gitCommit) { this.gitCommit = gitCommit; }

    public String getBuildTimestamp() { return buildTimestamp; }
    public void setBuildTimestamp(String buildTimestamp) { this.buildTimestamp = buildTimestamp; }

    public String getJvmPid() { return jvmPid; }
    public void setJvmPid(String jvmPid) { this.jvmPid = jvmPid; }

    public String getApplicationStartTime() { return applicationStartTime; }
    public void setApplicationStartTime(String applicationStartTime) { this.applicationStartTime = applicationStartTime; }

    public String getRunningJarPath() { return runningJarPath; }
    public void setRunningJarPath(String runningJarPath) { this.runningJarPath = runningJarPath; }

    public String getRunningJarChecksum() { return runningJarChecksum; }
    public void setRunningJarChecksum(String runningJarChecksum) { this.runningJarChecksum = runningJarChecksum; }
}
