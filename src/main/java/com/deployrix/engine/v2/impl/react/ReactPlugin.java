package com.deployrix.engine.v2.impl.react;

import com.deployrix.engine.v2.model.*;
import com.deployrix.engine.v2.plugin.*;
import com.deployrix.engine.v2.templates.DockerTemplateFactory;
import java.util.List;
import java.util.Map;

public class ReactPlugin implements FrameworkPlugin {

    @Override
    public String getFrameworkId() { return "react-vite"; }

    @Override
    public FrameworkDetector getDetector() {
        return new FrameworkDetector() {
            @Override
            public boolean detect(RepositoryContext context) {
                return context.fileExists("package.json") &&
                       context.readFileContent("package.json")
                              .map(c -> c.contains("\"react\""))
                              .orElse(false);
            }
            @Override
            public int priority() { return 100; }
        };
    }

    @Override
    public RuntimeResolver getRuntimeResolver() {
        return context -> new RuntimeSpec(
            RuntimeType.STATIC_ASSETS,
            ArtifactType.STATIC_SPA,
            DockerStrategy.NGINX_SPA,
            DeploymentStrategy.STATIC_CDN,
            new BuildRequirement(
                "node:20-alpine",
                List.of("npm ci", "npm run build"),
                List.of("dist"),
                Map.of()
            ),
            new ExecutionRequirement(
                "nginx:alpine",
                List.of("nginx", "-g", "daemon off;"),
                List.of(),
                "/usr/share/nginx/html",
                "nginx",
                Map.of()
            ),
            List.of(80),
            Map.of()
        );
    }

    @Override
    public DockerGenerator getDockerGenerator() {
        return DockerTemplateFactory::generate;
    }

    @Override
    public HealthCheckStrategy getHealthStrategy() {
        return new HealthCheckStrategy() {
            @Override public List<String> getHealthCommand(RuntimeSpec spec) { return List.of("curl", "-f", "http://localhost/"); }
            @Override public List<Integer> getExpectedStatusCodes() { return List.of(200); }
            @Override public int getInitialDelaySeconds() { return 5; }
            @Override public int getPeriodSeconds() { return 10; }
        };
    }
}
