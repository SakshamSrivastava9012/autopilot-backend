package com.autopilot.service.deployment.v5.runtime.contract;

public enum RuntimeEngine {
    JVM,
    CPYTHON,
    NODEJS,
    DOTNET_CLR,
    NATIVE,
    PHP_FPM,
    NGINX,
    APACHE_HTTPD,
    GENERIC;

    public static RuntimeEngine fromString(String val) {
        if (val == null) return GENERIC;
        String v = val.toUpperCase().trim();
        if (v.contains("NGINX")) return NGINX;
        if (v.contains("PYTHON") || v.contains("GUNICORN") || v.contains("UVICORN") || v.contains("MANAGE.PY")) return CPYTHON;
        if (v.contains("NODE") || v.contains("NPM") || v.contains("NPX") || v.contains("SERVE")) return NODEJS;
        if (v.contains("JAVA") || v.contains("JAR")) return JVM;
        if (v.contains("DOTNET") || v.contains("CLR")) return DOTNET_CLR;
        if (v.contains("PHP")) return PHP_FPM;
        if (v.contains("APACHE") || v.contains("HTTPD")) return APACHE_HTTPD;
        if (v.contains("GO") || v.contains("RUST") || v.contains("BINARY")) return NATIVE;
        return GENERIC;
    }
}
