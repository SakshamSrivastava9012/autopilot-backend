package com.deployrix.engine.v2.plugin;

import com.deployrix.engine.v2.model.RuntimeSpec;

public interface DockerGenerator {
    String generateDockerfile(RuntimeSpec spec);
}
