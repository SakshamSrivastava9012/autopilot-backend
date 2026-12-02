package com.autopilot.service.deployment.strategies;

import com.autopilot.analyzer.model.FrameworkMetadata;
import com.autopilot.analyzer.model.RuntimeType;
import org.springframework.stereotype.Component;

public class RuntimeStrategies {

    @Component
    public static class StaticSiteRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.STATIC;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String pmCmd = metadata.getPackageManager().name().toLowerCase();
            String installCmd = pmCmd.equals("none") ? "echo 'no install'" : pmCmd + " install";
            if (pmCmd.equals("yarn")) installCmd = "yarn install";
            else if (pmCmd.equals("pnpm")) installCmd = "pnpm install";
            else if (pmCmd.equals("bun")) installCmd = "bun install";

            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "npm run build";
            String outDir = metadata.getOutputDirectory() != null ? metadata.getOutputDirectory() : "dist";

            String basePath = metadata.getBasePath();
            if (basePath == null || basePath.isBlank()) {
                basePath = "/";
            }
            if (!basePath.startsWith("/")) {
                basePath = "/" + basePath;
            }
            String cleanBase = basePath.endsWith("/") ? basePath.substring(0, basePath.length() - 1) : basePath;
            String routingBase = cleanBase + "/";
            String assetsBase = cleanBase + "/assets/";
            String fallbackPath = cleanBase + "/index.html";

            String rewriteRule = "";
            if (cleanBase != null && !cleanBase.isEmpty() && !cleanBase.equals("/")) {
                rewriteRule = "    rewrite ^" + cleanBase + "(/?.*)$ $1 last;\\n";
            }

            String rawNginxConf = "server {\n" +
                    "    listen 80;\n" +
                    rewriteRule +
                    "    location / {\n" +
                    "        root /usr/share/nginx/html;\n" +
                    "        index index.html index.htm;\n" +
                    "        try_files $uri $uri/ /index.html;\n" +
                    "    }\n" +
                    "    location ~* \\.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|map|json)$ {\n" +
                    "        root /usr/share/nginx/html;\n" +
                    "        try_files $uri =404;\n" +
                    "    }\n" +
                    "}\n";

            String cleanNginx = rawNginxConf
                    .replace("\r", "")
                    .replace("'", "'\\''")
                    .replace("\n", "\\n");

