package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PythonFrameworkAdapters {

    public static class DjangoAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "django".equalsIgnoreCase(frameworkName);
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
            List<File> files = findFilesWithName(repoDir, "settings.py");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p1 = Pattern.compile("FORCE_SCRIPT_NAME\\s*=\\s*['\"]([^'\"]+)['\"]");
                Matcher m1 = p1.matcher(content);
                if (m1.find()) return m1.group(1).trim();

                Pattern p2 = Pattern.compile("SCRIPT_NAME\\s*=\\s*['\"]([^'\"]+)['\"]");
                Matcher m2 = p2.matcher(content);
                if (m2.find()) return m2.group(1).trim();
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "static";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/swagger/";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/admin");
        }
    }

    public static class FastAPIAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "fastapi".equalsIgnoreCase(frameworkName);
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
            List<File> files = findFilesWithExtension(repoDir, ".py");
            for (File f : files) {
                String content = readFileSafe(f);
                Pattern p = Pattern.compile("root_path\\s*=\\s*['\"]([^'\"]+)['\"]");
                Matcher m = p.matcher(content);
                if (m.find()) return m.group(1).trim();
            }
            return "";
        }

        @Override
        public String discoverStaticDirectory(File repoDir) {
            return "static";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/docs";
        }

        @Override
        public List<String> discoverWebsocketRoutes(File repoDir) {
            return List.of("/ws");
        }

        @Override
        public List<String> discoverManagementEndpoints(File repoDir) {
            return List.of("/docs", "/redoc");
        }
    }

    public static class FlaskAdapter extends AbstractFrameworkAdapter {
        @Override
        public boolean supports(String frameworkName) {
            return "flask".equalsIgnoreCase(frameworkName);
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
            return "static";
        }

        @Override
        public String discoverSwaggerOpenApiEndpoint(File repoDir) {
            return "/apidocs";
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
