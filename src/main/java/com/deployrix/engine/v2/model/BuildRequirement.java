package com.deployrix.engine.v2.model;

import java.util.List;
import java.util.Map;

public record BuildRequirement(
    String builderImage,
    List<String> buildSteps,
    List<String> outputPaths,
    Map<String, String> buildArgs
) {}
