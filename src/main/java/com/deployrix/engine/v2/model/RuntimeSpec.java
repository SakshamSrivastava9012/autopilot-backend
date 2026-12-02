package com.deployrix.engine.v2.model;

import java.util.List;
import java.util.Map;

public record RuntimeSpec(
    RuntimeType runtimeType,
    ArtifactType artifactType,
    DockerStrategy dockerStrategy,
    DeploymentStrategy deploymentStrategy,
    BuildRequirement buildRequirement,
    ExecutionRequirement executionRequirement,
    List<Integer> exposedPorts,
    Map<String, String> requiredEnvDefaults
) {}
