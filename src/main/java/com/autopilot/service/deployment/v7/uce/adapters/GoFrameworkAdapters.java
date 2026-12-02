package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;

public class GoFrameworkAdapters {

    public static class GinAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "gin".equalsIgnoreCase(frameworkName);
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
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/metrics");
        }
    }

    public static class FiberAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "fiber".equalsIgnoreCase(frameworkName);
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
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/metrics");
        }
    }

    public static class EchoAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "echo".equalsIgnoreCase(frameworkName);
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
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/metrics");
        }
    }

    public static class ChiAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "chi".equalsIgnoreCase(frameworkName);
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
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/index.html";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/metrics");
        }
    }
}
