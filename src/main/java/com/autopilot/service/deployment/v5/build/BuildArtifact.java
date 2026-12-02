package com.autopilot.service.deployment.v5.build;

import java.util.List;
import java.util.Map;

/**
 * Immutable artifact produced after a successful build.
 * Represents the container image and its metadata.
 * The image is immutable after this point — no downstream stage may modify it.
 *
 * @since V5.3 — ADR-006
 */
public class BuildArtifact {
    private String imageName;
    private String imageDigest;
    private String imageId;
    private String runtime;           // e.g. "jre-21", "node-20", "python-3.12"
    private List<Integer> exposedPorts;
    private String entrypoint;
    private String cmd;
    private Map<String, String> labels;
    private List<String> buildLogs;
    private long buildDurationMs;
    private long imageSizeBytes;
    private List<String> warnings;

    public BuildArtifact() {}

    public BuildArtifact(String imageName, String imageDigest, String imageId, String runtime,
                         List<Integer> exposedPorts, String entrypoint, String cmd, Map<String, String> labels,
                         List<String> buildLogs, long buildDurationMs, long imageSizeBytes, List<String> warnings) {
        this.imageName = imageName;
        this.imageDigest = imageDigest;
        this.imageId = imageId;
        this.runtime = runtime;
        this.exposedPorts = exposedPorts;
        this.entrypoint = entrypoint;
        this.cmd = cmd;
        this.labels = labels;
        this.buildLogs = buildLogs;
        this.buildDurationMs = buildDurationMs;
        this.imageSizeBytes = imageSizeBytes;
        this.warnings = warnings;
    }

    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }

    public String getImageDigest() { return imageDigest; }
    public void setImageDigest(String imageDigest) { this.imageDigest = imageDigest; }

    public String getImageId() { return imageId; }
    public void setImageId(String imageId) { this.imageId = imageId; }

    public String getRuntime() { return runtime; }
    public void setRuntime(String runtime) { this.runtime = runtime; }

    public List<Integer> getExposedPorts() { return exposedPorts; }
    public void setExposedPorts(List<Integer> exposedPorts) { this.exposedPorts = exposedPorts; }

    public String getEntrypoint() { return entrypoint; }
    public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }

    public String getCmd() { return cmd; }
    public void setCmd(String cmd) { this.cmd = cmd; }

    public Map<String, String> getLabels() { return labels; }
    public void setLabels(Map<String, String> labels) { this.labels = labels; }

    public List<String> getBuildLogs() { return buildLogs; }
    public void setBuildLogs(List<String> buildLogs) { this.buildLogs = buildLogs; }

    public long getBuildDurationMs() { return buildDurationMs; }
    public void setBuildDurationMs(long buildDurationMs) { this.buildDurationMs = buildDurationMs; }

    public long getImageSizeBytes() { return imageSizeBytes; }
    public void setImageSizeBytes(long imageSizeBytes) { this.imageSizeBytes = imageSizeBytes; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String imageName;
        private String imageDigest;
        private String imageId;
        private String runtime;
        private List<Integer> exposedPorts;
        private String entrypoint;
        private String cmd;
        private Map<String, String> labels;
        private List<String> buildLogs;
        private long buildDurationMs;
        private long imageSizeBytes;
        private List<String> warnings;

        public Builder imageName(String imageName) { this.imageName = imageName; return this; }
        public Builder imageDigest(String imageDigest) { this.imageDigest = imageDigest; return this; }
        public Builder imageId(String imageId) { this.imageId = imageId; return this; }
        public Builder runtime(String runtime) { this.runtime = runtime; return this; }
        public Builder exposedPorts(List<Integer> exposedPorts) { this.exposedPorts = exposedPorts; return this; }
        public Builder entrypoint(String entrypoint) { this.entrypoint = entrypoint; return this; }
        public Builder cmd(String cmd) { this.cmd = cmd; return this; }
        public Builder labels(Map<String, String> labels) { this.labels = labels; return this; }
        public Builder buildLogs(List<String> buildLogs) { this.buildLogs = buildLogs; return this; }
        public Builder buildDurationMs(long buildDurationMs) { this.buildDurationMs = buildDurationMs; return this; }
        public Builder imageSizeBytes(long imageSizeBytes) { this.imageSizeBytes = imageSizeBytes; return this; }
        public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }

        public BuildArtifact build() {
            return new BuildArtifact(imageName, imageDigest, imageId, runtime, exposedPorts, entrypoint, cmd, labels, buildLogs, buildDurationMs, imageSizeBytes, warnings);
        }
    }
}
