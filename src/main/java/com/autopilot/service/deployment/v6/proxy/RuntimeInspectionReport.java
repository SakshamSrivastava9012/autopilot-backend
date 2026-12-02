package com.autopilot.service.deployment.v6.proxy;

import java.util.List;

public class RuntimeInspectionReport {
    private final List<RuntimeInspection> inspections;

    public RuntimeInspectionReport(List<RuntimeInspection> inspections) {
        this.inspections = inspections;
    }

    public List<RuntimeInspection> getInspections() {
        return inspections;
    }
}
