package com.autopilot.service.deployment.intelligence;

public class InstanceRecommendation {
    private String instanceType;
    private String estimatedRam;
    private String estimatedCpu;
    private double estimatedCost;
    private int confidenceScore;
    private String reason;

    public InstanceRecommendation() {}

    public InstanceRecommendation(String instanceType, String estimatedRam, String estimatedCpu,
                                  double estimatedCost, int confidenceScore, String reason) {
        this.instanceType = instanceType;
        this.estimatedRam = estimatedRam;
        this.estimatedCpu = estimatedCpu;
        this.estimatedCost = estimatedCost;
        this.confidenceScore = confidenceScore;
        this.reason = reason;
    }

    public String getInstanceType() { return instanceType; }
    public void setInstanceType(String instanceType) { this.instanceType = instanceType; }

    public String getEstimatedRam() { return estimatedRam; }
    public void setEstimatedRam(String estimatedRam) { this.estimatedRam = estimatedRam; }

    public String getEstimatedCpu() { return estimatedCpu; }
    public void setEstimatedCpu(String estimatedCpu) { this.estimatedCpu = estimatedCpu; }

    public double getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(double estimatedCost) { this.estimatedCost = estimatedCost; }

    public int getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(int confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String instanceType;
        private String estimatedRam;
        private String estimatedCpu;
        private double estimatedCost;
        private int confidenceScore;
        private String reason;

        public Builder instanceType(String instanceType) { this.instanceType = instanceType; return this; }
        public Builder estimatedRam(String estimatedRam) { this.estimatedRam = estimatedRam; return this; }
        public Builder estimatedCpu(String estimatedCpu) { this.estimatedCpu = estimatedCpu; return this; }
        public Builder estimatedCost(double estimatedCost) { this.estimatedCost = estimatedCost; return this; }
        public Builder confidenceScore(int confidenceScore) { this.confidenceScore = confidenceScore; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }

        public InstanceRecommendation build() {
            return new InstanceRecommendation(instanceType, estimatedRam, estimatedCpu, estimatedCost, confidenceScore, reason);
        }
    }
}
