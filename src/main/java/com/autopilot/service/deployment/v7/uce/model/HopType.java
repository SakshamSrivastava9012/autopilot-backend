package com.autopilot.service.deployment.v7.uce.model;

public enum HopType {
    DOCKER_INSPECT,
    DOCKER_EXEC_CURL,
    HOST_PORT,
    REVERSE_PROXY,
    PUBLIC_URL,
    FRAMEWORK_ROUTER,
    ENDPOINT,
    INTER_SERVICE,
    DEPENDENCY,
    CONFIGURATION,
    BROWSER_SIMULATION,
    API_REACHABILITY,
    CORS,
    STATIC_ASSET,
    SPA_FALLBACK
}
