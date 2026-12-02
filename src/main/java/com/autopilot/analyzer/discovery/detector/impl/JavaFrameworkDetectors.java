package com.autopilot.analyzer.discovery.detector.impl;

import com.autopilot.analyzer.discovery.detector.DiscoveryUtils;
import com.autopilot.analyzer.discovery.detector.UniversalFrameworkDetector;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

@Component
class SpringBootDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "SPRING_BOOT"; }

    private boolean isParentPom(Path directory) {
        Path pomFile = directory.resolve("pom.xml");
        if (java.nio.file.Files.isRegularFile(pomFile)) {
            try {
                String content = java.nio.file.Files.readString(pomFile).replaceAll("\\s+", "");
                return content.contains("<packaging>pom</packaging>");
            } catch (Exception ignored) {}
        }
        return false;
    }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        if (DiscoveryUtils.hasAnyFile(directory, "pom.xml", "build.gradle", "build.gradle.kts")) {
            if (isParentPom(directory)) {
                return false;
            }
            return true;
        }
        return false;
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        int confidence = 95;
        if (DiscoveryUtils.fileContains(directory, "pom.xml", "spring-boot-starter-web") ||
            DiscoveryUtils.fileContains(directory, "build.gradle", "spring-boot-starter-web")) {
            confidence = 100;
        }

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("spring_boot")
                .language("java")
                .runtime("21")
                .role("service")
                .confidence(confidence)
                .buildCommand("./mvnw clean package -DskipTests || ./gradlew build -x test")
                .startCommand("java -jar target/*.jar || java -jar build/libs/*.jar")
                .containerPort(8080)
                .healthCheckPath("/actuator/health")
                .metadata(Map.of("buildTool", DiscoveryUtils.hasFile(directory, "pom.xml") ? "maven" : "gradle"))
                .build());
    }
}

@Component
class QuarkusDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "QUARKUS"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "pom.xml", "quarkus")
                || DiscoveryUtils.fileContains(directory, "build.gradle", "quarkus");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("quarkus")
                .language("java")
                .runtime("21")
                .role("service")
                .confidence(95)
                .buildCommand("./mvnw package || ./gradlew build")
                .startCommand("java -jar target/quarkus-app/quarkus-run.jar")
                .containerPort(8080)
                .healthCheckPath("/q/health")
                .metadata(Map.of("detector", "QuarkusDetector"))
                .build());
    }
}

@Component
class MicronautDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "MICRONAUT"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "pom.xml", "micronaut")
                || DiscoveryUtils.fileContains(directory, "build.gradle", "micronaut");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("micronaut")
                .language("java")
                .runtime("21")
                .role("service")
                .confidence(95)
                .buildCommand("./mvnw package || ./gradlew build")
                .startCommand("java -jar target/*.jar")
                .containerPort(8080)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "MicronautDetector"))
                .build());
    }
}

@Component
class KtorDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "KTOR"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "build.gradle", "ktor")
                || DiscoveryUtils.fileContains(directory, "build.gradle.kts", "ktor");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("ktor")
                .language("kotlin")
                .runtime("21")
                .role("service")
                .confidence(95)
                .buildCommand("./gradlew build")
                .startCommand("java -jar build/libs/*.jar")
                .containerPort(8080)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "KtorDetector"))
                .build());
    }
}
