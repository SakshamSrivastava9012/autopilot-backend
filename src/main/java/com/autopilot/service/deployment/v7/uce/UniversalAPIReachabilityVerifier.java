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
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Verifies API reachability for backend services by performing
 * real HTTP requests (GET, OPTIONS, HEAD) through the public reverse proxy.
 *
 * Detects:
 * - CORS misconfiguration
 * - 404 (route not registered)
 * - 405 (method not allowed)
 * - 500/502/504 (upstream failure)
 * - Redirect loops
 * - Wrong proxy_pass target
 */
@Service
public class UniversalAPIReachabilityVerifier {

    private final SSMDeployService ssmDeployService;

    public UniversalAPIReachabilityVerifier(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    /**
     * Verify the API service is reachable via the reverse proxy
     * using multiple HTTP methods.
     */
    public ConnectivityReport verify(
            String instanceId,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String basePath = normalizePath(graph.getReverseProxyPath());

        // Perform runtime OpenAPI inspection and populate contract
        com.autopilot.service.deployment.v7.uce.model.BackendContract contract = graph.getBackendContract();
        if (contract != null) {
            performRuntimeOpenApiInspection(instanceId, basePath, awsRegion, creds, contract);
            performLiveVerification(instanceId, basePath, awsRegion, creds, contract);
        }

        // 1. GET root
        int getRoot = probe(instanceId, "GET", "http://localhost" + basePath, awsRegion, creds);
        hops.add(hop(HopType.API_REACHABILITY, "GET " + basePath, getRoot, 200, 401, 403));

        // 2. GET health endpoint
        if (graph.getHealthEndpoint() != null && !graph.getHealthEndpoint().isEmpty()) {
            String healthUrl = "http://localhost" + basePath + stripLeadingSlash(graph.getHealthEndpoint());
            int healthCode = probe(instanceId, "GET", healthUrl, awsRegion, creds);
            hops.add(hop(HopType.API_REACHABILITY, "GET " + graph.getHealthEndpoint(), healthCode, 200, 204));

            if (healthCode == 502 || healthCode == 504) {
                return fail(graph, hops, "Backend health endpoint returned HTTP " + healthCode,
                        "Reverse proxy received " + healthCode + " from upstream. The backend container may have crashed or is not listening on port " + graph.getContainerPort() + ".",
                        "Check docker logs " + graph.getContainerName() + " and verify the application is binding to 0.0.0.0:" + graph.getContainerPort());
            }

            if (healthCode == 404) {
                return fail(graph, hops, "Health endpoint " + graph.getHealthEndpoint() + " returned 404",
                        "The framework is running but the health endpoint is not registered. Context path or prefix mismatch likely.",
                        "Verify that the application's context path or root_path matches the reverse proxy prefix stripping configuration.");
            }
        }

        // 3. GET API prefix
        if (graph.getApiPrefix() != null && !graph.getApiPrefix().isEmpty()) {
            String apiUrl = "http://localhost" + basePath + stripLeadingSlash(graph.getApiPrefix()) + "/";
            int apiCode = probe(instanceId, "GET", apiUrl, awsRegion, creds);
            // 401/403 are acceptable for protected APIs
            hops.add(hop(HopType.API_REACHABILITY, "GET " + graph.getApiPrefix(), apiCode, 200, 201, 204, 301, 302, 401, 403, 405));
        }

        // 4. OPTIONS (CORS preflight)
        String corsUrl = "http://localhost" + basePath;
        int optionsCode = probeOptions(instanceId, corsUrl, awsRegion, creds);
        boolean corsOk = optionsCode >= 200 && optionsCode < 400 || optionsCode == 405;
        hops.add(new ConnectivityHop(HopType.CORS, corsOk,
                "OPTIONS " + basePath + " -> HTTP " + optionsCode,
                corsOk ? "" : "CORS preflight returned " + optionsCode));

        // 5. HEAD
        int headCode = probe(instanceId, "HEAD", "http://localhost" + basePath, awsRegion, creds);
        boolean headOk = headCode >= 200 && headCode < 500;
        hops.add(new ConnectivityHop(HopType.API_REACHABILITY, headOk,
                "HEAD " + basePath + " -> HTTP " + headCode,
                headOk ? "" : "HEAD request failed"));

        // 6. Detect redirect loops
        String loopCmd = "curl -s -o /dev/null -w '%{redirect_url}\\n%{http_code}' -L --max-redirs 5 --max-time 10 http://localhost" + basePath;
        String loopResult = executeSsm(instanceId, loopCmd, awsRegion, creds);
        if (loopResult.contains("Maximum") || loopResult.contains("ERR_TOO_MANY_REDIRECTS")) {
            hops.add(new ConnectivityHop(HopType.API_REACHABILITY, false,
                    "Redirect loop detected at " + basePath, ""));
            return fail(graph, hops, "Redirect loop detected",
                    "Following redirects from " + basePath + " exceeds maximum redirect count.",
                    "Check Nginx rewrite rules and application redirect configuration.");
        }

        // Check for any failure
        for (ConnectivityHop h : hops) {
            if (!h.isPassed()) {
                return fail(graph, hops,
                        "API reachability check failed: " + h.getDetail(),
                        h.getReason(),
                        "Verify Nginx proxy_pass and application routing configuration.");
            }
        }

        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, hops, null);
    }

