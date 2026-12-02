package com.deployrix.engine.v2.impl.go;

import com.deployrix.engine.v2.model.*;
import com.deployrix.engine.v2.plugin.*;
import com.deployrix.engine.v2.templates.DockerTemplateFactory;
import java.util.List;
import java.util.Map;

public class GoPlugin implements FrameworkPlugin {

    @Override
    public String getFrameworkId() { return "go-native"; }

    @Override
    public FrameworkDetector getDetector() {
        return new FrameworkDetector() {
            @Override
            public boolean detect(RepositoryContext context) {
                return context.fileExists("go.mod");
            }
            @Override
            public int priority() { return 150; }
        };
    }

    @Override
    public RuntimeResolver getRuntimeResolver() {
        return context -> new RuntimeSpec(
            RuntimeType.NATIVE_BINARY,
            ArtifactType.COMPILED_BINARY,
            DockerStrategy.DISTROLESS,
            DeploymentStrategy.CONTAINER_SERVICE,
            new BuildRequirement(
                "golang:1.22-alpine",
                List.of("go mod download", "CGO_ENABLED=0 GOOS=linux go build -o main ."),
                List.of("main"),
                Map.of()
            ),
            new ExecutionRequirement(
                "gcr.io/distroless/static-debian12",
                List.of("/app/binary"),
                List.of(),
                "/app",
                "nonroot",
                Map.of()
            ),
            List.of(8080),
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
            @Override public List<String> getHealthCommand(RuntimeSpec spec) { return List.of("/app/binary", "-health-check"); }
            @Override public List<Integer> getExpectedStatusCodes() { return List.of(200); }
            @Override public int getInitialDelaySeconds() { return 2; }
            @Override public int getPeriodSeconds() { return 5; }
        };
    }
}
