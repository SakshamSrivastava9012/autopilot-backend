package com.autopilot.service.deployment.v6.proxy;

import com.autopilot.dto.RouteDescriptor;
import com.autopilot.service.infrastructure.CanonicalProxyPath;
import java.util.List;

public class NginxConfigGenerator {

    public String generate(RouteRegistry registry) {
        StringBuilder config = new StringBuilder();

        config.append("server {\n");
        config.append("    listen 80;\n");
        config.append("    server_name _;\n\n");
        config.append("    client_max_body_size 100M;\n");
        config.append("    gzip on;\n");
        config.append("    gzip_types text/plain text/css application/json application/javascript text/xml application/xml;\n");
        config.append("    proxy_buffering on;\n");
        config.append("    proxy_buffer_size 128k;\n");
        config.append("    proxy_buffers 4 256k;\n");
        config.append("    proxy_busy_buffers_size 256k;\n\n");

        config.append("    location /health {\n");
        config.append("        return 200 'ok';\n");
        config.append("        add_header Content-Type text/plain;\n");
        config.append("    }\n\n");

        for (RouteDescriptor route : registry.getAllRoutes()) {
            generateRouteLocationBlock(config, route);
        }

        config.append("    location / {\n");
        config.append("        return 404;\n");
        config.append("    }\n");
        config.append("}\n");

        return config.toString();
    }

    private void generateRouteLocationBlock(StringBuilder config, RouteDescriptor route) {
        String path = CanonicalProxyPath.normalize(route.getPath());

        int port = route.getInternalPort();
        boolean strip = route.isStripPrefix();

        config.append("    location ").append(path).append("/ {\n");
        if (strip) {
            config.append("        proxy_pass http://127.0.0.1:").append(port).append("/;\n");
        } else {
            config.append("        proxy_pass http://127.0.0.1:").append(port).append(";\n");
        }

        appendProxyHeaders(config, path, strip);
        config.append("    }\n\n");
    }

    private void appendProxyHeaders(StringBuilder sb, String xForwardedPrefix, boolean stripPrefix) {
        sb.append("        proxy_http_version 1.1;\n");
        sb.append("        proxy_set_header Host $host;\n");
        sb.append("        proxy_set_header X-Real-IP $remote_addr;\n");
        sb.append("        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;\n");
        sb.append("        proxy_set_header X-Forwarded-Proto $scheme;\n");
        sb.append("        proxy_set_header X-Forwarded-Host $host;\n");
        sb.append("        proxy_set_header X-Forwarded-Port $server_port;\n");
        if (xForwardedPrefix != null && !xForwardedPrefix.equals("/") && !xForwardedPrefix.isBlank()) {
            sb.append("        proxy_set_header X-Forwarded-Prefix ").append(xForwardedPrefix).append(";\n");
            sb.append("        proxy_set_header Forwarded \"for=$remote_addr;proto=$scheme;host=$host;by=$server_addr\";\n");
            // proxy_redirect is only needed when stripPrefix=true (backend doesn't know the subpath).
            // When stripPrefix=false, the backend sees the full prefixed path and generates correct
            // redirects — proxy_redirect would mangle them by doubling the prefix.
            if (stripPrefix) {
                sb.append("        proxy_redirect / ").append(xForwardedPrefix).append("/;\n");
                sb.append("        proxy_redirect http://$host/ http://$host").append(xForwardedPrefix).append("/;\n");
                sb.append("        proxy_redirect https://$host/ https://$host").append(xForwardedPrefix).append("/;\n");
            }
        }
        sb.append("        proxy_set_header Upgrade $http_upgrade;\n");
        sb.append("        proxy_set_header Connection \"upgrade\";\n");
    }

    public void verifyConfig(RouteRegistry registry, String nginxConfig) {
        if (registry == null || nginxConfig == null) {
            throw new IllegalArgumentException("Registry or Nginx config is null");
        }

        // Log the generated nginx config for deployment auditing
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.println("🔍 Generated nginx.conf (V6 RouteRegistry) for deployment verification:");
        System.out.println("══════════════════════════════════════════════════════");
        System.out.println(nginxConfig);
        System.out.println("══════════════════════════════════════════════════════\n");

        for (RouteDescriptor route : registry.getAllRoutes()) {
            String path = CanonicalProxyPath.normalize(route.getPath());

            String expectedLocation = "location " + path + "/";
            if (!nginxConfig.contains(expectedLocation)) {
                throw new IllegalStateException("Verification failed: Nginx configuration is missing location block for route " + path);
            }

            int count = countOccurrences(nginxConfig, expectedLocation);
            if (count != 1) {
                throw new IllegalStateException("Verification failed: Route " + path + " must produce exactly one location block in the configuration, but found: " + count);
            }

            // Validate every proxy_pass target is canonical
            CanonicalProxyPath.validateCanonical(path);
        }
    }

    private int countOccurrences(String text, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}
