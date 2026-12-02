package com.autopilot.service.deployment.v6.proxy;

public class Stage8Verification {
    private final NginxConfigGenerator nginxConfigGenerator;

    public Stage8Verification(NginxConfigGenerator nginxConfigGenerator) {
        this.nginxConfigGenerator = nginxConfigGenerator;
    }

    public void verify(RouteRegistry registry, String nginxConfig) {
        System.out.println("🔍 Stage 8 Verification — Auditing generated locations against RouteRegistry...");
        nginxConfigGenerator.verifyConfig(registry, nginxConfig);
        System.out.println("✅ Stage 8 Verification — Audit PASSED: Nginx config has exactly one matching location block for every registered route.");
    }
}