    private void performRuntimeOpenApiInspection(
            String instanceId,
            String basePath,
            String awsRegion,
            AwsCredentialsDto creds,
            com.autopilot.service.deployment.v7.uce.model.BackendContract contract) {

        String[] openApiPaths = {
            "/openapi.json", "/swagger.json", "/v3/api-docs", "/swagger", "/docs"
        };

        for (String oap : openApiPaths) {
            String url = "http://localhost" + basePath + stripLeadingSlash(oap);
            String cmd = "curl -s --max-time 5 " + url;
            String json = executeSsm(instanceId, cmd, awsRegion, creds);
            if (json != null && (json.contains("\"paths\"") || json.contains("\"openapi\"") || json.contains("\"swagger\""))) {
                parseOpenApiJson(json, contract);
                break;
            }
        }
    }

    private void parseOpenApiJson(String json, com.autopilot.service.deployment.v7.uce.model.BackendContract contract) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode rootNode = mapper.readTree(json);
            com.fasterxml.jackson.databind.JsonNode pathsNode = rootNode.path("paths");
            if (pathsNode.isObject()) {
                List<com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint> newEndpoints = new ArrayList<>();
                java.util.Iterator<Map.Entry<String, com.fasterxml.jackson.databind.JsonNode>> fields = pathsNode.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, com.fasterxml.jackson.databind.JsonNode> field = fields.next();
                    String path = field.getKey();
                    com.fasterxml.jackson.databind.JsonNode pathNode = field.getValue();
                    if (pathNode.isObject()) {
                        java.util.Iterator<Map.Entry<String, com.fasterxml.jackson.databind.JsonNode>> methods = pathNode.fields();
                        while (methods.hasNext()) {
                            Map.Entry<String, com.fasterxml.jackson.databind.JsonNode> methodField = methods.next();
                            String method = methodField.getKey().toUpperCase();
                            com.fasterxml.jackson.databind.JsonNode opNode = methodField.getValue();

                            boolean authRequired = opNode.has("security") && opNode.path("security").isArray() && opNode.path("security").size() > 0;

                            String consumes = "*/*";
                            if (opNode.has("requestBody")) {
                                com.fasterxml.jackson.databind.JsonNode contentNode = opNode.path("requestBody").path("content");
                                if (contentNode.isObject() && contentNode.fieldNames().hasNext()) {
                                    consumes = contentNode.fieldNames().next();
                                }
                            }
                            String produces = "*/*";
                            com.fasterxml.jackson.databind.JsonNode responsesNode = opNode.path("responses");
                            if (responsesNode.isObject() && responsesNode.fieldNames().hasNext()) {
                                String firstResponse = responsesNode.fieldNames().next();
                                com.fasterxml.jackson.databind.JsonNode contentNode = responsesNode.path(firstResponse).path("content");
                                if (contentNode.isObject() && contentNode.fieldNames().hasNext()) {
                                    produces = contentNode.fieldNames().next();
                                }
                            }

                            newEndpoints.add(new com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint(
                                    method, path, consumes, produces, authRequired,
                                    path.contains("/v1") ? "/v1" : "",
                                    path.contains("health") ? path : null,
                                    null
                            ));
                        }
                    }
                }

