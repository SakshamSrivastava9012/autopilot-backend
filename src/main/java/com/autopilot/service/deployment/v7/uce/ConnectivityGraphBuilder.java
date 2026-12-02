package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.DeployedService;
import com.autopilot.service.deployment.v7.uce.adapters.FrameworkAdapter;
import com.autopilot.service.deployment.v7.uce.adapters.FrameworkAdapterRegistry;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityGraph;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds an immutable ConnectivityGraph from a DeployedService.
 * Uses framework adapters to discover health endpoints, API prefixes,
 * context paths, and other framework-specific routing metadata.
 *
 * This graph becomes the single source of truth for all connectivity verification.
 */
public class ConnectivityGraphBuilder {

    /**
     * Build a ConnectivityGraph from a DeployedService and its metadata.
     */
    public static ConnectivityGraph buildFromService(
            DeployedService ds,
            String publicUrl,
            File repoDir,
            List<ConnectivityGraph.DependencyEdge> dependencyEdges,
            Map<String, String> injectedEnvVars) {

        FrameworkAdapter adapter = FrameworkAdapterRegistry.getAdapter(ds.getFramework());

        String healthEndpoint = "/";
        String apiPrefix = "";
        String contextPath = "";
        String staticPrefix = "";
        boolean websocketSupport = false;
        boolean spaFallback = false;

        if (adapter != null) {
            String disc = adapter.discoverHealthEndpoint(repoDir);
            if (disc != null && !disc.isEmpty()) healthEndpoint = disc;

            disc = adapter.discoverApiPrefix(repoDir);
            if (disc != null && !disc.isEmpty()) apiPrefix = disc;

            disc = adapter.discoverContextPath(repoDir);
            if (disc != null && !disc.isEmpty()) contextPath = disc;

            disc = adapter.discoverStaticDirectory(repoDir);
            if (disc != null && !disc.isEmpty()) staticPrefix = disc;

            List<String> wsRoutes = adapter.discoverWebsocketRoutes(repoDir);
            websocketSupport = wsRoutes != null && !wsRoutes.isEmpty();
        }

        // Determine role
        String role = ds.getRole();
        if (role == null || role.isEmpty()) {
            role = "backend";
        }

        // SPA frameworks get fallback behavior
        String fw = ds.getFramework() != null ? ds.getFramework().toLowerCase() : "";
        if (fw.contains("react") || fw.contains("vue") || fw.contains("angular")
                || fw.contains("svelte") || fw.contains("next") || fw.contains("nuxt")) {
            spaFallback = true;
        }

        // Compute expected env vars based on injected vars
        List<String> expectedEnvVars = injectedEnvVars != null ? new ArrayList<>(injectedEnvVars.keySet()) : List.of();

        return ConnectivityGraph.builder()
                .serviceId(ds.getServiceId())
                .serviceName(ds.getName())
                .role(role)
                .publicUrl(publicUrl)
                .reverseProxyPath(ds.getBasePath())
                .hostPort(ds.getHostPort())
                .containerPort(ds.getPort())
                .containerName(ds.getContainerName())
                .runtimeExecutable(ds.getStartCommand())
                .framework(ds.getFramework())
                .protocol(ds.getProtocol() != null ? ds.getProtocol() : "HTTP")
                .healthEndpoint(healthEndpoint)
                .apiPrefix(apiPrefix)
                .contextPath(contextPath)
                .staticPrefix(staticPrefix)
                .websocketSupport(websocketSupport)
                .spaFallback(spaFallback)
                .path(ds.getPath())
                .expectedEnvVars(expectedEnvVars)
                .expectedConfig(injectedEnvVars != null ? injectedEnvVars : Map.of())
                .dependencyEdges(dependencyEdges != null ? dependencyEdges : List.of())
                .backendContract(ds.getBackendContract())
                .build();
    }

    /**
     * Legacy compatibility: build from raw parameters.
     */
    public static ConnectivityGraph build(
            String publicUrl,
            String reverseProxyPath,
            int hostPort,
            int containerPort,
            String runtimeExecutable,
            String framework,
            String protocol,
            File repoDir) {

        FrameworkAdapter adapter = FrameworkAdapterRegistry.getAdapter(framework);

        String healthEndpoint = "/health";
        String apiPrefix = "";
        String staticPrefix = "";
        boolean websocketSupport = false;

        if (adapter != null) {
            String disc = adapter.discoverHealthEndpoint(repoDir);
            if (disc != null && !disc.isEmpty()) healthEndpoint = disc;

            disc = adapter.discoverApiPrefix(repoDir);
            if (disc != null && !disc.isEmpty()) apiPrefix = disc;

            disc = adapter.discoverStaticDirectory(repoDir);
            if (disc != null && !disc.isEmpty()) staticPrefix = disc;

            websocketSupport = adapter.discoverWebsocketRoutes(repoDir) != null
                    && !adapter.discoverWebsocketRoutes(repoDir).isEmpty();
        }

        String fw = framework != null ? framework.toLowerCase() : "";
        boolean spaFallback = fw.contains("react") || fw.contains("vue")
                || fw.contains("angular") || fw.contains("svelte")
                || fw.contains("next") || fw.contains("nuxt");

        return ConnectivityGraph.builder()
                .publicUrl(publicUrl)
                .reverseProxyPath(reverseProxyPath)
                .hostPort(hostPort)
                .containerPort(containerPort)
                .runtimeExecutable(runtimeExecutable)
                .framework(framework)
                .protocol(protocol)
                .healthEndpoint(healthEndpoint)
                .apiPrefix(apiPrefix)
                .staticPrefix(staticPrefix)
                .websocketSupport(websocketSupport)
                .spaFallback(spaFallback)
                .build();
    }
}
