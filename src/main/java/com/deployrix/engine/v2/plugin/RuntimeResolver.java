package com.deployrix.engine.v2.plugin;

import com.deployrix.engine.v2.model.RepositoryContext;
import com.deployrix.engine.v2.model.RuntimeSpec;

public interface RuntimeResolver {
    RuntimeSpec resolve(RepositoryContext context);
}
