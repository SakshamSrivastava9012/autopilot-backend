package com.autopilot.service.deployment.v7.uce;

import com.autopilot.service.deployment.v7.uce.model.BackendContract;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UniversalBackendContractDiscoveryEngine {

    private final UniversalEndpointDiscoveryEngine endpointDiscoveryEngine;

    public UniversalBackendContractDiscoveryEngine(UniversalEndpointDiscoveryEngine endpointDiscoveryEngine) {
        this.endpointDiscoveryEngine = endpointDiscoveryEngine;
    }

    public BackendContract discover(File repoDir, String framework, int port) {
        BackendContract.Builder builder = BackendContract.builder()
                .framework(framework)
                .port(port > 0 ? port : 8080);

        List<com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint> discovered =
                endpointDiscoveryEngine.discoverEndpoints(repoDir, framework);
        builder.discoveredEndpoints(discovered);

        List<File> allFiles = scanFiles(repoDir);

        switch (framework.toLowerCase()) {
            case "django":
                discoverDjango(allFiles, builder);
                break;
            case "fastapi":
                discoverFastApi(allFiles, builder);
                break;
            case "flask":
                discoverFlask(allFiles, builder);
                break;
            case "spring-boot":
                discoverSpringBoot(allFiles, builder);
                break;
            case "express":
                discoverExpress(allFiles, builder);
                break;
            case "nestjs":
                discoverNestJs(allFiles, builder);
                break;
            case "go-gin":
            case "go-fiber":
            case "go-echo":
            case "go-chi":
            case "go-mux":
                discoverGo(allFiles, builder);
                break;
            case "rust-axum":
            case "rust-actix":
            case "rust-rocket":
            case "rust-warp":
                discoverRust(allFiles, builder);
                break;
            case "aspnet":
            case "dotnet":
                discoverAspNet(allFiles, builder);
                break;
            case "laravel":
                discoverLaravel(allFiles, builder);
                break;
            case "rails":
                discoverRails(allFiles, builder);
                break;
            case "phoenix":
                discoverPhoenix(allFiles, builder);
                break;
            default:
                // Generic fallback
                builder.apiBasePath("/api")
                       .healthEndpoints(List.of("/health"))
                       .authenticationEndpoints(List.of("/api/auth/login"));
                break;
        }

        // Host verification requirements mapping
        discoverHostRequirements(allFiles, framework, builder);

        // Merge discovered endpoint details
        if (discovered != null && !discovered.isEmpty()) {
            List<String> healths = new ArrayList<>();
            List<String> auths = new ArrayList<>();
            List<String> openapis = new ArrayList<>();
            for (com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint ep : discovered) {
                if (ep.getHealthEndpoint() != null) {
                    healths.add(ep.getHealthEndpoint());
                }
                if (ep.isAuthenticationRequired()) {
                    auths.add(ep.getPath());
                }
                if (ep.getOpenApiLocation() != null) {
                    openapis.add(ep.getOpenApiLocation());
                }
            }
            if (!healths.isEmpty()) {
                builder.healthEndpoints(healths);
            }
            if (!auths.isEmpty()) {
                builder.authenticationEndpoints(auths);
            }
            if (!openapis.isEmpty()) {
                builder.openApiEndpoints(openapis);
            }
        }

        // Fallbacks for endpoints if none discovered
        BackendContract contract = builder.build();
        if (contract.getHealthEndpoints().isEmpty()) {
            builder.healthEndpoints(List.of("/health", "/"));
        }
        if (contract.getApiBasePath() == null) {
            builder.apiBasePath("");
        }

        return builder.build();
    }

    private List<File> scanFiles(File dir) {
        if (dir == null || !dir.exists()) return List.of();
        try {
            return Files.walk(dir.toPath())
                    .filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return List.of();
        }
    }

    private String readFile(File file) {
        try {
            return Files.readString(file.toPath());
        } catch (Exception e) {
            return "";
        }
    }

    // 1. Django Discovery
    private void discoverDjango(List<File> files, BackendContract.Builder builder) {
        Set<String> urls = new HashSet<>();
        boolean hasDrf = false;
        String apiPrefix = "";

        for (File f : files) {
            if (f.getName().endsWith("urls.py")) {
                String content = readFile(f);
                // Look for path / re_path patterns
                Matcher m = Pattern.compile("(?:path|re_path)\\(\\s*['\"]([^'\"]*)['\"]").matcher(content);
                while (m.find()) {
                    urls.add(m.group(1));
                }
                // Look for include statements
                Matcher incMatcher = Pattern.compile("include\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                if (incMatcher.find()) {
                    // Nested URLs present
                }
                // Look for DRF router registrations
                if (content.contains("DefaultRouter") || content.contains("SimpleRouter") || content.contains("register(")) {
                    hasDrf = true;
                }
            }
        }

        // Infer API base path
        for (String url : urls) {
            if (url.startsWith("api/")) {
                apiPrefix = "/api";
                break;
            }
        }

        builder.apiBasePath(apiPrefix);

        // Resolve health endpoints
        List<String> healths = urls.stream()
                .filter(u -> u.contains("health") || u.contains("status"))
                .map(u -> "/" + u.replaceAll("/$", ""))
                .collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        // Resolve auth endpoints
        List<String> auths = urls.stream()
                .filter(u -> u.contains("auth") || u.contains("login") || u.contains("token") || u.contains("signin"))
                .map(u -> "/" + u.replaceAll("/$", ""))
                .collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of(apiPrefix + "/auth/login") : auths);
    }

    // 2. FastAPI Discovery
    private void discoverFastApi(List<File> files, BackendContract.Builder builder) {
        Set<String> prefixes = new HashSet<>();
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".py")) {
                String content = readFile(f);
                // APIRouter(prefix="/...")
                Matcher m = Pattern.compile("APIRouter\\(\\s*prefix\\s*=\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    prefixes.add(m.group(1));
                }
                // Route decorators
                Matcher rMatcher = Pattern.compile("@(?:app|router)\\.(?:get|post|put|delete)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (rMatcher.find()) {
                    routes.add(rMatcher.group(1));
                }
            }
        }

        String apiPrefix = prefixes.stream()
                .filter(p -> p.contains("api"))
                .findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = routes.stream()
                .filter(r -> r.contains("health") || r.contains("status"))
                .collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = routes.stream()
                .filter(r -> r.contains("auth") || r.contains("login") || r.contains("token"))
                .collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/login") : auths);

        builder.openApiEndpoints(List.of("/openapi.json"));
        builder.documentationEndpoints(List.of("/docs", "/redoc"));
    }

    // 3. Flask Discovery
    private void discoverFlask(List<File> files, BackendContract.Builder builder) {
        Set<String> prefixes = new HashSet<>();
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".py")) {
                String content = readFile(f);
                // Blueprint(..., url_prefix="/...")
                Matcher m = Pattern.compile("Blueprint\\(.*url_prefix\\s*=\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    prefixes.add(m.group(1));
                }
                // @app.route / @bp.route
                Matcher rMatcher = Pattern.compile("@\\w+\\.route\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (rMatcher.find()) {
                    routes.add(rMatcher.group(1));
                }
            }
        }

        String apiPrefix = prefixes.stream()
                .filter(p -> p.contains("api"))
                .findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = routes.stream()
                .filter(r -> r.contains("health") || r.contains("status"))
                .collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = routes.stream()
                .filter(r -> r.contains("auth") || r.contains("login"))
                .collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/auth/login") : auths);
    }

    // 4. Spring Boot Discovery
    private void discoverSpringBoot(List<File> files, BackendContract.Builder builder) {
        Set<String> mappings = new HashSet<>();
        String contextPath = "";

        for (File f : files) {
            String name = f.getName();
            if (name.endsWith("properties")) {
                String content = readFile(f);
                Matcher m = Pattern.compile("server\\.servlet\\.context-path\\s*=\\s*(\\S+)").matcher(content);
                if (m.find()) {
                    contextPath = m.group(1);
                }
            } else if (name.endsWith("yml") || name.endsWith("yaml")) {
                String content = readFile(f);
                Matcher m = Pattern.compile("context-path:\\s*(\\S+)").matcher(content);
                if (m.find()) {
                    contextPath = m.group(1);
                }
            } else if (name.endsWith(".java")) {
                String content = readFile(f);
                // RequestMapping annotation
                Matcher m = Pattern.compile("@RequestMapping\\(\\s*(?:value\\s*=\\s*)?['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    mappings.add(m.group(1));
                }
                // Mapping methods
                Matcher m2 = Pattern.compile("@(?:Get|Post|Put|Delete)Mapping\\(\\s*(?:value\\s*=\\s*)?['\"]([^'\"]+)['\"]").matcher(content);
                while (m2.find()) {
                    mappings.add(m2.group(1));
                }
            }
        }

        builder.contextPath(contextPath);
        String apiPrefix = mappings.stream().filter(m -> m.contains("api")).findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        builder.healthEndpoints(List.of("/actuator/health", "/health"));
        builder.authenticationEndpoints(List.of("/login"));
    }

    // 5. Express Discovery
    private void discoverExpress(List<File> files, BackendContract.Builder builder) {
        Set<String> uses = new HashSet<>();
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".js") || f.getName().endsWith(".ts")) {
                String content = readFile(f);
                // app.use('/...', ...)
                Matcher m = Pattern.compile("app\\.use\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    uses.add(m.group(1));
                }
                // router.get/post
                Matcher rMatcher = Pattern.compile("router\\.(?:get|post|use)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (rMatcher.find()) {
                    routes.add(rMatcher.group(1));
                }
            }
        }

        String apiPrefix = uses.stream().filter(u -> u.contains("api")).findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = routes.stream().filter(r -> r.contains("health") || r.contains("status")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = routes.stream().filter(r -> r.contains("auth") || r.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/auth/login") : auths);
    }

    // 6. NestJS Discovery
    private void discoverNestJs(List<File> files, BackendContract.Builder builder) {
        Set<String> controllers = new HashSet<>();
        String globalPrefix = "";

        for (File f : files) {
            if (f.getName().endsWith(".ts")) {
                String content = readFile(f);
                // @Controller('...')
                Matcher m = Pattern.compile("@Controller\\(\\s*['\"]([^'\"]*)['\"]").matcher(content);
                while (m.find()) {
                    controllers.add(m.group(1));
                }
                // setGlobalPrefix('...')
                Matcher prefixMatcher = Pattern.compile("setGlobalPrefix\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                if (prefixMatcher.find()) {
                    globalPrefix = prefixMatcher.group(1);
                }
            }
        }

        builder.apiBasePath(globalPrefix);
        builder.healthEndpoints(List.of("/health"));
        builder.authenticationEndpoints(List.of("/auth/login"));
    }

    // 7. Go Discovery (Gin, Fiber, Echo, Chi, Mux)
    private void discoverGo(List<File> files, BackendContract.Builder builder) {
        Set<String> groups = new HashSet<>();
        List<String> paths = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".go")) {
                String content = readFile(f);
                // Grouping patterns
                Matcher m = Pattern.compile("\\.Group\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    groups.add(m.group(1));
                }
                // HTTP route registrations
                Matcher rMatcher = Pattern.compile("\\.(?:GET|POST|PUT|DELETE|Handle|HandleFunc)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (rMatcher.find()) {
                    paths.add(rMatcher.group(1));
                }
            }
        }

        String apiPrefix = groups.stream().filter(g -> g.contains("api")).findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = paths.stream().filter(p -> p.contains("health") || p.contains("status")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = paths.stream().filter(p -> p.contains("auth") || p.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/auth/login") : auths);
    }

    // 8. Rust Discovery (Axum, Actix, Rocket, Warp)
    private void discoverRust(List<File> files, BackendContract.Builder builder) {
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".rs")) {
                String content = readFile(f);
                // route("/...", ...) or #[get("/...")]
                Matcher m = Pattern.compile("\\.route\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    routes.add(m.group(1));
                }
                Matcher m2 = Pattern.compile("#\\[(?:get|post|put|delete)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m2.find()) {
                    routes.add(m2.group(1));
                }
            }
        }

        String apiPrefix = routes.stream().filter(r -> r.contains("api")).findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = routes.stream().filter(r -> r.contains("health")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = routes.stream().filter(r -> r.contains("auth") || r.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/auth/login") : auths);
    }

    // 9. ASP.NET Discovery
    private void discoverAspNet(List<File> files, BackendContract.Builder builder) {
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".cs")) {
                String content = readFile(f);
                // MapGet("/...", ...), [Route("...")]
                Matcher m = Pattern.compile("Map(?:Get|Post|Put|Delete)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    routes.add(m.group(1));
                }
                Matcher m2 = Pattern.compile("\\[Route\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m2.find()) {
                    routes.add(m2.group(1));
                }
            }
        }

        String apiPrefix = routes.stream().filter(r -> r.contains("api")).findFirst().orElse("");
        builder.apiBasePath(apiPrefix);

        List<String> healths = routes.stream().filter(r -> r.contains("health")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/health") : healths);

        List<String> auths = routes.stream().filter(r -> r.contains("auth") || r.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/auth/login") : auths);
    }

    // 10. Laravel Discovery
    private void discoverLaravel(List<File> files, BackendContract.Builder builder) {
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith(".php") && (f.getName().contains("api") || f.getName().contains("web"))) {
                String content = readFile(f);
                Matcher m = Pattern.compile("Route::(?:get|post|put|delete)\\(\\s*['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    routes.add(m.group(1));
                }
            }
        }

        builder.apiBasePath("/api");

        List<String> healths = routes.stream().filter(r -> r.contains("health") || r.contains("status") || r.contains("up")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/up", "/health") : healths);

        List<String> auths = routes.stream().filter(r -> r.contains("auth") || r.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/api/auth/login") : auths);
    }

    // 11. Rails Discovery
    private void discoverRails(List<File> files, BackendContract.Builder builder) {
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().equals("routes.rb")) {
                String content = readFile(f);
                Matcher m = Pattern.compile("(?:get|post|put|delete)\\s+['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    routes.add(m.group(1));
                }
            }
        }

        builder.apiBasePath("");
        List<String> healths = routes.stream().filter(r -> r.contains("health") || r.contains("status")).collect(Collectors.toList());
        builder.healthEndpoints(healths.isEmpty() ? List.of("/up", "/health") : healths);

        List<String> auths = routes.stream().filter(r -> r.contains("auth") || r.contains("login")).collect(Collectors.toList());
        builder.authenticationEndpoints(auths.isEmpty() ? List.of("/login") : auths);
    }

    // 12. Phoenix Discovery
    private void discoverPhoenix(List<File> files, BackendContract.Builder builder) {
        List<String> routes = new ArrayList<>();

        for (File f : files) {
            if (f.getName().endsWith("router.ex")) {
                String content = readFile(f);
                Matcher m = Pattern.compile("(?:get|post|put|delete)\\s+['\"]([^'\"]+)['\"]").matcher(content);
                while (m.find()) {
                    routes.add(m.group(1));
                }
            }
        }

        builder.apiBasePath("/api");
        builder.healthEndpoints(List.of("/health"));
        builder.authenticationEndpoints(List.of("/api/auth/login"));
    }

    // Host Discovery
    private void discoverHostRequirements(List<File> files, String framework, BackendContract.Builder builder) {
        Map<String, String> hosts = new HashMap<>();

        if ("django".equalsIgnoreCase(framework)) {
            for (File f : files) {
                if (f.getName().endsWith("settings.py")) {
                    String content = readFile(f);
                    if (content.contains("ALLOWED_HOSTS")) {
                        hosts.put("type", "allowed_hosts");
                        hosts.put("file", f.getName());
                    }
                }
            }
        }

        builder.hostRequirements(hosts);
    }
}
