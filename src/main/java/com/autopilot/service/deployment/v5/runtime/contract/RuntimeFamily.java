package com.autopilot.service.deployment.v5.runtime.contract;

public enum RuntimeFamily {
    JAVA,
    PYTHON,
    NODE,
    DOTNET,
    GO,
    RUST,
    PHP,
    NGINX,
    APACHE,
    GENERIC;

    public static RuntimeFamily fromString(String val) {
        if (val == null) return GENERIC;
        String v = val.toUpperCase().trim();
        if (v.contains("NGINX")) return NGINX;
        if (v.contains("NODE") || v.contains("JAVASCRIPT") || v.contains("VITE") || v.contains("NEXT")) return NODE;
        if (v.contains("PYTHON") || v.contains("DJANGO") || v.contains("FASTAPI") || v.contains("FLASK") || v.contains("GUNICORN") || v.contains("UVICORN")) return PYTHON;
        if (v.contains("JAVA") || v.contains("JVM") || v.contains("SPRING")) return JAVA;
        if (v.contains("DOTNET") || v.contains("ASP")) return DOTNET;
        if (v.contains("GO")) return GO;
        if (v.contains("RUST")) return RUST;
        if (v.contains("PHP")) return PHP;
        if (v.contains("APACHE")) return APACHE;
        return GENERIC;
    }
}
