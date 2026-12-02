package com.autopilot.service.deployment.v5.runtime.contract;

public enum Framework {
    DJANGO,
    SPRING_BOOT,
    FASTAPI,
    FLASK,
    REACT_VITE,
    VUE,
    ANGULAR,
    NEXTJS,
    EXPRESS,
    LARAVEL,
    RAILS,
    PHOENIX,
    GO,
    RUST,
    DOTNET,
    STATIC_HTML,
    GENERIC;

    public static Framework fromString(String val) {
        if (val == null || val.trim().isEmpty()) {
            return GENERIC;
        }

        validateFrameworkString(val);

        String v = val.toLowerCase().trim().replace("-", "_");
        for (Framework fw : values()) {
            if (fw.name().toLowerCase().equals(v)) {
                return fw;
            }
        }
        // Special mappings
        if (v.contains("django")) return DJANGO;
        if (v.contains("fastapi")) return FASTAPI;
        if (v.contains("flask")) return FLASK;
        if (v.contains("springboot") || v.contains("spring_boot") || v.contains("spring")) return SPRING_BOOT;
        if (v.contains("react")) return REACT_VITE;
        if (v.contains("vue")) return VUE;
        if (v.contains("angular")) return ANGULAR;
        if (v.contains("next")) return NEXTJS;
        if (v.contains("express")) return EXPRESS;
        if (v.contains("laravel")) return LARAVEL;
        if (v.contains("rails")) return RAILS;
        if (v.contains("phoenix")) return PHOENIX;
        if (v.contains("go")) return GO;
        if (v.contains("rust")) return RUST;
        if (v.contains("dotnet") || v.contains("aspnet")) return DOTNET;
        if (v.contains("static") || v.contains("html")) return STATIC_HTML;
        return GENERIC;
    }

    public static void validateFrameworkString(String framework) {
        if (framework == null || framework.trim().isEmpty()) {
            throw new RuntimeContextViolationException("Framework cannot be null or empty");
        }
        String fwLower = framework.toLowerCase().trim();
        if (fwLower.startsWith("autopilot-")) {
            throw new RuntimeContextViolationException("Framework cannot be or contain container name: " + framework);
        }
        if (fwLower.matches(".*[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}.*")) {
            throw new RuntimeContextViolationException("Framework cannot contain a UUID/deployment ID/service ID: " + framework);
        }
        if (fwLower.matches(".*[0-9a-f]{8}-[0-9a-f]{4}.*")) {
            throw new RuntimeContextViolationException("Framework cannot contain a deployment/service identifier: " + framework);
        }
        if (fwLower.matches("^[0-9a-f]{12,64}$")) {
            throw new RuntimeContextViolationException("Framework cannot be a container ID: " + framework);
        }
        boolean isAllowedDb = fwLower.equals("mongodb") || fwLower.equals("mariadb") || fwLower.equals("cockroachdb") || fwLower.equals("dynamodb") || fwLower.equals("db2");
        if (fwLower.contains("container") || fwLower.contains("service") || (fwLower.contains("db") && !isAllowedDb)
                || fwLower.contains("image") || fwLower.contains("deployment") || fwLower.contains("generated")) {
            throw new RuntimeContextViolationException("Framework cannot contain container, service, db, image, deployment, or generated keywords: " + framework);
        }
        if (fwLower.contains("/") || fwLower.contains(":")) {
            throw new RuntimeContextViolationException("Framework cannot be an image name: " + framework);
        }
    }
}
