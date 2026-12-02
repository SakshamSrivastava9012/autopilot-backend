package com.autopilot.service.aws;

public class RegistryLayerMetrics {
    private String digest;
    private long sizeBytes;
    private long uploadDurationMs;
    private int retries;
    private double throughputMbPerSec;
    private String status; // e.g. "EXISTS", "PUSHED", "FAILED"

    public RegistryLayerMetrics() {}

    public RegistryLayerMetrics(String digest, long sizeBytes, long uploadDurationMs, int retries, double throughputMbPerSec, String status) {
        this.digest = digest;
        this.sizeBytes = sizeBytes;
        this.uploadDurationMs = uploadDurationMs;
        this.retries = retries;
        this.throughputMbPerSec = throughputMbPerSec;
        this.status = status;
    }

    public String getDigest() { return digest; }
    public void setDigest(String digest) { this.digest = digest; }

    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }

    public long getUploadDurationMs() { return uploadDurationMs; }
    public void setUploadDurationMs(long uploadDurationMs) { this.uploadDurationMs = uploadDurationMs; }

    public int getRetries() { return retries; }
    public void setRetries(int retries) { this.retries = retries; }

    public double getThroughputMbPerSec() { return throughputMbPerSec; }
    public void setThroughputMbPerSec(double throughputMbPerSec) { this.throughputMbPerSec = throughputMbPerSec; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String digest;
        private long sizeBytes;
        private long uploadDurationMs;
        private int retries;
        private double throughputMbPerSec;
        private String status;

        public Builder digest(String digest) { this.digest = digest; return this; }
        public Builder sizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; return this; }
        public Builder uploadDurationMs(long uploadDurationMs) { this.uploadDurationMs = uploadDurationMs; return this; }
        public Builder retries(int retries) { this.retries = retries; return this; }
        public Builder throughputMbPerSec(double throughputMbPerSec) { this.throughputMbPerSec = throughputMbPerSec; return this; }
        public Builder status(String status) { this.status = status; return this; }

        public RegistryLayerMetrics build() {
            return new RegistryLayerMetrics(digest, sizeBytes, uploadDurationMs, retries, throughputMbPerSec, status);
        }
    }
}
