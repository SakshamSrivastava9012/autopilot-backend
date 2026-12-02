package com.autopilot.service.deployment.v7.uce.model;

public class ConnectivityFailure {
    private final HopType failedHop;
    private final String errorMessage;
    private final String diagnosis;
    private final String suggestedResolution;

    public ConnectivityFailure(HopType failedHop, String errorMessage, String diagnosis, String suggestedResolution) {
        this.failedHop = failedHop;
        this.errorMessage = errorMessage;
        this.diagnosis = diagnosis;
        this.suggestedResolution = suggestedResolution;
    }

    public HopType getFailedHop() { return failedHop; }
    public String getErrorMessage() { return errorMessage; }
    public String getDiagnosis() { return diagnosis; }
    public String getSuggestedResolution() { return suggestedResolution; }
}
