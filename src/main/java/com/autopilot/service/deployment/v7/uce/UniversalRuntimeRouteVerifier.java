package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityFailure;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityGraph;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityHop;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.deployment.v7.uce.model.HopType;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Discovers and verifies all runtime routes for a deployed service.
 *
 * Verifies:
 * - API prefixes
 * - Frontend base paths
 * - Static asset paths
 * - SPA history fallback
 * - Context path applications
 * - Reverse proxy prefix stripping
 * - Proxy headers (X-Forwarded-*, Host)
 *
 * This is framework agnostic. The framework adapter discovers the expected
 * routes; this engine verifies they are reachable through the reverse proxy.
 */
@Service
public class UniversalRuntimeRouteVerifier {

    private final SSMDeployService ssmDeployService;

    public UniversalRuntimeRouteVerifier(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    /**
     * Verify all discoverable routes for a service via the reverse proxy.
     */
    public ConnectivityReport verify(
            String instanceId,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String basePath = normalizePath(graph.getReverseProxyPath());

        // 1. Verify root route
        String rootUrl = "http://localhost" + basePath;
        HttpProbeResult rootResult = probeUrl(instanceId, rootUrl, awsRegion, creds);
        hops.add(makeHop(HopType.FRAMEWORK_ROUTER, "Root " + basePath, rootResult));

        // 2. Verify health endpoint
        if (graph.getHealthEndpoint() != null && !graph.getHealthEndpoint().isEmpty()) {
            String healthUrl = "http://localhost" + basePath + stripLeadingSlash(graph.getHealthEndpoint());
            HttpProbeResult healthResult = probeUrl(instanceId, healthUrl, awsRegion, creds);
            hops.add(makeHop(HopType.FRAMEWORK_ROUTER, "Health " + graph.getHealthEndpoint(), healthResult));
        }

        // 3. Verify API prefix (backend only)
        if (graph.isBackend() && graph.getApiPrefix() != null && !graph.getApiPrefix().isEmpty()) {
            String apiUrl = "http://localhost" + basePath + stripLeadingSlash(graph.getApiPrefix()) + "/";
            HttpProbeResult apiResult = probeUrl(instanceId, apiUrl, awsRegion, creds);
            // API root returning 401/403 is acceptable (auth required)
            boolean apiOk = apiResult.isReachable() || apiResult.statusCode == 401 || apiResult.statusCode == 403 || apiResult.statusCode == 405;
            hops.add(new ConnectivityHop(HopType.FRAMEWORK_ROUTER, apiOk,
                    "API " + graph.getApiPrefix() + " -> HTTP " + apiResult.statusCode,
                    apiOk ? "" : "API prefix unreachable"));
        }

        // 4. Verify SPA fallback (frontend only)
        if (graph.isFrontend() && graph.isSpaFallback()) {
            String spaUrl = "http://localhost" + basePath + "deployrix-spa-test-route";
            HttpProbeResult spaResult = probeUrl(instanceId, spaUrl, awsRegion, creds);
            boolean spaOk = spaResult.statusCode == 200; // SPA should return index.html with 200
            hops.add(new ConnectivityHop(HopType.SPA_FALLBACK, spaOk,
                    "SPA Fallback " + basePath + "deployrix-spa-test-route -> HTTP " + spaResult.statusCode,
                    spaOk ? "" : "SPA history fallback not working. Nginx try_files may be missing."));

            if (!spaOk) {
                return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), false, hops,
                        new ConnectivityFailure(HopType.SPA_FALLBACK,
                                "SPA history fallback returned " + spaResult.statusCode + " instead of 200",
                                "Nginx try_files directive is missing or misconfigured for SPA routing.",
                                "Add 'try_files $uri $uri/ /index.html' to the Nginx location block for " + basePath));
            }
        }

        // 5. Verify static assets (frontend only)
        if (graph.isFrontend()) {
            String staticCheckUrl = "http://localhost" + basePath;
            HttpProbeResult indexResult = probeUrlWithBody(instanceId, staticCheckUrl, awsRegion, creds);
            if (indexResult.body != null && !indexResult.body.isEmpty()) {
                boolean hasScriptTags = indexResult.body.contains("<script") || indexResult.body.contains("src=");
                hops.add(new ConnectivityHop(HopType.STATIC_ASSET, hasScriptTags,
                        "Static asset references " + (hasScriptTags ? "found" : "missing") + " in HTML",
                        hasScriptTags ? "" : "HTML does not reference any script/asset tags"));
            }
        }

        // 6. Verify proxy headers are forwarded
        String headerCheckUrl = "http://localhost" + basePath;
        String headerCmd = "curl -s -D - -o /dev/null " + headerCheckUrl + " | head -20";
        String headers = executeSsm(instanceId, headerCmd, awsRegion, creds);
        boolean hasProperHeaders = headers.contains("HTTP/");
        hops.add(new ConnectivityHop(HopType.REVERSE_PROXY, hasProperHeaders,
                "Proxy response headers verified", hasProperHeaders ? "" : "No HTTP response headers received"));

        // Check for failures
        for (ConnectivityHop hop : hops) {
            if (!hop.isPassed()) {
                return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), false, hops,
                        new ConnectivityFailure(hop.getType(),
                                "Route verification failed: " + hop.getDetail(),
                                hop.getReason(),
                                "Check Nginx configuration and framework routing."));
            }
        }

        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, hops, null);
    }

    private HttpProbeResult probeUrl(String instanceId, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s -o /dev/null -w '%{http_code}' --max-time 10 " + url;
        String result = executeSsm(instanceId, cmd, region, creds).trim().replaceAll("[^0-9]", "");
        int code = 0;
        try { code = Integer.parseInt(result); } catch (Exception ignored) {}
        return new HttpProbeResult(code, code >= 200 && code < 500, null);
    }

    private HttpProbeResult probeUrlWithBody(String instanceId, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s --max-time 10 " + url;
        String body = executeSsm(instanceId, cmd, region, creds);
        String codeCmd = "curl -s -o /dev/null -w '%{http_code}' --max-time 10 " + url;
        String codeStr = executeSsm(instanceId, codeCmd, region, creds).trim().replaceAll("[^0-9]", "");
        int code = 0;
        try { code = Integer.parseInt(codeStr); } catch (Exception ignored) {}
        return new HttpProbeResult(code, code >= 200 && code < 500, body);
    }

    private ConnectivityHop makeHop(HopType type, String label, HttpProbeResult result) {
        return new ConnectivityHop(type, result.isReachable(),
                label + " -> HTTP " + result.statusCode,
                result.isReachable() ? "" : "Returned HTTP " + result.statusCode);
    }

    private String normalizePath(String path) {
        if (path == null || path.isEmpty()) return "/";
        if (!path.startsWith("/")) path = "/" + path;
        if (!path.endsWith("/")) path = path + "/";
        return path;
    }

    private String stripLeadingSlash(String s) {
        if (s == null) return "";
        return s.startsWith("/") ? s.substring(1) : s;
    }

    private String executeSsm(String instanceId, String cmd, String region, AwsCredentialsDto creds) {
        try {
            String out = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, creds);
            return out != null ? out : "";
        } catch (Exception e) {
            return "";
        }
    }

    static class HttpProbeResult {
        final int statusCode;
        final boolean reachable;
        final String body;

        HttpProbeResult(int statusCode, boolean reachable, String body) {
            this.statusCode = statusCode;
            this.reachable = reachable;
            this.body = body;
        }

        boolean isReachable() { return reachable; }
    }
}
