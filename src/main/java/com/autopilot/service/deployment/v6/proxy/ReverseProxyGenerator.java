package com.autopilot.service.deployment.v6.proxy;

public class ReverseProxyGenerator {
    private final NginxConfigGenerator nginxConfigGenerator;

    public ReverseProxyGenerator(NginxConfigGenerator nginxConfigGenerator) {
        this.nginxConfigGenerator = nginxConfigGenerator;
    }

    public String generateConfig(RouteRegistry registry) {
        String config = nginxConfigGenerator.generate(registry);
        nginxConfigGenerator.verifyConfig(registry, config);
        return config;
    }
}
