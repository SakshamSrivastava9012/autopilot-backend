package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DotNetFrameworkAdapters {

    public static class ASPNetAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "aspnet".equalsIgnoreCase(frameworkName) || "asp.net".equalsIgnoreCase(frameworkName);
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
            List<File> files = findFilesWithExtension(repoDir, ".cs");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p = Pattern.compile("UsePathBase\\s*\\(\\s*['\"]([^'\"]+)['\"]\\s*\\)");
                Matcher m = p.matcher(content);
                if (m.find()) return m.group(1).trim();
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "wwwroot";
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
            return List.of("/health");
        }
    }
}
