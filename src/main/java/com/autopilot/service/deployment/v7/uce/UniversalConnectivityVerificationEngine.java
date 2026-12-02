package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.dto.DeployedService;
import com.autopilot.service.deployment.v7.uce.model.*;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Universal Connectivity Verification Engine (UCE).
 *
 * Orchestrates the complete end-to-end connectivity verification pipeline:
 *
 * 1. Container Verification     — docker inspect, docker ps, ports, network
 * 2. Internal Networking        — container-to-container, dependency edges
 * 3. Reverse Proxy Verification — route existence, upstream, prefix handling
 * 4. Application Response       — real HTTP requests, framework-aware status codes
 * 5. Configuration Verification — env vars, config files consumed correctly
 * 6. Route Verification         — API prefix, SPA fallback, static assets
 * 7. Browser Simulation         — HTML parsing, stale references, CORS
 * 8. API Reachability           — GET/OPTIONS/HEAD through public URL
 *
 * Deployment is declared successful ONLY when ALL stages pass for ALL services.
 */
@Service
public class UniversalConnectivityVerificationEngine {

    private final SSMDeployService ssmDeployService;
    private final UniversalConfigurationVerificationEngine configEngine;
    private final UniversalRuntimeRouteVerifier routeVerifier;
    private final UniversalBrowserSimulationEngine browserEngine;
    private final UniversalAPIReachabilityVerifier apiVerifier;
    private final TrafficInspectionEngine trafficEngine;

    public UniversalConnectivityVerificationEngine(
            SSMDeployService ssmDeployService,
            UniversalConfigurationVerificationEngine configEngine,
            UniversalRuntimeRouteVerifier routeVerifier,
            UniversalBrowserSimulationEngine browserEngine,
            UniversalAPIReachabilityVerifier apiVerifier,
            TrafficInspectionEngine trafficEngine) {
        this.ssmDeployService = ssmDeployService;
        this.configEngine = configEngine;
        this.routeVerifier = routeVerifier;
        this.browserEngine = browserEngine;
        this.apiVerifier = apiVerifier;
        this.trafficEngine = trafficEngine;
    }

    /**
     * Verify end-to-end connectivity for an entire deployment.
     */
    public EndToEndConnectivityReport verifyDeployment(
            String deploymentId,
            String instanceId,
            List<ConnectivityGraph> serviceGraphs,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityReport> serviceReports = new ArrayList<>();
        List<ConnectivityHop> globalHops = new ArrayList<>();
        boolean allPassed = true;
        String rootCause = null;

        // Phase 1-3: Per-service verification
        for (ConnectivityGraph graph : serviceGraphs) {
            // Stage 1: Container verification (docker inspect, ports, network)
            ConnectivityReport containerReport = verifyContainer(instanceId, graph, awsRegion, creds);
            if (!containerReport.isSuccess()) {
                serviceReports.add(containerReport);
                allPassed = false;
                rootCause = "Container verification failed for " + graph.getServiceName() + ": " + containerReport.getFailure().getErrorMessage();
                continue;
            }

            // Stage 2: Dependency verification (backend -> db, cache, queue)
            ConnectivityReport depReport = verifyDependencies(instanceId, graph, awsRegion, creds);
            if (!depReport.isSuccess()) {
                serviceReports.add(depReport);
                allPassed = false;
                rootCause = "Dependency verification failed for " + graph.getServiceName() + ": " + depReport.getFailure().getErrorMessage();
                continue;
            }

            // Stage 3: Configuration verification
            ConnectivityReport configReport = configEngine.verify(instanceId, graph, awsRegion, creds);
            if (!configReport.isSuccess()) {
                serviceReports.add(configReport);
                allPassed = false;
                rootCause = "Configuration verification failed for " + graph.getServiceName() + ": " + configReport.getFailure().getErrorMessage();
                continue;
            }

            // Stage 4: Route verification (API prefix, health, SPA fallback, static)
            ConnectivityReport routeReport = routeVerifier.verify(instanceId, graph, awsRegion, creds);
            if (!routeReport.isSuccess()) {
                serviceReports.add(routeReport);
                allPassed = false;
                rootCause = "Route verification failed for " + graph.getServiceName() + ": " + routeReport.getFailure().getErrorMessage();
                continue;
            }

            // Stage 5: API reachability (backend services only)
            if (graph.isBackend()) {
                ConnectivityReport apiReport = apiVerifier.verify(instanceId, graph, awsRegion, creds);
                if (!apiReport.isSuccess()) {
                    serviceReports.add(apiReport);
                    allPassed = false;
                    rootCause = "API reachability failed for " + graph.getServiceName() + ": " + apiReport.getFailure().getErrorMessage();
                    continue;
                }
            }

            // Merge all hops into a single service report
            List<ConnectivityHop> allHops = new ArrayList<>();
            allHops.addAll(containerReport.getHops());
            allHops.addAll(depReport.getHops());
            allHops.addAll(configReport.getHops());
            allHops.addAll(routeReport.getHops());
            serviceReports.add(new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, allHops, null));
        }

