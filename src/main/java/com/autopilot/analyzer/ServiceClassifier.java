package com.autopilot.analyzer;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.dto.ServiceRole;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class ServiceClassifier {

    private static final Set<String> FRONTEND_FRAMEWORKS = Set.of(
            "react", "next", "nextjs", "vue", "nuxt", "nuxtjs",
            "angular", "svelte", "sveltekit", "gatsby", "astro",
            "vite", "remix", "solid", "preact", "html", "static"
    );

    private static final Set<String> BACKEND_FRAMEWORKS = Set.of(
            "spring", "springboot", "spring-boot", "express", "nestjs", "nest",
            "django", "flask", "fastapi", "gin", "fiber", "echo",
            "rails", "laravel", "actix", "rocket", "koa", "hapi",
            "quarkus", "micronaut", "ktor"
    );

    public ServiceRole classifyServiceRole(ServiceConfig s) {
        if (s == null) {
            return ServiceRole.UNKNOWN;
        }

        String fw = s.getFramework() != null ? s.getFramework().toLowerCase().replaceAll("[\\s._-]+", "") : "";
        String rt = s.getRuntime() != null ? s.getRuntime().toUpperCase() : "";

        // 1. Framework & Runtime Classification
        if ("SSR".equals(rt) || fw.contains("next") || fw.contains("nuxt") || fw.contains("sveltekit") || fw.contains("remix") || fw.contains("ssr")) {
            return ServiceRole.SSR;
        }
        if (fw.contains("react") || fw.contains("vue") || fw.contains("angular") || fw.contains("preact") || fw.contains("spa")) {
            return ServiceRole.SPA;
        }
        if (fw.contains("html") || fw.contains("static")) {
            return ServiceRole.STATIC_SITE;
        }
        // Django SSR detection: Django with templates/HTML rendering is SSR, not API
        if (fw.contains("django")) {
            if (s.getPath() != null && !s.getPath().isBlank()) {
                var capability = com.autopilot.service.deployment.v5.runtime.python.DjangoCapabilityDetector
                        .detectCapability(java.nio.file.Path.of(s.getPath()), null);
                if (capability == com.autopilot.service.deployment.v5.runtime.python.DjangoCapabilityDetector.DjangoCapability.DJANGO_REST_API) {
                    return ServiceRole.API;
                }
                return ServiceRole.SSR; // SERVER_RENDERED, HYBRID, HTMX, REACT_VUE all serve HTML
            }
            return ServiceRole.SSR; // Default Django to SSR (safer for monolithic apps)
        }
        if (BACKEND_FRAMEWORKS.stream().anyMatch(fw::contains)) {
            return ServiceRole.API;
        }

        // 2. Name & Display Name Inspection (Ignore raw UUID serviceId hex strings)
        String name = s.getDisplayName() != null ? s.getDisplayName().toLowerCase() : "";
        if (name.isBlank() && s.getName() != null) {
            name = s.getName().toLowerCase();
        }
        if (name.isBlank() && s.getServiceId() != null && !s.getServiceId().matches("^[0-9a-fA-F-]{32,36}$")) {
            name = s.getServiceId().toLowerCase();
        }

        if (name.contains("graphql")) {
            return ServiceRole.GRAPHQL;
        }
        if (name.contains("websocket") || name.contains("socket")) {
            return ServiceRole.WEBSOCKET;
        }
        if (name.contains("cron")) {
            return ServiceRole.CRON;
        }
        if (name.contains("worker") || name.contains("job")) {
            return ServiceRole.WORKER;
        }
        if (name.contains("redis") || name.contains("memcached")) {
            return ServiceRole.CACHE;
        }
        if (name.contains("mysql") || name.contains("postgres") || name.contains("mongo") || name.matches(".*\\b(db|database)\\b.*")) {
            return ServiceRole.DATABASE;
        }
        if (name.contains("kafka") || name.contains("rabbitmq")) {
            return ServiceRole.MESSAGE_BROKER;
        }
        if (name.contains("s3") || name.contains("minio")) {
            return ServiceRole.OBJECT_STORAGE;
        }
        if (name.contains("proxy") || name.contains("nginx")) {
            return ServiceRole.PROXY;
        }

        if (name.contains("api") || name.contains("backend") || name.contains("server") || name.contains("service")) {
            return ServiceRole.API;
        }

        return ServiceRole.API; // Default deployable services to API role so they receive HTTP routes
    }

    public String classifyRole(ServiceConfig s) {
        if (s.getFramework() == null) {
            return "worker";
        }
        String fw = s.getFramework().toLowerCase().replaceAll("[\\s._-]+", "");

        if (FRONTEND_FRAMEWORKS.stream().anyMatch(fw::contains)) {
            return "frontend";
        }

        String name = s.getServiceId().toLowerCase();
        if (name.contains("worker") || name.contains("job") || name.contains("cron")) {
            return "worker";
        }

        if (BACKEND_FRAMEWORKS.stream().anyMatch(fw::contains)) {
            return "api";
        }

        return "service";
    }
}
