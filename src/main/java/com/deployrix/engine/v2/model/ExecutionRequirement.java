package com.deployrix.engine.v2.model;

import java.util.List;
import java.util.Map;

public record ExecutionRequirement(
    String baseImage,
    List<String> entrypoint,
    List<String> defaultArguments,
    String workingDirectory,
    String runUser,
    Map<String, String> systemProperties
) {}
