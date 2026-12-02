package com.autopilot.service.deployment.v7.uce;

import com.autopilot.service.deployment.v7.uce.model.ConnectivityHop;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.deployment.v7.uce.model.EndToEndConnectivityReport;

/**
 * Formats connectivity reports into structured, human-readable diagnostics.
 *
 * Produces hop-by-hop trace showing exactly where connectivity failed
 * rather than a generic "deployment failed" message.
 */
public class ConnectivityDiagnosticsFormatter {

    public static String formatEndToEndReport(EndToEndConnectivityReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════════╗\n");
        sb.append("║   UNIVERSAL CONNECTIVITY VERIFICATION REPORT (V7)          ║\n");
        sb.append("╠══════════════════════════════════════════════════════════════╣\n");
        sb.append("║  Deployment: ").append(pad(report.getDeploymentId(), 46)).append("║\n");
        sb.append("║  Result:     ").append(pad(report.isSuccess() ? "✅ ALL CHECKS PASSED" : "❌ CONNECTIVITY FAILED", 46)).append("║\n");
        sb.append("╠══════════════════════════════════════════════════════════════╣\n");

        for (ConnectivityReport sr : report.getServiceReports()) {
            sb.append("║                                                              ║\n");
            sb.append("║  Service: ").append(pad(sr.getServiceName(), 49)).append("║\n");
            sb.append("║  Framework: ").append(pad(sr.getFramework(), 47)).append("║\n");
            sb.append("║  Status: ").append(pad(sr.isSuccess() ? "PASS" : "FAIL", 50)).append("║\n");
            sb.append("║                                                              ║\n");

            for (ConnectivityHop hop : sr.getHops()) {
                String icon = hop.isPassed() ? "✅" : "❌";
                String hopName = formatHopName(hop.getType().name());
                sb.append("║  ").append(icon).append(" ").append(pad(hopName + ": " + hop.getDetail(), 57)).append("║\n");
            }

            if (!sr.isSuccess() && sr.getFailure() != null) {
                sb.append("║                                                              ║\n");
                sb.append("║  ┌─ ROOT CAUSE ──────────────────────────────────────────┐   ║\n");
                sb.append("║  │ Error:      ").append(pad(truncate(sr.getFailure().getErrorMessage(), 44), 44)).append(" │   ║\n");
                sb.append("║  │ Diagnosis:  ").append(pad(truncate(sr.getFailure().getDiagnosis(), 44), 44)).append(" │   ║\n");
                sb.append("║  │ Fix:        ").append(pad(truncate(sr.getFailure().getSuggestedResolution(), 44), 44)).append(" │   ║\n");
                sb.append("║  └───────────────────────────────────────────────────────┘   ║\n");
            }
            sb.append("║──────────────────────────────────────────────────────────────║\n");
        }

        sb.append("╚══════════════════════════════════════════════════════════════╝\n");
        return sb.toString();
    }

    public static String formatReport(ConnectivityReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("===================================================\n");
        sb.append("🌐 CONNECTIVITY DIAGNOSTICS: ").append(report.getServiceName()).append("\n");
        sb.append("===================================================\n");
        sb.append("Framework: ").append(report.getFramework()).append("\n");

        for (ConnectivityHop hop : report.getHops()) {
            String icon = hop.isPassed() ? "✅" : "❌";
            sb.append(icon).append(" ").append(formatHopName(hop.getType().name()))
                    .append(": ").append(hop.getDetail()).append("\n");
        }

        if (!report.isSuccess() && report.getFailure() != null) {
            sb.append("\n--- ROOT CAUSE ---\n");
            sb.append("Error:       ").append(report.getFailure().getErrorMessage()).append("\n");
            sb.append("Diagnosis:   ").append(report.getFailure().getDiagnosis()).append("\n");
            sb.append("Suggested:   ").append(report.getFailure().getSuggestedResolution()).append("\n");
        }
        sb.append("===================================================\n");
        return sb.toString();
    }

    private static String formatHopName(String name) {
        switch (name) {
            case "DOCKER_INSPECT": return "Container";
            case "DOCKER_EXEC_CURL": return "Internal Curl";
            case "HOST_PORT": return "Host Port";
            case "REVERSE_PROXY": return "Reverse Proxy";
            case "PUBLIC_URL": return "Public URL";
            case "FRAMEWORK_ROUTER": return "Framework Router";
            case "INTER_SERVICE": return "Inter-Service";
            case "DEPENDENCY": return "Dependency";
            case "CONFIGURATION": return "Configuration";
            case "BROWSER_SIMULATION": return "Browser Simulation";
            case "API_REACHABILITY": return "API Reachability";
            case "CORS": return "CORS";
            case "STATIC_ASSET": return "Static Asset";
            case "SPA_FALLBACK": return "SPA Fallback";
            default: return name;
        }
    }

    private static String pad(String s, int width) {
        if (s == null) s = "";
        if (s.length() >= width) return s.substring(0, width);
        return s + " ".repeat(width - s.length());
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, max - 3) + "...";
    }
}
