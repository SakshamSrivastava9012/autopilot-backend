package com.deployrix.engine.v2.plugin;

import com.deployrix.engine.v2.model.RepositoryContext;

public interface FrameworkDetector {
    boolean detect(RepositoryContext context);
    int priority();
}
