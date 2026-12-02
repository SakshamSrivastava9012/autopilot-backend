package com.autopilot.analyzer.discovery.detector.impl;

import com.autopilot.analyzer.discovery.detector.DiscoveryUtils;
import com.autopilot.analyzer.discovery.detector.UniversalFrameworkDetector;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

@Component
class NextJSDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "NEXT_JS"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasAnyFile(directory, "next.config.js", "next.config.ts", "next.config.mjs")
                || DiscoveryUtils.packageJsonHasDependency(directory, "next");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("next")
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(99)
                .buildCommand("npm run build")
                .startCommand("npm run start || npx next start")
                .containerPort(3000)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "NextJSDetector"))
                .build());
    }
}

@Component
class NuxtDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "NUXT"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasAnyFile(directory, "nuxt.config.js", "nuxt.config.ts")
                || DiscoveryUtils.packageJsonHasDependency(directory, "nuxt");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("nuxt")
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(99)
                .buildCommand("npm run build")
                .startCommand("node .output/server/index.mjs")
                .containerPort(3000)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "NuxtDetector"))
                .build());
    }
}

@Component
class NestJSDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "NEST_JS"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasFile(directory, "nest-cli.json")
                || DiscoveryUtils.packageJsonHasDependency(directory, "@nestjs/core");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("nestjs")
                .language("typescript")
                .runtime("20")
                .role("api")
                .confidence(98)
                .buildCommand("npm run build")
                .startCommand("node dist/main.js")
                .containerPort(3000)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "NestJSDetector"))
                .build());
    }
}

@Component
class ExpressDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "EXPRESS"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.packageJsonHasDependency(directory, "express")
                && !DiscoveryUtils.packageJsonHasDependency(directory, "@nestjs/core");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("express")
                .language("javascript")
                .runtime("20")
                .role("api")
                .confidence(90)
                .buildCommand("npm install")
                .startCommand("node index.js || node server.js || npm start")
                .containerPort(3000)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "ExpressDetector"))
                .build());
    }
}

@Component
class ReactDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "REACT"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.packageJsonHasDependency(directory, "react")
                && !DiscoveryUtils.packageJsonHasDependency(directory, "next");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        boolean isVite = DiscoveryUtils.hasFile(directory, "vite.config.js")
                || DiscoveryUtils.hasFile(directory, "vite.config.ts")
                || DiscoveryUtils.packageJsonHasDependency(directory, "vite");

        String framework = isVite ? "react_vite" : "react";
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework(framework)
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(90)
                .buildCommand("npm run build")
                .startCommand("npx serve -s dist || npx serve -s build")
                .containerPort(80)
                .healthCheckPath("/")
                .metadata(Map.of("isVite", String.valueOf(isVite)))
                .build());
    }
}

@Component
class VueDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "VUE"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.packageJsonHasDependency(directory, "vue")
                && !DiscoveryUtils.packageJsonHasDependency(directory, "nuxt");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("vue")
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(90)
                .buildCommand("npm run build")
                .startCommand("npx serve -s dist")
                .containerPort(80)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "VueDetector"))
                .build());
    }
}

@Component
class AngularDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "ANGULAR"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasFile(directory, "angular.json")
                || DiscoveryUtils.packageJsonHasDependency(directory, "@angular/core");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("angular")
                .language("typescript")
                .runtime("20")
                .role("frontend")
                .confidence(98)
                .buildCommand("npm run build")
                .startCommand("npx serve -s dist")
                .containerPort(80)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "AngularDetector"))
                .build());
    }
}

@Component
class SvelteDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "SVELTE"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasFile(directory, "svelte.config.js")
                || DiscoveryUtils.packageJsonHasDependency(directory, "svelte")
                || DiscoveryUtils.packageJsonHasDependency(directory, "@sveltejs/kit");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("svelte")
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(95)
                .buildCommand("npm run build")
                .startCommand("node build")
                .containerPort(3000)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "SvelteDetector"))
                .build());
    }
}

@Component
class AstroDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "ASTRO"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.hasAnyFile(directory, "astro.config.mjs", "astro.config.ts")
                || DiscoveryUtils.packageJsonHasDependency(directory, "astro");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("astro")
                .language("javascript")
                .runtime("20")
                .role("frontend")
                .confidence(98)
                .buildCommand("npm run build")
                .startCommand("npx serve -s dist")
                .containerPort(80)
                .healthCheckPath("/")
                .metadata(Map.of("detector", "AstroDetector"))
                .build());
    }
}
