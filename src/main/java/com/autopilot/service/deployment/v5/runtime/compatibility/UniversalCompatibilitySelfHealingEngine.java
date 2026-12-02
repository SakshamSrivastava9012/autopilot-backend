package com.autopilot.service.deployment.v5.runtime.compatibility;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityFailure;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import com.autopilot.service.log.DeploymentLogService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Universal Compatibility Self-Healing Engine.
 *
 * Diagnoses browser validation failures (missing static assets, unhandled SCRIPT_NAME,
 * router basename mismatch, escaping hyperlinks, form action escapes) and applies
 * runtime configuration repairs before re-evaluating deployment readiness.
 */
@Service
public class UniversalCompatibilitySelfHealingEngine {

    private final UniversalServerRenderedCompatibilityEngine compatibilityEngine;
    private final SSMDeployService ssmDeployService;

    public UniversalCompatibilitySelfHealingEngine(
            UniversalServerRenderedCompatibilityEngine compatibilityEngine,
            SSMDeployService ssmDeployService) {
        this.compatibilityEngine = compatibilityEngine;
        this.ssmDeployService = ssmDeployService;
    }

    public enum RootCause {
        INCORRECT_STATIC_URL,
        UNHANDLED_SCRIPT_NAME,
        ROUTER_BASENAME_MISSING,
        STALE_LOCALHOST_REFERENCE,
        FORM_ACTION_ROOT_ESCAPE,
        UNKNOWN_COMPATIBILITY_FAILURE
    }

    public static class RepairResult {
        private final boolean repaired;
        private final RootCause rootCause;
        private final String repairSummary;
        private final Map<String, String> injectedVariables;

        public RepairResult(boolean repaired, RootCause rootCause, String repairSummary, Map<String, String> injectedVariables) {
            this.repaired = repaired;
            this.rootCause = rootCause;
            this.repairSummary = repairSummary;
            this.injectedVariables = injectedVariables;
        }

        public boolean isRepaired() { return repaired; }
        public RootCause getRootCause() { return rootCause; }
        public String getRepairSummary() { return repairSummary; }
        public Map<String, String> getInjectedVariables() { return injectedVariables; }
    }

    public RootCause diagnoseRootCause(ConnectivityReport report) {
        if (report == null || report.isSuccess()) {
            return RootCause.UNKNOWN_COMPATIBILITY_FAILURE;
        }

        ConnectivityFailure failure = report.getFailure();
        String errorMsg = failure != null ? failure.getErrorMessage().toLowerCase() : "";
        String diagnosis = failure != null ? failure.getDiagnosis().toLowerCase() : "";

        if (errorMsg.contains("static asset") || errorMsg.contains("assets failed") || diagnosis.contains("static files")) {
            return RootCause.INCORRECT_STATIC_URL;
        }
        if (errorMsg.contains("stale") || errorMsg.contains("localhost") || errorMsg.contains("127.0.0.1")) {
            return RootCause.STALE_LOCALHOST_REFERENCE;
        }
        if (errorMsg.contains("json endpoint returned html") || errorMsg.contains("spa routing leak") || errorMsg.contains("escaping")) {
            return RootCause.UNHANDLED_SCRIPT_NAME;
        }
        if (errorMsg.contains("form") || errorMsg.contains("post")) {
            return RootCause.FORM_ACTION_ROOT_ESCAPE;
        }

        return RootCause.UNHANDLED_SCRIPT_NAME;
    }

    public RepairResult repairConfiguration(
            String deploymentId,
            ServiceConfig serviceConfig,
            RuntimeCompatibilityContract contract,
            ConnectivityReport failureReport,
            DeploymentLogService logService) {

        RootCause cause = diagnoseRootCause(failureReport);
        logService.info(deploymentId, "SELF_HEALING", "🔍 Diagnosed root cause for browser validation failure: " + cause);

        Map<String, String> repairs = new HashMap<>();
        String basePath = contract.getBasePath() != null ? contract.getBasePath() : "/";

        switch (cause) {
            case INCORRECT_STATIC_URL:
                repairs.put("STATIC_URL", "/static/");
                repairs.put("WHITENOISE_USE_FINDERS", "True");
                repairs.put("WHITENOISE_AUTORELOAD", "True");
                break;

            case UNHANDLED_SCRIPT_NAME:
                repairs.put("FORCE_SCRIPT_NAME", basePath);
                repairs.put("SCRIPT_NAME", basePath);
                repairs.put("APPLICATION_ROOT", basePath);
                repairs.put("ROOT_PATH", basePath);
                repairs.put("X_FORWARDED_PREFIX", basePath);
                repairs.put("RAILS_RELATIVE_URL_ROOT", basePath);
                break;

            case ROUTER_BASENAME_MISSING:
                repairs.put("PUBLIC_URL", basePath);
                repairs.put("BASE_PATH", basePath);
                repairs.put("VITE_BASE_PATH", basePath);
                repairs.put("NEXT_PUBLIC_BASE_PATH", basePath);
                break;

            case FORM_ACTION_ROOT_ESCAPE:
                repairs.put("FORCE_SCRIPT_NAME", basePath);
                repairs.put("SCRIPT_NAME", basePath);
                break;

            default:
                repairs.put("FORCE_SCRIPT_NAME", basePath);
                repairs.put("STATIC_URL", "/static/");
                break;
        }

        // Apply repairs into serviceConfig environment
        if (serviceConfig.getEnvVars() == null) {
            serviceConfig.setEnvVars(new HashMap<>());
        }
        serviceConfig.getEnvVars().putAll(repairs);

        logService.info(deploymentId, "SELF_HEALING", "🔧 Self-Healing Compatibility Layer applied configuration repairs: " + repairs.keySet());

        return new RepairResult(true, cause, "Injected capability repairs: " + repairs, repairs);
    }
}
