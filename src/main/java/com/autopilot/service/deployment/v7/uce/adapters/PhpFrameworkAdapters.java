package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhpFrameworkAdapters {

    public static class LaravelAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "laravel".equalsIgnoreCase(frameworkName);
        }

        @Override
        public String discoverHealthEndpoint(File repoDir) {
            return "/up";
        }

        @Override
        public String discoverApiPrefix(File repoDir) {
            return "/api";
        }

        @Override
        public String discoverApplicationRoot(File repoDir) {
            return "/";
        }

        @Override
        public String discoverContextPath(File repoDir) {
            List<File> files = findFilesWithName(repoDir, ".env");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p = Pattern.compile("APP_URL\\s*=\\s*([^\\s]+)");
                Matcher m = p.matcher(content);
                if (m.find()) return m.group(1).trim();
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/api/documentation";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/broadcasting/auth");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/telescope");
        }
    }

    public static class SymfonyAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "symfony".equalsIgnoreCase(frameworkName);
        }

        @Override
        public String discoverHealthEndpoint(File repoDir) {
            return "/health";
        }

        @Override
        public String discoverApiPrefix(File repoDir) {
            return "/api";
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
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/api/doc";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/_profiler");
        }
    }
}
