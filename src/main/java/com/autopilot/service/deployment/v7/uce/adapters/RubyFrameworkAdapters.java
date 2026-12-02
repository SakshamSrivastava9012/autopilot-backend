package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;

public class RubyFrameworkAdapters {

    public static class RailsAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "rails".equalsIgnoreCase(frameworkName) || "ruby-on-rails".equalsIgnoreCase(frameworkName);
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
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "public";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/api-docs";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/cable");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/rails/info");
        }
    }

    public static class PhoenixAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "phoenix".equalsIgnoreCase(frameworkName);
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
            return "priv/static";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/socket");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/dashboard");
        }
    }
}
