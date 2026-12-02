package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;

public interface FrameworkAdapter {
    boolean supports(String frameworkName);

    String discoverHealthEndpoint(File repoDir);
    String discoverApiPrefix(File repoDir);
    String discoverApplicationRoot(File repoDir);
    String discoverContextPath(File repoDir);
    String discoverStaticDirectory(File repoDir);
    String discoverSwaggerOpenApiEndpoint(File repoDir);
    List<String> discoverWebsocketRoutes(File repoDir);
    List<String> discoverManagementEndpoints(File repoDir);
}
