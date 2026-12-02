package com.autopilot.graph;

/**
 * Extensible enum representing service dependency types in the repository graph.
 */
public enum DependencyType {
    API,
    DATABASE,
    CACHE,
    QUEUE,
    WORKER,
    EVENT,
    GRAPHQL,
    WEBSOCKET,
    AUTH,
    STATIC_ASSET,
    UNKNOWN
}
