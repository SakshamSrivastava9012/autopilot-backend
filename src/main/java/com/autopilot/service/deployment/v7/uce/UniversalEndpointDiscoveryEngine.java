package com.autopilot.service.deployment.v7.uce;

import com.autopilot.service.deployment.v7.uce.model.BackendContract.DiscoveredEndpoint;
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
public class UniversalEndpointDiscoveryEngine {

    public List<DiscoveredEndpoint> discoverEndpoints(File repoDir, String framework) {
        List<DiscoveredEndpoint> endpoints = new ArrayList<>();
        List<File> allFiles = scanFiles(repoDir);

        for (File file : allFiles) {
            String content = readFile(file);
            if (content.isEmpty()) continue;

            String extension = getFileExtension(file);
            String relativePath = repoDir.toPath().relativize(file.toPath()).toString();

            // Perform repository routing inspection based on file types and content
            if ("py".equals(extension)) {
                // Python (Django, DRF, FastAPI, Flask)
                parsePythonRoutes(content, file.getName(), endpoints);
            } else if ("java".equals(extension) || "kt".equals(extension)) {
                // Java / Kotlin (Spring Boot, Ktor)
                parseJavaKotlinRoutes(content, file.getName(), endpoints);
            } else if ("js".equals(extension) || "ts".equals(extension)) {
                // JS / TS (Express, NestJS)
                parseJsTsRoutes(content, file.getName(), endpoints);
            } else if ("cs".equals(extension)) {
                // C# (ASP.NET Core)
                parseCSharpRoutes(content, file.getName(), endpoints);
            } else if ("go".equals(extension)) {
                // Go (Gin, Fiber, Chi, Echo, Mux)
                parseGoRoutes(content, file.getName(), endpoints);
            } else if ("rs".equals(extension)) {
                // Rust (Axum, Actix, Rocket)
                parseRustRoutes(content, file.getName(), endpoints);
            } else if ("php".equals(extension)) {
                // PHP (Laravel)
                parsePhpRoutes(content, file.getName(), endpoints);
            } else if ("rb".equals(extension)) {
                // Ruby (Rails)
                parseRubyRoutes(content, file.getName(), endpoints);
            } else if ("ex".equals(extension) || "exs".equals(extension)) {
                // Elixir (Phoenix)
                parseElixirRoutes(content, file.getName(), endpoints);
            }
        }

        // Deduplicate by method + path
        Map<String, DiscoveredEndpoint> uniqueEndpoints = new LinkedHashMap<>();
        for (DiscoveredEndpoint ep : endpoints) {
            String key = ep.getMethod() + ":" + ep.getPath();
            uniqueEndpoints.put(key, ep);
        }

        return new ArrayList<>(uniqueEndpoints.values());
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

    private String getFileExtension(File file) {
        String name = file.getName();
        int lastIdx = name.lastIndexOf('.');
        if (lastIdx > 0 && lastIdx < name.length() - 1) {
            return name.substring(lastIdx + 1).toLowerCase();
        }
        return "";
    }

    // ── PYTHON ROUTING SCANNER ───────────────────────────────────────────────
    private void parsePythonRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // FastAPI / Flask style route decorators: @app.get("/path"), @router.post("/path"), @bp.route("/path")
        Pattern decoratorPattern = Pattern.compile("@(?:app|router|bp|api|route_handler)\\.(get|post|put|delete|patch|route)\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = decoratorPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            if ("ROUTE".equals(method)) method = "GET"; // default for route
            String path = m.group(2);
            boolean auth = content.contains("Depends(") || content.contains("jwt_required") || content.contains("login_required") || content.contains("current_user");

            DiscoveredEndpoint ep = new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : (path.contains("/v2") ? "/v2" : ""),
                    path.contains("health") || path.contains("status") ? path : null,
                    path.contains("openapi") || path.contains("swagger") ? path : null
            );
            endpoints.add(ep);
        }

