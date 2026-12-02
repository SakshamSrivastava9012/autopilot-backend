package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JavaFrameworkAdapters {

    public static class SpringBootAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "spring-boot".equalsIgnoreCase(frameworkName) || "springboot".equalsIgnoreCase(frameworkName);
        }

        @Override
        public String discoverHealthEndpoint(File repoDir) {
            return "/actuator/health";
        }

        @Override
        public String discoverApiPrefix(File repoDir) {
            return "";
        }

        @Override
        public String discoverApplicationRoot(File repoDir) {
            return "/";
        }

        @Override
        public String discoverContextPath(File repoDir) {
            List<File> files = findFilesWithName(repoDir, "application.properties");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p = Pattern.compile("server\\.servlet\\.context-path\\s*=\\s*([^\\s]+)");
                Matcher m = p.matcher(content);
                if (m.find()) {
                    return m.group(1).trim();
                }
            }
            List<File> ymlFiles = findFilesWithName(repoDir, "application.yml");
            for (File f : ymlFiles) {
                String content = readFileSafe(f);
                if (content.contains("context-path:")) {
                    Pattern p = Pattern.compile("context-path:\\s*([^\\s]+)");
                    Matcher m = p.matcher(content);
                    if (m.find()) return m.group(1).trim();
                }
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "src/main/resources/static";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger-ui/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws", "/websocket");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/actuator", "/actuator/info", "/actuator/metrics");
        }
    }

    public static class MicronautAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "micronaut".equalsIgnoreCase(frameworkName);
        }

        @Override
        public String discoverHealthEndpoint(File repoDir) {
            return "/health";
        }

        @Override
        public String discoverApiPrefix(File repoDir) {
            return "";
        }

        @Override
        public String discoverApplicationRoot(File repoDir) {
            return "/";
        }

        @Override
        public String discoverContextPath(File repoDir) {
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "src/main/resources/public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/views/swagger-ui/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/health", "/metrics");
        }
    }

    public static class QuarkusAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "quarkus".equalsIgnoreCase(frameworkName);
        }

        @Override
        public String discoverHealthEndpoint(File repoDir) {
            return "/q/health";
        }

        @Override
        public String discoverApiPrefix(File repoDir) {
            return "";
        }

        @Override
        public String discoverApplicationRoot(File repoDir) {
            return "/";
        }

        @Override
        public String discoverContextPath(File repoDir) {
            List<File> files = findFilesWithName(repoDir, "application.properties");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p = Pattern.compile("quarkus\\.http\\.root-path\\s*=\\s*([^\\s]+)");
                Matcher m = p.matcher(content);
                if (m.find()) return m.group(1).trim();
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "src/main/resources/meta-inf/resources";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/q/swagger-ui";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/q/metrics", "/q/health");
        }
    }
}
