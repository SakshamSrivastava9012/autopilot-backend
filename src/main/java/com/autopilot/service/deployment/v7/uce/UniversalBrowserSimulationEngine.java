package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityFailure;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityGraph;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityHop;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.deployment.v7.uce.model.HopType;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simulates real browser behavior by:
 * 1. Loading the frontend HTML
 * 2. Extracting script tags, CSS, images, API URLs, base href
 * 3. Detecting stale references (localhost, 127.0.0.1, old IPs, wrong prefixes)
 * 4. Verifying CORS by performing OPTIONS preflight requests
 * 5. Verifying that frontend can reach backend API
 *
 * This replaces the old UniversalBrowserSmokeTestEngine with actual
 * content-aware verification instead of simple HTTP status checks.
 */
@Service
public class UniversalBrowserSimulationEngine {

    private final SSMDeployService ssmDeployService;

    private static final Pattern SCRIPT_SRC_PATTERN = Pattern.compile("src=[\"']([^\"']+)[\"']");
    private static final Pattern LINK_HREF_PATTERN = Pattern.compile("href=[\"']([^\"']+)[\"']");
    private static final Pattern BASE_HREF_PATTERN = Pattern.compile("<base\\s+href=[\"']([^\"']+)[\"']");
    private static final Pattern API_URL_PATTERN = Pattern.compile("(https?://[^\"'\\s,;}>]+)");

    // Stale reference patterns
    private static final String[] STALE_PATTERNS = {
            "localhost", "127.0.0.1", "0.0.0.0"
    };