            return """
                    # Stage 1: Build static assets
                    FROM node:lts-alpine AS builder
                    WORKDIR /app
                    COPY package*.json ./
                    RUN --mount=type=cache,target=/root/.npm %s
                    COPY . .
                    RUN %s

                    # Stage 2: Serve with Nginx
                    FROM nginx:alpine
                    COPY --from=builder /app/%s /usr/share/nginx/html

                    # Nginx Configuration for Single Page Applications (Routing fallback)
                    RUN printf '%s' > /etc/nginx/conf.d/default.conf

                    EXPOSE 80
                    CMD ["nginx", "-g", "daemon off;"]
                    """.formatted(installCmd, buildCmd, outDir, cleanNginx);
        }

        @Override
        public int containerPort(FrameworkMetadata metadata) {
            return 80;
        }
    }


    @Component
    public static class NodeSsrRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.SSR;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String pmCmd = metadata.getPackageManager().name().toLowerCase();
            String installCmd = pmCmd.equals("none") ? "npm install" : pmCmd + " install";
            if (pmCmd.equals("yarn")) installCmd = "yarn install";
            else if (pmCmd.equals("pnpm")) installCmd = "pnpm install";
            else if (pmCmd.equals("bun")) installCmd = "bun install";

            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "npm run build";
            String startCmd = cleanStartupCommand(metadata.getStartCommand(), "node");
            if (startCmd == null || startCmd.isEmpty()) {
                startCmd = "node server.js";
            }

            return """
                    # Stage 1: Build SSR assets
                    FROM node:lts-alpine AS builder
                    WORKDIR /app
                    COPY package*.json ./
                    RUN --mount=type=cache,target=/root/.npm %s
                    COPY . .
                    RUN %s

                    # Stage 2: Clean runtime image
                    FROM node:lts-alpine
                    WORKDIR /app
                    COPY package*.json ./
                    RUN --mount=type=cache,target=/root/.npm npm ci --omit=dev
                    COPY --from=builder /app /app

                    # Run container as a non-root user for security
                    RUN chown -R node:node /app
                    USER node

                    EXPOSE %d
                    CMD %s
                    """.formatted(installCmd, buildCmd, metadata.getPort(), formatStartCommand(startCmd));
        }
    }

    @Component
    public static class NodeServerRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.NODE_SERVER;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String pmCmd = metadata.getPackageManager().name().toLowerCase();
            String installCmd = pmCmd.equals("none") ? "npm install" : pmCmd + " install";

            String buildCmd = metadata.getBuildCommand() != null && !metadata.getBuildCommand().isEmpty()
                    ? "RUN " + metadata.getBuildCommand() : "";
            String startCmd = cleanStartupCommand(metadata.getStartCommand(), "node");
            if (startCmd == null || startCmd.isEmpty()) {
                startCmd = "node index.js";
            }

            return """
                    # Stage 1: Build server
                    FROM node:lts-alpine AS builder
                    WORKDIR /app
                    COPY package*.json ./
                    RUN --mount=type=cache,target=/root/.npm %s
                    COPY . .
                    %s

                    # Stage 2: Runtime image
                    FROM node:lts-alpine
                    WORKDIR /app
                    COPY package*.json ./
                    RUN --mount=type=cache,target=/root/.npm npm ci --omit=dev
                    COPY --from=builder /app /app

                    # Run container as a non-root user
                    RUN chown -R node:node /app
                    USER node

                    EXPOSE %d
                    CMD %s
                    """.formatted(installCmd, buildCmd, metadata.getPort(), formatStartCommand(startCmd));
        }
    }

    @Component
    public static class JavaJarRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.JAVA_JAR;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "21";
            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "./mvnw clean package -DskipTests";
            String jarPath = "pom.xml".contains("pom.xml") ? "target/*.jar" : "build/libs/*.jar";

            return """
                    # Stage 1: Build jar
                    FROM maven:3.9.9-eclipse-temurin-%s AS builder
                    WORKDIR /build
                    COPY . .
                    RUN chmod +x mvnw gradlew 2>/dev/null || true
                    RUN --mount=type=cache,target=/root/.m2 %s

                    # Stage 2: Run jar
                    FROM eclipse-temurin:%s-jre-alpine
                    WORKDIR /app
                    COPY --from=builder /build/%s app.jar

                    # Create non-root app user
                    RUN addgroup -S appgroup && adduser -S appuser -G appgroup
                    RUN chown -R appuser:appgroup /app
                    USER appuser

                    EXPOSE %d
                    CMD ["java", "-jar", "app.jar"]
                    """.formatted(version, buildCmd, version, jarPath, metadata.getPort());
        }
    }

    @Component
    public static class PythonRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.PYTHON;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "3.10";
            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "pip install -r requirements.txt";
            String startCmd = cleanStartupCommand(metadata.getStartCommand(), metadata.getFrameworkType() != null ? metadata.getFrameworkType().name() : "django");
            if (startCmd == null || startCmd.isEmpty()) {
                if (metadata.getFrameworkType() != null && metadata.getFrameworkType().name().toLowerCase().contains("django")) {
                    startCmd = "python -m uvicorn backend.asgi:application --host 0.0.0.0 --port 8000";
                } else {
                    startCmd = "python app.py";
                }
            }
            String envLines = "";
            if (metadata.getEnvironmentVariables() != null && !metadata.getEnvironmentVariables().isEmpty()) {
                StringBuilder envBuilder = new StringBuilder();
                for (java.util.Map.Entry<String, String> entry : metadata.getEnvironmentVariables().entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        envBuilder.append("ENV ")
                                .append(entry.getKey().replaceAll("[^A-Za-z0-9_]", ""))
                                .append("=\"")
                                .append(entry.getValue().replace("\"", "\\\""))
                                .append("\"\n");
                    }
                }
                envLines = envBuilder.toString();
            }

            String settingsPatchLine = "RUN python -c \"import base64; exec(base64.b64decode(\'aW1wb3J0IG9zLCBnbG9iCgpwYXRjaF9jb2RlID0gJycnCiMgQWRkZWQgYnkgRGVwbG95cml4IFVuaXZlcnNhbCBSdW50aW1lIEhhcmRlbmluZwppbXBvcnQgb3MKCnRyeToKICAgIF9lbnZfaG9zdHMgPSBvcy5lbnZpcm9uLmdldCgnREpBTkdPX0FMTE9XRURfSE9TVFMnKSBvciBvcy5lbnZpcm9uLmdldCgnQUxMT1dFRF9IT1NUUycpCiAgICBpZiBfZW52X2hvc3RzOgogICAgICAgIF9wYXJzZWRfaG9zdHMgPSBbaC5zdHJpcCgpIGZvciBoIGluIF9lbnZfaG9zdHMuc3BsaXQoJywnKSBpZiBoLnN0cmlwKCldCiAgICAgICAgaWYgJyonIG5vdCBpbiBfcGFyc2VkX2hvc3RzOgogICAgICAgICAgICBfcGFyc2VkX2hvc3RzLmFwcGVuZCgnKicpCiAgICAgICAgQUxMT1dFRF9IT1NUUyA9IF9wYXJzZWRfaG9zdHMKICAgIGVsaWYgbm90IGdsb2JhbHMoKS5nZXQoJ0FMTE9XRURfSE9TVFMnKToKICAgICAgICBBTExPV0VEX0hPU1RTID0gWycqJ10KCiAgICBfZW52X2NzcmYgPSBvcy5lbnZpcm9uLmdldCgnREpBTkdPX0NTUkZfVFJVU1RFRF9PUklHSU5TJykgb3Igb3MuZW52aXJvbi5nZXQoJ0NTUkZfVFJVU1RFRF9PUklHSU5TJykKICAgIGlmIF9lbnZfY3NyZjoKICAgICAgICBfcGFyc2VkX2NzcmYgPSBbYy5zdHJpcCgpIGZvciBjIGluIF9lbnZfY3NyZi5zcGxpdCgnLCcpIGlmIGMuc3RyaXAoKV0KICAgICAgICBfZXhpc3RpbmdfY3NyZiA9IGdsb2JhbHMoKS5nZXQoJ0NTUkZfVFJVU1RFRF9PUklHSU5TJykKICAgICAgICBpZiBub3QgX2V4aXN0aW5nX2NzcmY6CiAgICAgICAgICAgIENTUkZfVFJVU1RFRF9PUklHSU5TID0gX3BhcnNlZF9jc3JmCiAgICAgICAgZWxpZiBpc2luc3RhbmNlKF9leGlzdGluZ19jc3JmLCBsaXN0KToKICAgICAgICAgICAgZm9yIF9jIGluIF9wYXJzZWRfY3NyZjoKICAgICAgICAgICAgICAgIGlmIF9jIG5vdCBpbiBfZXhpc3RpbmdfY3NyZjoKICAgICAgICAgICAgICAgICAgICBfZXhpc3RpbmdfY3NyZi5hcHBlbmQoX2MpCgogICAgX2Jhc2VfZGlyID0gZ2xvYmFscygpLmdldCgnQkFTRV9ESVInKQogICAgaWYgX2Jhc2VfZGlyIGFuZCBub3QgZ2xvYmFscygpLmdldCgnU1RBVElDX1JPT1QnKToKICAgICAgICBTVEFUSUNfUk9PVCA9IG9zLnBhdGguam9pbihzdHIoX2Jhc2VfZGlyKSwgJ3N0YXRpY2ZpbGVzJykKICAgIGVsaWYgbm90IGdsb2JhbHMoKS5nZXQoJ1NUQVRJQ19ST09UJyk6CiAgICAgICAgU1RBVElDX1JPT1QgPSAnL2FwcC9zdGF0aWNmaWxlcycKCiAgICB0cnk6CiAgICAgICAgb3MubWFrZWRpcnMoU1RBVElDX1JPT1QsIGV4aXN0X29rPVRydWUpCiAgICBleGNlcHQgRXhjZXB0aW9uOgogICAgICAgIHBhc3MKCiAgICBTVEFUSUNfVVJMID0gJy9zdGF0aWMvJwogICAgTUVESUFfVVJMID0gJy9tZWRpYS8nCiAgICBXSElURU5PSVNFX1VTRV9GSU5ERVJTID0gVHJ1ZQogICAgV0hJVEVOT0lTRV9BVVRPUkVMT0FEID0gVHJ1ZQoKICAgIGNsYXNzIERlcGxveXJpeFN1YnBhdGhNaWRkbGV3YXJlOgogICAgICAgIGRlZiBfX2luaXRfXyhzZWxmLCBnZXRfcmVzcG9uc2UpOgogICAgICAgICAgICBzZWxmLmdldF9yZXNwb25zZSA9IGdldF9yZXNwb25zZQoKICAgICAgICBkZWYgX19jYWxsX18oc2VsZiwgcmVxdWVzdCk6CiAgICAgICAgICAgIHByZWZpeCA9IChvcy5lbnZpcm9uLmdldCgnQkFTRV9QQVRIJykgb3Igb3MuZW52aXJvbi5nZXQoJ1BVQkxJQ19CQVNFX1BBVEgnKSBvciByZXF1ZXN0Lk1FVEEuZ2V0KCdIVFRQX1hfRk9SV0FSREVEX1BSRUZJWCcpIG9yICcnKS5yc3RyaXAoJy8nKQogICAgICAgICAgICBpZiBwcmVmaXg6CiAgICAgICAgICAgICAgICByZXF1ZXN0Lk1FVEFbJ1NDUklQVF9OQU1FJ10gPSBwcmVmaXgKICAgICAgICAgICAgICAgIHBfaW5mbyA9IHJlcXVlc3QucGF0aF9pbmZvCiAgICAgICAgICAgICAgICBpZiBwX2luZm8uc3RhcnRzd2l0aChwcmVmaXgpOgogICAgICAgICAgICAgICAgICAgIG5ld19wID0gcF9pbmZvW2xlbihwcmVmaXgpOl0KICAgICAgICAgICAgICAgICAgICByZXF1ZXN0LnBhdGhfaW5mbyA9IG5ld19wIGlmIG5ld19wIGVsc2UgJy8nCiAgICAgICAgICAgIHJlc3BvbnNlID0gc2VsZi5nZXRfcmVzcG9uc2UocmVxdWVzdCkKICAgICAgICAgICAgaWYgcHJlZml4IGFuZCByZXNwb25zZS5oYXNfaGVhZGVyKCdMb2NhdGlvbicpOgogICAgICAgICAgICAgICAgbG9jID0gcmVzcG9uc2VbJ0xvY2F0aW9uJ10KICAgICAgICAgICAgICAgIGlmIGxvYyBhbmQgbm90IGxvYy5zdGFydHN3aXRoKCgnaHR0cDovLycsICdodHRwczovLycsICcvLycpKToKICAgICAgICAgICAgICAgICAgICBkb3VibGVfcCA9IHByZWZpeCArIHByZWZpeAogICAgICAgICAgICAgICAgICAgIGlmIGxvYy5zdGFydHN3aXRoKGRvdWJsZV9wKToKICAgICAgICAgICAgICAgICAgICAgICAgcmVzcG9uc2VbJ0xvY2F0aW9uJ10gPSBwcmVmaXggKyBsb2NbbGVuKGRvdWJsZV9wKTpdCiAgICAgICAgICAgICAgICAgICAgZWxpZiBsb2Muc3RhcnRzd2l0aCgnLycpIGFuZCBub3QgbG9jLnN0YXJ0c3dpdGgocHJlZml4KToKICAgICAgICAgICAgICAgICAgICAgICAgcmVzcG9uc2VbJ0xvY2F0aW9uJ10gPSBwcmVmaXggKyBsb2MKICAgICAgICAgICAgcmV0dXJuIHJlc3BvbnNlCgogICAgX213X3N0ciA9IGYie19fbmFtZV9ffS5EZXBsb3lyaXhTdWJwYXRoTWlkZGxld2FyZSIKCiAgICB0cnk6CiAgICAgICAgaW1wb3J0IHdoaXRlbm9pc2UKICAgICAgICBfbWlkZGxld2FyZSA9IGdsb2JhbHMoKS5nZXQoJ01JRERMRVdBUkUnKQogICAgICAgIGlmIGlzaW5zdGFuY2UoX21pZGRsZXdhcmUsIGxpc3QpOgogICAgICAgICAgICBpZiBfbXdfc3RyIG5vdCBpbiBfbWlkZGxld2FyZToKICAgICAgICAgICAgICAgIF9taWRkbGV3YXJlLmluc2VydCgwLCBfbXdfc3RyKQogICAgICAgICAgICBpZiAnd2hpdGVub2lzZS5taWRkbGV3YXJlLldoaXRlTm9pc2VNaWRkbGV3YXJlJyBub3QgaW4gX21pZGRsZXdhcmU6CiAgICAgICAgICAgICAgICBfc2VjX2lkeCA9IC0xCiAgICAgICAgICAgICAgICBmb3IgX2ksIF9tIGluIGVudW1lcmF0ZShfbWlkZGxld2FyZSk6CiAgICAgICAgICAgICAgICAgICAgaWYgaXNpbnN0YW5jZShfbSwgc3RyKSBhbmQgJ1NlY3VyaXR5TWlkZGxld2FyZScgaW4gX206CiAgICAgICAgICAgICAgICAgICAgICAgIF9zZWNfaWR4ID0gX2kKICAgICAgICAgICAgICAgICAgICAgICAgYnJlYWsKICAgICAgICAgICAgICAgIGlmIF9zZWNfaWR4ICE9IC0xOgogICAgICAgICAgICAgICAgICAgIF9taWRkbGV3YXJlLmluc2VydChfc2VjX2lkeCArIDEsICd3aGl0ZW5vaXNlLm1pZGRsZXdhcmUuV2hpdGVOb2lzZU1pZGRsZXdhcmUnKQogICAgICAgICAgICAgICAgZWxzZToKICAgICAgICAgICAgICAgICAgICBfbWlkZGxld2FyZS5pbnNlcnQoMSwgJ3doaXRlbm9pc2UubWlkZGxld2FyZS5XaGl0ZU5vaXNlTWlkZGxld2FyZScpCiAgICAgICAgZWxpZiBpc2luc3RhbmNlKF9taWRkbGV3YXJlLCB0dXBsZSk6CiAgICAgICAgICAgIF9td19saXN0ID0gbGlzdChfbWlkZGxld2FyZSkKICAgICAgICAgICAgaWYgX213X3N0ciBub3QgaW4gX213X2xpc3Q6CiAgICAgICAgICAgICAgICBfbXdfbGlzdC5pbnNlcnQoMCwgX213X3N0cikKICAgICAgICAgICAgaWYgJ3doaXRlbm9pc2UubWlkZGxld2FyZS5XaGl0ZU5vaXNlTWlkZGxld2FyZScgbm90IGluIF9td19saXN0OgogICAgICAgICAgICAgICAgX213X2xpc3QuaW5zZXJ0KDEsICd3aGl0ZW5vaXNlLm1pZGRsZXdhcmUuV2hpdGVOb2lzZU1pZGRsZXdhcmUnKQogICAgICAgICAgICBNSURETEVXQVJFID0gdHVwbGUoX213X2xpc3QpCiAgICBleGNlcHQgRXhjZXB0aW9uOgogICAgICAgIHBhc3MKZXhjZXB0IEV4Y2VwdGlvbjoKICAgIHBhc3MKJycnCgpzZXR0aW5nc19maWxlcyA9IGdsb2IuZ2xvYignKiovc2V0dGluZ3MucHknLCByZWN1cnNpdmU9VHJ1ZSkgKyBnbG9iLmdsb2IoJ3NldHRpbmdzLnB5JykKZm9yIHNmaWxlIGluIHNldChzZXR0aW5nc19maWxlcyk6CiAgICBpZiBvcy5wYXRoLmlzZmlsZShzZmlsZSk6CiAgICAgICAgd2l0aCBvcGVuKHNmaWxlLCAnYScpIGFzIGY6CiAgICAgICAgICAgIGYud3JpdGUoJ1xuJyArIHBhdGNoX2NvZGUgKyAnXG4nKQo=\'))\"";

            return """
                    FROM python:%s-slim
                    WORKDIR /app
                    COPY . .
                    RUN --mount=type=cache,target=/root/.cache/pip %s
                    RUN pip install --no-cache-dir gunicorn uvicorn whitenoise
                    %s
                    %s
                    RUN python manage.py collectstatic --noinput || python src/manage.py collectstatic --noinput || true

                    # Security: run as non-root user
                    RUN groupadd -g 999 appuser && useradd -r -u 999 -g appuser appuser
                    RUN chown -R appuser:appuser /app
                    USER appuser

                    EXPOSE %d
                    CMD %s
                    """.formatted(version, buildCmd, envLines, settingsPatchLine, metadata.getPort(), formatStartCommand(startCmd));
        }
    }

    @Component
    public static class GoBinaryRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.GO_BINARY;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "1.22";
            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "go build -o server .";
            String startCmd = metadata.getStartCommand() != null ? metadata.getStartCommand() : "./server";

            return """
                    FROM golang:%s-alpine AS builder
                    WORKDIR /build
                    COPY . .
                    RUN --mount=type=cache,target=/root/.cache/go-build --mount=type=cache,target=/go/pkg/mod CGO_ENABLED=0 GOOS=linux %s

                    FROM alpine:3.19
                    WORKDIR /app
                    COPY --from=builder /build/server .

                    # Run as non-root user
                    RUN addgroup -S appgroup && adduser -S appuser -G appgroup
                    RUN chown -R appuser:appgroup /app
                    USER appuser

                    EXPOSE %d
                    CMD ["./server"]
                    """.formatted(version, buildCmd, metadata.getPort());
        }
    }

    @Component
    public static class RustBinaryRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.RUST_BINARY;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "1.77";

            return """
                    FROM rust:%s-slim AS builder
                    WORKDIR /build
                    COPY . .
                    RUN --mount=type=cache,target=/usr/local/cargo/registry --mount=type=cache,target=/build/target cargo build --release

                    FROM debian:bookworm-slim
                    WORKDIR /app
                    COPY --from=builder /build/target/release/app .

                    # Run as non-root
                    RUN groupadd -g 999 appuser && useradd -r -u 999 -g appuser appuser
                    RUN chown -R appuser:appuser /app
                    USER appuser

                    EXPOSE %d
                    CMD ["./app"]
                    """.formatted(version, metadata.getPort());
        }
    }

    @Component
    public static class DotNetRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.DOTNET_BINARY;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "8.0";

            return """
                    FROM mcr.microsoft.com/dotnet/sdk:%s AS builder
                    WORKDIR /build
                    COPY . .
                    RUN dotnet publish -c Release -o out

                    FROM mcr.microsoft.com/dotnet/aspnet:%s
                    WORKDIR /app
                    COPY --from=builder /build/out .

                    EXPOSE %d
                    CMD ["dotnet", "%s.dll"]
                    """.formatted(version, version, metadata.getPort(), metadata.getName());
        }
    }

    @Component
    public static class PhpRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.PHP;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "8.2";
            String startCmd = cleanStartupCommand(metadata.getStartCommand(), metadata.getFrameworkType() != null ? metadata.getFrameworkType().name() : "laravel");
            if (startCmd == null || startCmd.isEmpty()) {
                if (metadata.getFrameworkType() != null && metadata.getFrameworkType().name().toLowerCase().contains("laravel")) {
                    startCmd = "php-fpm";
                } else {
                    startCmd = "php artisan serve";
                }
            }

            return """
                    FROM php:%s-cli-alpine
                    WORKDIR /app
                    COPY --from=composer:latest /usr/bin/composer /usr/bin/composer
                    COPY . .
                    RUN composer install --no-dev --optimize-autoloader

                    EXPOSE %d
                    CMD %s
                    """.formatted(version, metadata.getPort(), formatStartCommand(startCmd));
        }
    }

    @Component
    public static class RubyOnRailsRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.RUBY_ON_RAILS;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String version = metadata.getDefaultRuntimeVersion() != null ? metadata.getDefaultRuntimeVersion() : "3.2";

            return """
                    FROM ruby:%s
                    WORKDIR /app
                    COPY Gemfile Gemfile.lock ./
                    RUN bundle install
                    COPY . .

                    EXPOSE %d
                    CMD ["puma"]
                    """.formatted(version, metadata.getPort());
        }
    }

    @Component
    public static class GenericRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.GENERIC;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            String buildCmd = metadata.getBuildCommand() != null ? metadata.getBuildCommand() : "echo 'no build'";
            String startCmd = cleanStartupCommand(metadata.getStartCommand(), "generic");
            if (startCmd == null || startCmd.isEmpty()) {
                startCmd = "ls -la";
            }

            return """
                    FROM ubuntu:22.04
                    ENV DEBIAN_FRONTEND=noninteractive
                    RUN apt-get update && apt-get install -y ca-certificates curl gnupg \
                        && mkdir -p /etc/apt/keyrings \
                        && curl -fsSL https://deb.nodesource.com/gpgkey/nodesource-repo.gpg.key | gpg --dearmor -o /etc/apt/keyrings/nodesource.gpg \
                        && echo "deb [signed-by=/etc/apt/keyrings/nodesource.gpg] https://deb.nodesource.com/node_20.x nodistro main" | tee /etc/apt/sources.list.d/nodesource.list \
                        && apt-get update && apt-get install -y \
                        openjdk-17-jdk maven \
                        nodejs \
                        python3 python3-pip \
                        && rm -rf /var/lib/apt/lists/*
                    WORKDIR /app
                    COPY . .
                    RUN %s || echo "Build step failed"
                    EXPOSE %d
                    CMD %s
                    """.formatted(buildCmd, metadata.getPort(), formatStartCommand(startCmd));
        }
    }

    @Component
    public static class DockerRuntimeStrategy implements RuntimeStrategy {
        @Override
        public boolean supports(RuntimeType runtimeType) {
            return runtimeType == RuntimeType.DOCKER;
        }

        @Override
        public String generateDockerfile(FrameworkMetadata metadata) {
            return ""; // Dockerfile already exists, do not overwrite/generate
        }
    }

    public static String cleanStartupCommand(String startCmd, String framework) {
        if (startCmd == null || startCmd.trim().isEmpty()) {
            return null;
        }
        String trimmed = startCmd.trim();
        String[] parts = trimmed.split("&&|;|\\|\\|");
        String lastPart = parts[parts.length - 1].trim();

        // Remove environment variables at the start (e.g. PORT=8000 uvicorn ...)
        String[] tokens = lastPart.split("\\s+");
        int firstNonEnvIdx = 0;
        while (firstNonEnvIdx < tokens.length && tokens[firstNonEnvIdx].contains("=")) {
            firstNonEnvIdx++;
        }
        if (firstNonEnvIdx >= tokens.length) {
            return lastPart;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = firstNonEnvIdx; i < tokens.length; i++) {
            sb.append(tokens[i]).append(" ");
        }
        String commandOnly = sb.toString().trim();

        // For Django: rewrite uvicorn ... to python -m uvicorn ...
        if (framework != null && framework.toLowerCase().contains("django")) {
            if (commandOnly.startsWith("uvicorn") && !commandOnly.startsWith("python -m uvicorn")) {
                commandOnly = "python -m " + commandOnly;
            }
        }
        return commandOnly;
    }

    private static String formatStartCommand(String startCmd) {
        if (startCmd == null || startCmd.trim().isEmpty()) {
            return "[\"npm\", \"start\"]";
        }
        startCmd = startCmd.trim();
        if (startCmd.startsWith("[") && startCmd.endsWith("]")) {
            return startCmd;
        }
        // Split by space and convert to JSON array format
        String[] parts = startCmd.split("\\s+");
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < parts.length; i++) {
            sb.append("\"").append(parts[i].replace("\"", "\\\"")).append("\"");
            if (i < parts.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
