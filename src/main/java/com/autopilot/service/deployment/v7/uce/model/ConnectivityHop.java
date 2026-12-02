package com.autopilot.service.deployment.v7.uce.model;

public class ConnectivityHop {
    private final HopType type;
    private final boolean passed;
    private final String detail;
    private final String reason;

    public ConnectivityHop(HopType type, boolean passed, String detail, String reason) {
        this.type = type;
        this.passed = passed;
        this.detail = detail;
        this.reason = reason;
    }

    public HopType getType() { return type; }
    public boolean isPassed() { return passed; }
    public String getDetail() { return detail; }
    public String getReason() { return reason; }
}