    public UniversalBrowserSimulationEngine(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    /**
     * Simulate a browser loading the frontend, then verify that all referenced
     * assets, scripts, and API URLs are reachable and correctly prefixed.
     */
    public ConnectivityReport verify(
            String instanceId,
            ConnectivityGraph frontendGraph,
            ConnectivityGraph backendGraph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String basePath = normalizePath(frontendGraph.getReverseProxyPath());
        String baseUrl = "http://localhost" + basePath;

        // Perform frontend scan & mismatch checking
        if (frontendGraph.getPath() != null && backendGraph != null && backendGraph.getBackendContract() != null) {
            verifyFrontendContract(frontendGraph, backendGraph);
        }

        // 1. Load the frontend page
        String html = executeSsm(instanceId, "curl -s --max-time 15 " + baseUrl, awsRegion, creds);
        if (html == null || html.isEmpty() || !html.contains("<")) {
            hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, false,
                    "Frontend returned empty or non-HTML response", ""));
            return failure(frontendGraph, hops, "Frontend page load failed",
                    "curl to " + baseUrl + " returned empty or non-HTML content",
                    "Verify Nginx is serving the frontend static files from the correct directory.");
        }
        hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, true,
                "Frontend HTML loaded (" + html.length() + " bytes)", ""));

        // 2. Check for stale references in HTML/JS
        List<String> staleRefs = new ArrayList<>();
        for (String pattern : STALE_PATTERNS) {
            if (html.contains(pattern)) {
                Matcher m = API_URL_PATTERN.matcher(html);
                while (m.find()) {
                    String url = m.group(1);
                    if (url.contains(pattern)) {
                        staleRefs.add(url);
                    }
                }
            }
        }
        if (!staleRefs.isEmpty()) {
            String detail = "Stale references found: " + staleRefs.subList(0, Math.min(5, staleRefs.size()));
            hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, false, detail, ""));
            return failure(frontendGraph, hops,
                    "Frontend contains stale API references",
                    "Found " + staleRefs.size() + " references to localhost/127.0.0.1 that bypass the reverse proxy: " + staleRefs,
                    "Ensure VITE_API_URL / REACT_APP_API_URL / VUE_APP_API_URL points to the public reverse proxy URL, not localhost.");
        }
        hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, true,
                "No stale localhost/127.0.0.1 references detected", ""));

        // 3. Verify script, CSS, image, font, and icon references are reachable
        List<String> scriptSrcs = extractMatches(SCRIPT_SRC_PATTERN, html);
        List<String> linkHrefs = extractMatches(LINK_HREF_PATTERN, html);
        List<String> allAssets = new ArrayList<>();
        allAssets.addAll(scriptSrcs);
        for (String href : linkHrefs) {
            if (href.endsWith(".css") || href.endsWith(".ico") || href.endsWith(".png") || href.endsWith(".svg") || href.endsWith(".woff2")) {
                allAssets.add(href);
            }
        }

        List<String> failedAssets = new ArrayList<>();
        for (String src : allAssets) {
            if (src.startsWith("http://") || src.startsWith("https://") || src.startsWith("//") || src.startsWith("data:")) continue;
            String assetUrl;
            if (src.startsWith("/")) {
                assetUrl = "http://localhost" + src;
            } else {
                assetUrl = "http://localhost" + basePath + stripLeadingSlash(src);
            }
            int code = probeStatusCode(instanceId, assetUrl, awsRegion, creds);
            if (code < 200 || code >= 400) {
                failedAssets.add(src + " -> HTTP " + code);
            }
        }
        if (!failedAssets.isEmpty()) {
            hops.add(new ConnectivityHop(HopType.STATIC_ASSET, false,
                    "Failed assets: " + failedAssets, ""));
            return failure(frontendGraph, hops,
                    failedAssets.size() + " static assets returned error status codes",
                    "Assets failed: " + failedAssets,
                    "Verify Nginx serves static files from the correct directory and asset paths include the base path prefix.");
        }
        if (!allAssets.isEmpty()) {
            hops.add(new ConnectivityHop(HopType.STATIC_ASSET, true,
                    "All " + allAssets.size() + " script/CSS/image references reachable", ""));
        }

        // 3b. Verify Hyperlink and Form Action prefix boundaries
        List<String> hrefs = extractMatches(LINK_HREF_PATTERN, html);
        List<String> escapingHrefs = new ArrayList<>();
        for (String h : hrefs) {
            if (h.startsWith("/") && !h.startsWith(basePath) && !h.startsWith("//")) {
                // If link starts with / but escapes base path prefix, record escape
                escapingHrefs.add(h);
            }
        }
        if (!escapingHrefs.isEmpty()) {
            hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, false,
                    "Escaping hyperlinks detected: " + escapingHrefs.subList(0, Math.min(5, escapingHrefs.size())), ""));
        } else {
            hops.add(new ConnectivityHop(HopType.BROWSER_SIMULATION, true,
                    "All hyperlinks preserve subpath prefix boundary (" + basePath + ")", ""));
        }

        // 4. Verify frontend -> backend CORS (if backend exists)
        if (backendGraph != null) {
            String backendBasePath = normalizePath(backendGraph.getReverseProxyPath());
            String apiUrl = "http://localhost" + backendBasePath;
            String corsCmd = "curl -s -o /dev/null -w '%{http_code}' -X OPTIONS"
                    + " -H 'Origin: " + frontendGraph.getPublicUrl() + "'"
                    + " -H 'Access-Control-Request-Method: GET'"
                    + " --max-time 10 " + apiUrl;
            int corsCode = probeStatusCode(instanceId, corsCmd, awsRegion, creds, true);
            boolean corsOk = corsCode >= 200 && corsCode < 400;
            hops.add(new ConnectivityHop(HopType.CORS, corsOk,
                    "CORS preflight " + apiUrl + " -> HTTP " + corsCode,
                    corsOk ? "" : "CORS preflight failed"));

            // 5. Verify frontend can actually reach the backend API endpoint
            String healthUrl = "http://localhost" + backendBasePath;
            if (backendGraph.getHealthEndpoint() != null && !backendGraph.getHealthEndpoint().isEmpty()) {
                healthUrl = "http://localhost" + backendBasePath + stripLeadingSlash(backendGraph.getHealthEndpoint());
            }
            ResponseProbe apiProbe = probeResponse(instanceId, healthUrl, awsRegion, creds);
            int apiCode = apiProbe.statusCode;
            String apiBody = apiProbe.body;
            boolean apiOk = apiCode >= 200 && apiCode < 500;

            boolean isHtmlResponse = apiBody.toLowerCase().contains("<!doctype html")
                    || apiBody.toLowerCase().contains("<html")
                    || apiBody.trim().startsWith("<");

            if (apiOk && isHtmlResponse) {
                hops.add(new ConnectivityHop(HopType.API_REACHABILITY, false,
                        "Backend API " + healthUrl + " returned HTML instead of expected JSON/API response",
                        "SPA routing leak"));
                return failure(frontendGraph, hops, HopType.API_REACHABILITY,
                        "JSON endpoint returned HTML page",
                        "The backend API endpoint " + healthUrl + " returned HTML content (e.g. index.html) instead of API data. This indicates Nginx is likely routing backend API requests to the frontend service fallback rule.",
                        "Verify that your Nginx configuration contains a specific location block for " + backendBasePath + " that matches before the SPA's root location block, and verify that the backend container is healthy.");
            }

            hops.add(new ConnectivityHop(HopType.API_REACHABILITY, apiOk,
                    "Frontend -> Backend " + healthUrl + " -> HTTP " + apiCode,
                    apiOk ? "" : "Frontend cannot reach backend API"));

            if (!apiOk) {
                return failure(frontendGraph, hops, HopType.API_REACHABILITY,
                        "Frontend cannot reach backend through reverse proxy",
                        "HTTP " + apiCode + " when requesting " + healthUrl,
                        "Verify Nginx upstream for backend maps to 127.0.0.1:" + backendGraph.getHostPort());
            }
        }

        return new ConnectivityReport(frontendGraph.getServiceName(), frontendGraph.getFramework(), true, hops, null);
    }

    private void verifyFrontendContract(ConnectivityGraph frontendGraph, ConnectivityGraph backendGraph) {
        File frontendDir = new File(frontendGraph.getPath());
        List<FrontendRequestOrigin> frontendRequests = new ArrayList<>();
        scanFrontendForRequests(frontendDir, frontendRequests);

        com.autopilot.service.deployment.v7.uce.model.BackendContract backendContract = backendGraph.getBackendContract();
        List<String> backendPaths = new ArrayList<>();
        for (com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint ep : backendContract.getDiscoveredEndpoints()) {
            backendPaths.add(ep.getPath());
        }
        if (backendContract.getHealthEndpoints() != null) {
            backendPaths.addAll(backendContract.getHealthEndpoints());
        }
        if (backendContract.getOpenApiEndpoints() != null) {
            backendPaths.addAll(backendContract.getOpenApiEndpoints());
        }

        List<FrontendRequestOrigin> mismatches = new ArrayList<>();
        List<String> requestedPaths = new ArrayList<>();
        for (FrontendRequestOrigin req : frontendRequests) {
            requestedPaths.add(req.path);
            boolean matched = false;
            for (String bp : backendPaths) {
                if (isRouteMatch(req.path, bp)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                mismatches.add(req);
            }
        }

        if (!mismatches.isEmpty()) {
            FrontendRequestOrigin firstMismatch = mismatches.get(0);
            String traceback = firstMismatch.file + " line " + firstMismatch.line;
            String msg = String.format(
                    "Deployment Contract Mismatch: Frontend requests endpoint '%s' (origin: %s) but backend does not support it.\n" +
                    "Discovered Backend Endpoints: %s\n" +
                    "Requested Frontend Endpoints: %s",
                    firstMismatch.path, traceback, backendPaths, requestedPaths
            );
            throw new com.autopilot.service.deployment.validation.DeploymentContractMismatchException(
                    backendPaths, requestedPaths, traceback, msg
            );
        }
    }

    private boolean isRouteMatch(String reqPath, String backendPath) {
        if (reqPath == null || backendPath == null) return false;

        String r = stripSlash(reqPath);
        String b = stripSlash(backendPath);

        if (r.equalsIgnoreCase(b)) return true;

        String rNoApi = stripSlash(r.replaceFirst("(?i)^/api", ""));
        String bNoApi = stripSlash(b.replaceFirst("(?i)^/api", ""));

        if (rNoApi.equalsIgnoreCase(b) || r.equalsIgnoreCase(bNoApi) || rNoApi.equalsIgnoreCase(bNoApi)) {
            return true;
        }

        return false;
    }

    private String stripSlash(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("/")) s = s.substring(1);
        if (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static class FrontendRequestOrigin {
        public final String path;
        public final String file;
        public final int line;

        public FrontendRequestOrigin(String path, String file, int line) {
            this.path = path;
            this.file = file;
            this.line = line;
        }
    }

    private void scanFrontendForRequests(File dir, List<FrontendRequestOrigin> results) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                String name = f.getName().toLowerCase();
                if (!name.equals("node_modules") && !name.equals("dist") && !name.equals("build") && !name.equals(".git") && !name.equals(".idea") && !name.equals("out")) {
                    scanFrontendForRequests(f, results);
                }
            } else {
                String name = f.getName().toLowerCase();
                if (name.endsWith(".js") || name.endsWith(".ts") || name.endsWith(".jsx") || name.endsWith(".tsx") || name.endsWith(".html") || name.endsWith(".vue") || name.endsWith(".svelte")) {
                    scanFileForRequests(f, results);
                }
            }
        }
    }

    private void scanFileForRequests(File file, List<FrontendRequestOrigin> results) {
        try {
            List<String> lines = java.nio.file.Files.readAllLines(file.toPath(), java.nio.charset.StandardCharsets.UTF_8);
            Pattern pathPattern = Pattern.compile("(?:/api/|/deploy/|/register/|/login/|/api|/deploy|/register|/login)[a-zA-Z0-9_\\-/]*");
            for (int i = 0; i < lines.size(); i++) {
                String lineContent = lines.get(i).trim();
                if (lineContent.startsWith("import ") || lineContent.startsWith("export ") ||
                    lineContent.contains("from '") || lineContent.contains("from \"") ||
                    lineContent.contains("require(") ||
                    lineContent.startsWith("//") || lineContent.startsWith("/*") || lineContent.startsWith("*")) {
                    continue;
                }
                if (lineContent.contains("fetch") || lineContent.contains("axios") || lineContent.contains("http") || lineContent.contains("url") || lineContent.contains("path") || lineContent.contains("api") || lineContent.contains("deploy")) {
                    Matcher m = pathPattern.matcher(lineContent);
                    while (m.find()) {
                        String matchedPath = m.group(0);
                        if (matchedPath.length() > 1 &&
                            !matchedPath.endsWith(".js") && !matchedPath.endsWith(".ts") &&
                            !matchedPath.endsWith(".jsx") && !matchedPath.endsWith(".tsx") &&
                            !matchedPath.endsWith(".json") &&
                            !matchedPath.endsWith("Service") && !matchedPath.endsWith("Instance")) {
                            results.add(new FrontendRequestOrigin(matchedPath, file.getName(), i + 1));
                        }
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
    }

    private List<String> extractMatches(Pattern pattern, String text) {
        List<String> results = new ArrayList<>();
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            results.add(m.group(1));
        }
        return results;
    }

    private int probeStatusCode(String instanceId, String url, String region, AwsCredentialsDto creds) {
        return probeStatusCode(instanceId, url, region, creds, false);
    }

    private int probeStatusCode(String instanceId, String urlOrCmd, String region, AwsCredentialsDto creds, boolean isFullCmd) {
        String cmd;
        if (isFullCmd) {
            cmd = urlOrCmd;
        } else {
            cmd = "curl -s -o /dev/null -w '%{http_code}' --max-time 10 " + urlOrCmd;
        }
        String result = executeSsm(instanceId, cmd, region, creds).trim().replaceAll("[^0-9]", "");
        try { return Integer.parseInt(result); } catch (Exception e) { return 0; }
    }

    public static class ResponseProbe {
        public final int statusCode;
        public final String body;

        public ResponseProbe(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }
    }

    private ResponseProbe probeResponse(String instanceId, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s -w '\\n%{http_code}' --max-time 10 " + url;
        String rawOutput = executeSsm(instanceId, cmd, region, creds);
        if (rawOutput == null || rawOutput.isEmpty()) {
            return new ResponseProbe(0, "");
        }
        String[] lines = rawOutput.split("\\r?\\n");
        if (lines.length == 0) {
            return new ResponseProbe(0, "");
        }
        String statusStr = lines[lines.length - 1].trim().replaceAll("[^0-9]", "");
        int code = 0;
        try {
            code = Integer.parseInt(statusStr);
        } catch (Exception e) {
            // fallback
        }

        StringBuilder bodyBuilder = new StringBuilder();
        for (int i = 0; i < lines.length - 1; i++) {
            bodyBuilder.append(lines[i]).append("\n");
        }
        String body = bodyBuilder.toString().trim();
        return new ResponseProbe(code, body);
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

    private ConnectivityReport failure(ConnectivityGraph graph, List<ConnectivityHop> hops,
                                       String error, String diagnosis, String suggestion) {
        return failure(graph, hops, HopType.BROWSER_SIMULATION, error, diagnosis, suggestion);
    }

    private ConnectivityReport failure(ConnectivityGraph graph, List<ConnectivityHop> hops, HopType failedHop,
                                       String error, String diagnosis, String suggestion) {
        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), false, hops,
                new ConnectivityFailure(failedHop, error, diagnosis, suggestion));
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