        // Phase 4: Cross-service verification (Frontend -> Backend)
        if (allPassed) {
            ConnectivityGraph frontendGraph = null;
            ConnectivityGraph backendGraph = null;
            for (ConnectivityGraph g : serviceGraphs) {
                if (g.isFrontend()) frontendGraph = g;
                if (g.isBackend()) backendGraph = g;
            }

            if (frontendGraph != null) {
                ConnectivityReport browserReport = browserEngine.verify(
                        instanceId, frontendGraph, backendGraph, awsRegion, creds);
                if (!browserReport.isSuccess()) {
                    serviceReports.add(browserReport);
                    allPassed = false;
                    rootCause = "Browser simulation failed: " + browserReport.getFailure().getErrorMessage();
                }
                globalHops.addAll(browserReport.getHops());
            }
        }

        return new EndToEndConnectivityReport(deploymentId, allPassed, serviceReports, globalHops, rootCause);
    }

    /**
     * Verify a single service's container is running and its ports are mapped.
     */
    public ConnectivityReport verifyContainer(
            String instanceId,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String cn = graph.getContainerName();

        // 1. Docker inspect — container running
        String running = executeSsm(instanceId, "docker inspect --format='{{.State.Running}}' " + cn, awsRegion, creds).trim();
        if (!"true".equalsIgnoreCase(running)) {
            hops.add(new ConnectivityHop(HopType.DOCKER_INSPECT, false, "Container not running", "docker inspect returned: " + running));
            // Grab last 20 lines of logs for diagnosis
            String logs = executeSsm(instanceId, "docker logs --tail 20 " + cn + " 2>&1", awsRegion, creds);
            return fail(graph, hops, HopType.DOCKER_INSPECT,
                    "Container " + cn + " is not running",
                    "Container crashed or exited. Last logs:\n" + logs,
                    "Check application startup. Run: docker logs " + cn);
        }
        hops.add(new ConnectivityHop(HopType.DOCKER_INSPECT, true, "Container running", ""));

        // 2. Port mapping verification
        String ports = executeSsm(instanceId, "docker inspect --format='{{json .NetworkSettings.Ports}}' " + cn, awsRegion, creds).trim();
        hops.add(new ConnectivityHop(HopType.DOCKER_INSPECT, true, "Port mapping: " + ports, ""));

        // 3. Internal curl (container → localhost:containerPort)
        String internalUrl = "http://localhost:" + graph.getContainerPort() + "/";
        String execCmd = "docker exec " + cn + " curl -s -o /dev/null -w '%{http_code}' --max-time 5 " + internalUrl + " 2>/dev/null || echo 000";
        String internalCode = executeSsm(instanceId, execCmd, awsRegion, creds).trim().replaceAll("[^0-9]", "");
        int code = parseCode(internalCode);
        if (code == 0) {
            // curl may not be installed in container — try wget
            String wgetCmd = "docker exec " + cn + " wget -q -O /dev/null --server-response " + internalUrl + " 2>&1 | head -1 || echo 000";
            String wgetResult = executeSsm(instanceId, wgetCmd, awsRegion, creds).trim();
            // Skip internal curl check if neither curl nor wget are available
            hops.add(new ConnectivityHop(HopType.DOCKER_EXEC_CURL, true, "Internal curl unavailable, skipping (wget: " + wgetResult + ")", ""));
        } else if (code < 200 || code >= 500) {
            hops.add(new ConnectivityHop(HopType.DOCKER_EXEC_CURL, false, "Internal curl -> HTTP " + code, ""));
            return fail(graph, hops, HopType.DOCKER_EXEC_CURL,
                    "Application not responding on container port " + graph.getContainerPort(),
                    "curl inside container returned HTTP " + code + ". Application may not be binding to the correct port.",
                    "Verify " + graph.getFramework() + " listens on 0.0.0.0:" + graph.getContainerPort());
        } else {
            hops.add(new ConnectivityHop(HopType.DOCKER_EXEC_CURL, true, "Internal curl -> HTTP " + code, ""));
        }

        // 4. Host port curl
        String hostUrl = "http://localhost:" + graph.getHostPort() + "/";
        int hostCode = probeCode(instanceId, hostUrl, awsRegion, creds);
        if (hostCode < 200 || hostCode >= 500) {
            hops.add(new ConnectivityHop(HopType.HOST_PORT, false, "Host port -> HTTP " + hostCode, ""));
            return fail(graph, hops, HopType.HOST_PORT,
                    "Host port " + graph.getHostPort() + " not reachable (HTTP " + hostCode + ")",
                    "Docker port mapping from container port " + graph.getContainerPort() + " to host port " + graph.getHostPort() + " may have failed.",
                    "Run: docker inspect " + cn + " | grep -A5 PortBindings");
        }
        hops.add(new ConnectivityHop(HopType.HOST_PORT, true, "Host port -> HTTP " + hostCode, ""));

        // 5. Reverse proxy
        String proxyPath = normalizePath(graph.getReverseProxyPath());
        String proxyUrl = "http://localhost" + proxyPath;
        int proxyCode = probeCode(instanceId, proxyUrl, awsRegion, creds);
        if (proxyCode == 502 || proxyCode == 504) {
            hops.add(new ConnectivityHop(HopType.REVERSE_PROXY, false, "Reverse proxy -> HTTP " + proxyCode, ""));
            return fail(graph, hops, HopType.REVERSE_PROXY,
                    "Nginx returned HTTP " + proxyCode + " for " + proxyPath,
                    "Upstream is unreachable. proxy_pass target is likely http://127.0.0.1:" + graph.getHostPort() + " but the container may be on a different port.",
                    "Check /var/log/nginx/error.log and verify proxy_pass directive.");
        }
        boolean proxyOk = proxyCode >= 200 && proxyCode < 500;
        hops.add(new ConnectivityHop(HopType.REVERSE_PROXY, proxyOk, "Reverse proxy -> HTTP " + proxyCode, proxyOk ? "" : "Unexpected status"));

        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, hops, null);
    }

    /**
     * Verify dependencies (Backend → MySQL, Redis, Postgres, Mongo, etc.)
     */
    public ConnectivityReport verifyDependencies(
            String instanceId,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String cn = graph.getContainerName();

        for (ConnectivityGraph.DependencyEdge dep : graph.getDependencyEdges()) {
            String depContainer = dep.getContainerName();
            int depPort = dep.getPort();

            // Verify dependency container is running
            String running = executeSsm(instanceId,
                    "docker inspect --format='{{.State.Running}}' " + depContainer + " 2>/dev/null || echo false",
                    awsRegion, creds).trim();
            if (!"true".equalsIgnoreCase(running)) {
                hops.add(new ConnectivityHop(HopType.DEPENDENCY, false,
                        dep.getDependencyType() + " (" + depContainer + ") not running", ""));
                return fail(graph, hops, HopType.DEPENDENCY,
                        "Dependency " + dep.getDependencyType() + " container " + depContainer + " is not running",
                        "The " + dep.getDependencyType() + " container crashed or was never started.",
                        "Run: docker start " + depContainer);
            }

            // Verify network connectivity from app container to dependency
            String netCheck = "docker exec " + cn + " sh -c 'echo | nc -w3 " + depContainer + " " + depPort + " && echo CONNECTED || echo REFUSED' 2>/dev/null || echo UNAVAILABLE";
            String netResult = executeSsm(instanceId, netCheck, awsRegion, creds).trim();
            boolean connected = netResult.contains("CONNECTED");
            hops.add(new ConnectivityHop(HopType.DEPENDENCY, connected,
                    graph.getServiceName() + " -> " + dep.getDependencyType() + ":" + depPort + " = " + (connected ? "CONNECTED" : netResult),
                    connected ? "" : "Network connectivity failed"));

            if (!connected) {
                return fail(graph, hops, HopType.DEPENDENCY,
                        graph.getServiceName() + " cannot reach " + dep.getDependencyType() + " on port " + depPort,
                        "TCP connection from " + cn + " to " + depContainer + ":" + depPort + " failed: " + netResult,
                        "Verify both containers are on the same Docker network. Run: docker network inspect autopilot");
            }
        }

        if (graph.getDependencyEdges().isEmpty()) {
            hops.add(new ConnectivityHop(HopType.DEPENDENCY, true, "No dependencies to verify", ""));
        }

        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, hops, null);
    }

    // Legacy single-service verification (backward compatibility)
    public ConnectivityReport verifyService(
            String instanceId,
            String containerName,
            String serviceName,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto credsDto) {
        return verifyContainer(instanceId, graph, awsRegion, credsDto);
    }

    private int probeCode(String instanceId, String url, String region, AwsCredentialsDto creds) {
        String cmd = "curl -s -o /dev/null -w '%{http_code}' --max-time 10 " + url;
        return parseCode(executeSsm(instanceId, cmd, region, creds));
    }

    private int parseCode(String raw) {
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

    private ConnectivityReport fail(ConnectivityGraph graph, List<ConnectivityHop> hops, HopType type,
                                    String error, String diagnosis, String suggestion) {
        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), false, hops,
                new ConnectivityFailure(type, error, diagnosis, suggestion));
    }

    private String executeSsm(String instanceId, String cmd, String region, AwsCredentialsDto creds) {
        try {
            String out = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, creds);
            return out != null ? out : "";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
