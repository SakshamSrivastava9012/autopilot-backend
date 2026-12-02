package com.deployrix.engine.v2.templates;

import com.deployrix.engine.v2.model.RuntimeSpec;

public class DockerTemplateFactory {

    public static String generate(RuntimeSpec spec) {
        return switch (spec.dockerStrategy()) {
            case NGINX_SPA -> generateNginxSpaTemplate(spec);
            case TEMURIN -> generateTemurinJvmTemplate(spec);
            case DISTROLESS -> generateDistrolessTemplate(spec);
            case PYTHON_SLIM -> generatePythonSlimTemplate(spec);
            default -> throw new IllegalArgumentException("Unsupported Docker Strategy: " + spec.dockerStrategy());
        };
    }

    private static String generateNginxSpaTemplate(RuntimeSpec spec) {
        var build = spec.buildRequirement();
        var exec = spec.executionRequirement();
        return """
            # Multi-stage Build
            FROM %s AS builder
            WORKDIR /app
            COPY . .
            RUN %s

            # Runtime Stage
            FROM %s
            COPY --from=builder /app/%s /usr/share/nginx/html/
            COPY nginx.conf /etc/nginx/conf.d/default.conf
            EXPOSE %s
            USER %s
            ENTRYPOINT %s
            """.formatted(
                build.builderImage(),
                String.join(" && ", build.buildSteps()),
                exec.baseImage(),
                build.outputPaths().get(0),
                spec.exposedPorts().get(0),
                exec.runUser(),
                exec.entrypoint().toString()
            );
    }

    private static String generateTemurinJvmTemplate(RuntimeSpec spec) {
        var build = spec.buildRequirement();
        var exec = spec.executionRequirement();
        return """
            # Multi-stage JVM Build
            FROM %s AS builder
            WORKDIR /build
            COPY . .
            RUN %s

            # Runtime Stage
            FROM %s
            WORKDIR /app
            COPY --from=builder /build/%s app.jar
            EXPOSE %s
            USER %s
            ENTRYPOINT ["java", "-jar", "app.jar"]
            """.formatted(
                build.builderImage(),
                String.join(" && ", build.buildSteps()),
                exec.baseImage(),
                build.outputPaths().get(0),
                spec.exposedPorts().get(0),
                exec.runUser()
            );
    }

    private static String generateDistrolessTemplate(RuntimeSpec spec) {
        var build = spec.buildRequirement();
        var exec = spec.executionRequirement();
        return """
            # Native Multi-stage Build
            FROM %s AS builder
            WORKDIR /src
            COPY . .
            RUN %s

            # Minimal Distroless Stage
            FROM %s
            COPY --from=builder /src/%s /app/binary
            EXPOSE %s
            USER %s
            ENTRYPOINT ["/app/binary"]
            """.formatted(
                build.builderImage(),
                String.join(" && ", build.buildSteps()),
                exec.baseImage(),
                build.outputPaths().get(0),
                spec.exposedPorts().get(0),
                exec.runUser()
            );
    }

    private static String generatePythonSlimTemplate(RuntimeSpec spec) {
        var build = spec.buildRequirement();
        var exec = spec.executionRequirement();
        return """
            FROM %s
            WORKDIR /app
            COPY requirements.txt .
            RUN pip install --no-cache-dir -r requirements.txt
            COPY . .
            EXPOSE %s
            USER %s
            ENTRYPOINT %s
            """.formatted(
                exec.baseImage(),
                spec.exposedPorts().get(0),
                exec.runUser(),
                exec.entrypoint().toString()
            );
    }
}