        // Django path/re_path patterns: path('register/', RegisterView.as_view()) or path('api/v1/auth/', include('auth.urls'))
        Pattern djangoPattern = Pattern.compile("(?:path|re_path|url)\\(\\s*['\"]([^'\"]*)['\"]");
        Matcher djMatcher = djangoPattern.matcher(content);
        while (djMatcher.find()) {
            String rawPath = djMatcher.group(1);
            // clean up django path variables, e.g. <int:pk> or <str:username>
            String cleanPath = "/" + rawPath.replaceAll("<[^>]+>", "{param}").replaceAll("/$", "");
            if (cleanPath.equals("/")) cleanPath = "";

            boolean auth = content.contains("permission_classes") || content.contains("IsAuthenticated") || content.contains("login_required");

            // Add a GET and a POST endpoint since Django paths map views which can handle multiple methods
            endpoints.add(new DiscoveredEndpoint("GET", cleanPath.isEmpty() ? "/" : cleanPath, "application/json", "application/json", auth,
                    cleanPath.contains("/v1") ? "/v1" : "", cleanPath.contains("health") ? cleanPath : null, null));
            endpoints.add(new DiscoveredEndpoint("POST", cleanPath.isEmpty() ? "/" : cleanPath, "application/json", "application/json", auth,
                    cleanPath.contains("/v1") ? "/v1" : "", cleanPath.contains("health") ? cleanPath : null, null));
        }
    }

    // ── JAVA / KOTLIN ROUTING SCANNER ────────────────────────────────────────
    private void parseJavaKotlinRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // Spring Boot mapping annotations: @GetMapping("/path"), etc.
        Pattern springPattern = Pattern.compile("@(Get|Post|Put|Delete|Patch|Request)Mapping\\(\\s*(?:value\\s*=\\s*)?['\"]([^'\"]+)['\"]");
        Matcher m = springPattern.matcher(content);
        while (m.find()) {
            String methodType = m.group(1).toUpperCase();
            String method = "REQUEST".equals(methodType) ? "GET" : methodType;
            String path = m.group(2);
            boolean auth = content.contains("@PreAuthorize") || content.contains("@Secured") || content.contains("isAuthenticated()") || content.contains("hasRole");

            String consumes = content.contains("consumes") ? "application/json" : "*/*";
            String produces = content.contains("produces") ? "application/json" : "*/*";

            endpoints.add(new DiscoveredEndpoint(
                    method, path, consumes, produces, auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    path.contains("api-docs") || path.contains("swagger") ? path : null
            ));
        }

        // Ktor routing blocks: route("/path") { get { ... } }
        Pattern ktorPattern = Pattern.compile("(get|post|put|delete|patch|route)\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher ktMatcher = ktorPattern.matcher(content);
        while (ktMatcher.find()) {
            String method = ktMatcher.group(1).toUpperCase();
            if ("ROUTE".equals(method)) method = "GET";
            String path = ktMatcher.group(2);
            boolean auth = content.contains("authenticate");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── JS / TS ROUTING SCANNER ──────────────────────────────────────────────
    private void parseJsTsRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // Express: router.get('/path', ...), app.post('/path', ...)
        Pattern expressPattern = Pattern.compile("(?:app|router|server)\\.(get|post|put|delete|patch)\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = expressPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            String path = m.group(2);
            boolean auth = content.contains("passport") || content.contains("auth") || content.contains("jwt") || content.contains("verifyToken");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }

        // NestJS Controller & Request Decorators: @Get('/path')
        Pattern nestPattern = Pattern.compile("@(Get|Post|Put|Delete|Patch)\\(\\s*['\"]([^'\"]*)['\"]");
        Matcher nestMatcher = nestPattern.matcher(content);
        while (nestMatcher.find()) {
            String method = nestMatcher.group(1).toUpperCase();
            String path = nestMatcher.group(2);
            if (path.isEmpty()) path = "/";
            boolean auth = content.contains("@UseGuards") || content.contains("AuthGuard");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── C# ROUTING SCANNER ───────────────────────────────────────────────────
    private void parseCSharpRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // MapGet("/path", ...), [HttpGet("/path")]
        Pattern csPattern = Pattern.compile("(?:Map|Http)(Get|Post|Put|Delete|Patch)(?:Attribute)?\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = csPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            String path = m.group(2);
            boolean auth = content.contains("[Authorize]") || content.contains("RequireAuthorization");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── GO ROUTING SCANNER ───────────────────────────────────────────────────
    private void parseGoRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // .GET("/path"), .POST("/path")
        Pattern goPattern = Pattern.compile("\\.(GET|POST|PUT|DELETE|PATCH|Handle|HandleFunc)\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = goPattern.matcher(content);
        while (m.find()) {
            String methodType = m.group(1).toUpperCase();
            String method = ("HANDLE".equals(methodType) || "HANDLEFUNC".equals(methodType)) ? "GET" : methodType;
            String path = m.group(2);
            boolean auth = content.contains("Auth") || content.contains("jwt") || content.contains("token") || content.contains("middleware");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── RUST ROUTING SCANNER ─────────────────────────────────────────────────
    private void parseRustRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // route("/path", ...), #[get("/path")]
        Pattern rustPattern = Pattern.compile("(?:\\.route\\(|#\\[(get|post|put|delete|patch))\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = rustPattern.matcher(content);
        while (m.find()) {
            String matchedType = m.group(1);
            String method = (matchedType != null) ? matchedType.toUpperCase() : "GET";
            String path = m.group(2);
            boolean auth = content.contains("auth") || content.contains("Claims") || content.contains("JWT") || content.contains("Guard");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── PHP ROUTING SCANNER ──────────────────────────────────────────────────
    private void parsePhpRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // Route::get('/path', ...), Route::post('/path', ...)
        Pattern laravelPattern = Pattern.compile("Route::(get|post|put|delete|patch)\\(\\s*['\"]([^'\"]+)['\"]");
        Matcher m = laravelPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            String path = m.group(2);
            boolean auth = content.contains("middleware('auth") || content.contains("auth:api") || content.contains("auth:sanctum");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── RUBY ROUTING SCANNER ─────────────────────────────────────────────────
    private void parseRubyRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // get '/path', post '/path', resources :path
        Pattern rubyPattern = Pattern.compile("(get|post|put|delete|patch)\\s+['\"]([^'\"]+)['\"]");
        Matcher m = rubyPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            String path = m.group(2);
            boolean auth = content.contains("authenticate_user!");

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }

    // ── ELIXIR ROUTING SCANNER ───────────────────────────────────────────────
    private void parseElixirRoutes(String content, String fileName, List<DiscoveredEndpoint> endpoints) {
        // get "/path", post "/path", resources "/path"
        Pattern elixirPattern = Pattern.compile("(get|post|put|delete|patch|resources)\\s+['\"]([^'\"]+)['\"]");
        Matcher m = elixirPattern.matcher(content);
        while (m.find()) {
            String method = m.group(1).toUpperCase();
            if ("RESOURCES".equals(method)) method = "GET";
            String path = m.group(2);
            boolean auth = content.contains("pipe_through") && (content.contains("auth") || content.contains("api_auth"));

            endpoints.add(new DiscoveredEndpoint(
                    method, path, "application/json", "application/json", auth,
                    path.contains("/v1") ? "/v1" : "",
                    path.contains("health") ? path : null,
                    null
            ));
        }
    }
}