                List<com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint> current = new ArrayList<>(contract.getDiscoveredEndpoints());
                for (com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint newEp : newEndpoints) {
                    boolean duplicate = false;
                    for (com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint oldEp : current) {
                        if (oldEp.getMethod().equalsIgnoreCase(newEp.getMethod()) && oldEp.getPath().equalsIgnoreCase(newEp.getPath())) {
                            duplicate = true;
                            break;
                        }
                    }
                    if (!duplicate) {
                        current.add(newEp);
                    }
                }
                contract.setDiscoveredEndpoints(current);
            }
        } catch (Exception e) {
            // ignore parsing errors
        }
    }

    private void performLiveVerification(
            String instanceId,
            String basePath,
            String awsRegion,
            AwsCredentialsDto creds,
            com.autopilot.service.deployment.v7.uce.model.BackendContract contract) {

        List<com.autopilot.service.deployment.v7.uce.model.BackendContract.LiveVerificationResult> results = new ArrayList<>();
        Set<String> endpointsToProbe = new java.util.LinkedHashSet<>();

        endpointsToProbe.add("/");
        if (contract.getHealthEndpoints() != null) {
            endpointsToProbe.addAll(contract.getHealthEndpoints());
        }
        if (contract.getApiBasePath() != null && !contract.getApiBasePath().isEmpty()) {
            endpointsToProbe.add(contract.getApiBasePath());
        }
        endpointsToProbe.add("/register");
        endpointsToProbe.add("/api/register");
        endpointsToProbe.add("/login");
        endpointsToProbe.add("/api/login");

        if (contract.getOpenApiEndpoints() != null) {
            endpointsToProbe.addAll(contract.getOpenApiEndpoints());
        }
        if (contract.getDocumentationEndpoints() != null) {
            endpointsToProbe.addAll(contract.getDocumentationEndpoints());
        }

        if (contract.getDiscoveredEndpoints() != null) {
            for (com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint ep : contract.getDiscoveredEndpoints()) {
                endpointsToProbe.add(ep.getPath());
            }
        }

        for (String epPath : endpointsToProbe) {
            String path = normalizeUrlPath(epPath);
            String url = "http://localhost" + basePath + stripLeadingSlash(path);

            String cmd = "curl -s -i --max-time 5 " + url;
            String rawResponse = executeSsm(instanceId, cmd, awsRegion, creds);

            int statusCode = extractStatusCode(rawResponse);
            String headers = extractHeaders(rawResponse);
            String contentType = extractContentType(headers);

            boolean isJson = contentType.contains("application/json") || rawResponse.trim().startsWith("{");
            boolean isHtml = contentType.contains("text/html") || rawResponse.contains("<html") || rawResponse.contains("<!DOCTYPE html>");
            boolean isRedirect = statusCode >= 300 && statusCode < 400;
            boolean authRequired = statusCode == 401 || statusCode == 403 || headers.toLowerCase().contains("www-authenticate");

            results.add(new com.autopilot.service.deployment.v7.uce.model.BackendContract.LiveVerificationResult(
                    path, "GET", statusCode, contentType, isJson, isHtml, isRedirect, authRequired, headers
            ));
        }

        contract.setLiveVerificationResults(results);
    }

    private String normalizeUrlPath(String p) {
        if (p == null) return "/";
        if (!p.startsWith("/")) p = "/" + p;
        return p;
    }

    private int extractStatusCode(String response) {
        if (response == null || response.isEmpty()) return 0;
        Pattern p = Pattern.compile("^HTTP/\\S+\\s+(\\d+)");
        Matcher m = p.matcher(response);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }

    private String extractHeaders(String response) {
        if (response == null || response.isEmpty()) return "";
        int headerEnd = response.indexOf("\r\n\r\n");
        if (headerEnd == -1) headerEnd = response.indexOf("\n\n");
        if (headerEnd != -1) {
            return response.substring(0, headerEnd);
        }
        return response;
    }

    private String extractContentType(String headers) {
        if (headers == null || headers.isEmpty()) return "unknown";
        Pattern p = Pattern.compile("(?i)Content-Type:\\s*(\\S+)");
        Matcher m = p.matcher(headers);
        if (m.find()) {
            return m.group(1);
        }
        return "unknown";
    }

    private ConnectivityHop hop(HopType type, String label, int actual, int... acceptable) {
        boolean ok = false;
        for (int a : acceptable) {
            if (actual == a) { ok = true; break; }
        }
        if (!ok && actual >= 200 && actual < 400) ok = true;
        return new ConnectivityHop(type, ok, label + " -> HTTP " + actual,
                ok ? "" : "Expected one of " + formatCodes(acceptable) + " but got " + actual);
    }

    private String formatCodes(int[] codes) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < codes.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(codes[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    private int probe(String instanceId, String method, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s -o /dev/null -w '%{http_code}' -X " + method + " --max-time 10 " + url;
        return parseStatusCode(executeSsm(instanceId, cmd, region, creds));
    }

    private int probeOptions(String instanceId, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s -o /dev/null -w '%{http_code}' -X OPTIONS"
                + " -H 'Origin: http://example.com'"
                + " -H 'Access-Control-Request-Method: GET'"
                + " --max-time 10 " + url;
        return parseStatusCode(executeSsm(instanceId, cmd, region, creds));
    }

    private int parseStatusCode(String raw) {
        if (raw == null) return 0;
        String digits = raw.trim().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;
        if (digits.length() > 3) digits = digits.substring(digits.length() - 3);
        try { return Integer.parseInt(digits); } catch (Exception e) { return 0; }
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

    private ConnectivityReport fail(ConnectivityGraph graph, List<ConnectivityHop> hops,
                                    String error, String diagnosis, String suggestion) {
        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), false, hops,
                new ConnectivityFailure(HopType.API_REACHABILITY, error, diagnosis, suggestion));
    }

    private String executeSsm(String instanceId, String cmd, String region, AwsCredentialsDto creds) {
        try {
            String out = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, creds);
            return out != null ? out : "";
        } catch (Exception e) {
            return "";
        }
    }
}
