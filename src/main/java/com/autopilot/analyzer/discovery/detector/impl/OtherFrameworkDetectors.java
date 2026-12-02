package com.autopilot.analyzer.discovery.detector.impl;

import com.autopilot.analyzer.discovery.detector.DiscoveryUtils;
import com.autopilot.analyzer.discovery.detector.UniversalFrameworkDetector;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

@Component
class GoDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "GO"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasAnyFile(directory, "go.mod", "main.go");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("go")
                .language("go")
                .runtime("1.21")
                .role("api")
                .confidence(95)
                .buildCommand("go build -o server .")
                .startCommand("./server")
                .containerPort(8080)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "GoDetector"))
                .build());
    }
}

@Component
class RustDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "RUST"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasFile(directory, "Cargo.toml");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("rust")
                .language("rust")
                .runtime("latest")
                .role("api")
                .confidence(95)
                .buildCommand("cargo build --release")
                .startCommand("./target/release/server")
                .containerPort(8080)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "RustDetector"))
                .build());
    }
}

@Component
class LaravelDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "LARAVEL"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasFile(directory, "artisan")
                || DiscoveryUtils.fileContains(directory, "composer.json", "laravel/framework");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("laravel")
                .language("php")
                .runtime("8.2")
                .role("api")
                .confidence(99)
                .buildCommand("composer install --no-dev --optimize-autoloader")
                .startCommand("php artisan serve --host=0.0.0.0 --port=8000")
                .containerPort(8000)
                .healthCheckPath("/api/health")
                .metadata(Map.of("detector", "LaravelDetector"))
                .build());
    }
}

@Component
class RailsDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "RAILS"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "Gemfile", "rails")
                || DiscoveryUtils.hasFile(directory, "config/environment.rb");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("rails")
                .language("ruby")
                .runtime("3.2")
                .role("api")
                .confidence(98)
                .buildCommand("bundle install")
                .startCommand("rails server -b 0.0.0.0 -p 3000")
                .containerPort(3000)
                .healthCheckPath("/up")
                .metadata(Map.of("detector", "RailsDetector"))
                .build());
    }
}
