package com.autopilot.service.deployment.v5.runtime.compatibility;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Universal Repository Behavior Discovery Engine.
 * Deeply inspects repository files, configurations, and templates BEFORE deployment
 * to extract capability attributes independent of framework names.
 */
@Service
public class RepositoryBehaviorDiscoveryEngine {

    private static final Set<String> TEMPLATE_EXTENSIONS = Set.of(
            "html", "htm", "jinja", "jinja2", "j2", "erb", "blade.php", "twig",
            "ejs", "hbs", "handlebars", "pug", "jade", "gohtml", "tmpl", "ftl",
            "jsp", "th.html", "mustache"
    );

    public RuntimeCompatibilityContract discoverCapabilities(File workspace, String deploymentId, String basePath) {
        Path rootPath = workspace.toPath().toAbsolutePath().normalize();

        List<Path> allFiles = scanFiles(rootPath);

        // 1. Application Style Discovery
        RuntimeCompatibilityContract.ApplicationBehavior appBehavior = discoverApplicationBehavior(allFiles, rootPath);

        // 2. Static & Media Asset Strategy Discovery
        RuntimeCompatibilityContract.StaticBehavior staticBehavior = discoverStaticBehavior(allFiles, rootPath, basePath);
        RuntimeCompatibilityContract.MediaBehavior mediaBehavior = discoverMediaBehavior(allFiles, rootPath, basePath);

        // 3. Routing & Redirect Discovery
        RuntimeCompatibilityContract.RoutingBehavior routingBehavior = discoverRoutingBehavior(allFiles);
        RuntimeCompatibilityContract.RedirectBehavior redirectBehavior = discoverRedirectBehavior(allFiles, appBehavior);

        // 4. Proxy & Runtime Capabilities Discovery
        RuntimeCompatibilityContract.ProxyBehavior proxyBehavior = discoverProxyBehavior(allFiles);

        // 5. Template & Asset Behavior Discovery
        RuntimeCompatibilityContract.TemplateBehavior templateBehavior = discoverTemplateBehavior(allFiles, rootPath);
        RuntimeCompatibilityContract.AssetBehavior assetBehavior = discoverAssetBehavior(allFiles);

        // 6. Navigation, BasePath, Link, Form & URL Generation Discovery
        RuntimeCompatibilityContract.NavigationBehavior navigationBehavior = discoverNavigationBehavior(allFiles);
        RuntimeCompatibilityContract.URLGenerationBehavior urlGenBehavior = discoverUrlGenerationBehavior(allFiles, proxyBehavior);
        RuntimeCompatibilityContract.BasePathBehavior basePathBehavior = discoverBasePathBehavior(allFiles, proxyBehavior);
        RuntimeCompatibilityContract.LinkGenerationBehavior linkGenBehavior = discoverLinkGenerationBehavior(allFiles);
        RuntimeCompatibilityContract.FormBehavior formBehavior = discoverFormBehavior(allFiles);

        return RuntimeCompatibilityContract.builder()
                .deploymentId(deploymentId)
                .basePath(basePath)
                .applicationBehavior(appBehavior)
                .staticBehavior(staticBehavior)
                .mediaBehavior(mediaBehavior)
                .routingBehavior(routingBehavior)
                .redirectBehavior(redirectBehavior)
                .proxyBehavior(proxyBehavior)
                .templateBehavior(templateBehavior)
                .assetBehavior(assetBehavior)
                .navigationBehavior(navigationBehavior)
                .urlGenerationBehavior(urlGenBehavior)
                .basePathBehavior(basePathBehavior)
                .linkGenerationBehavior(linkGenBehavior)
                .formBehavior(formBehavior)
                .build();
    }

    private List<Path> scanFiles(Path root) {
        try (var stream = Files.walk(root)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String rel = root.relativize(p).toString().replace("\\", "/").toLowerCase();
                        String name = p.getFileName().toString().toLowerCase();
                        return !rel.contains(".git/") && !rel.contains("node_modules/")
                                && !rel.contains("target/") && !rel.contains("build/")
                                && !rel.contains(".mvn/") && !rel.contains("venv/")
                                && !rel.contains(".generated/") && !rel.contains("generated/")
                                && !rel.contains("artifacts/") && !rel.contains("deployments/")
                                && !rel.contains("scratch/") && !name.contains(".generated.")
                                && !name.equals("dockerfile.generated") && !name.equals("nginx.conf")
                                && !name.equals("deployment-manifest.json") && !name.equals("deployed-services.json")
                                && !name.equals("container-metadata.json") && !name.equals("runtime-metadata.json");
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    private RuntimeCompatibilityContract.ApplicationBehavior discoverApplicationBehavior(List<Path> files, Path root) {
        boolean hasTemplates = files.stream().anyMatch(this::isTemplateFile);
        String detectedEngine = detectTemplateEngine(files);
        boolean isApiOnly = !hasTemplates && files.stream().anyMatch(p -> p.getFileName().toString().contains("controller")
                || p.getFileName().toString().contains("api") || p.getFileName().toString().contains("router"));

        boolean isSpa = files.stream().anyMatch(p -> {
            String name = p.getFileName().toString();
            return name.equals("vite.config.js") || name.equals("vite.config.ts")
                    || name.equals("next.config.js") || name.equals("nuxt.config.js")
                    || name.equals("angular.json");
        });

        RuntimeCompatibilityContract.ApplicationStyle style;
        if (hasTemplates && isSpa) {
            style = RuntimeCompatibilityContract.ApplicationStyle.HYBRID_SERVER_RENDERED;
        } else if (hasTemplates) {
            style = RuntimeCompatibilityContract.ApplicationStyle.SERVER_RENDERED;
        } else if (isApiOnly) {
            style = RuntimeCompatibilityContract.ApplicationStyle.API_ONLY;
        } else if (isSpa || files.stream().anyMatch(p -> p.getFileName().toString().equals("package.json"))) {
            style = RuntimeCompatibilityContract.ApplicationStyle.SPA;
        } else {
            style = RuntimeCompatibilityContract.ApplicationStyle.STATIC_SITE;
        }

        return RuntimeCompatibilityContract.ApplicationBehavior.builder()
                .style(style)
                .supportsServerRendering(hasTemplates)
                .hasTemplates(hasTemplates)
                .templateEngineDetected(detectedEngine)
                .isSPA(isSpa)
                .isHybrid(hasTemplates && isSpa)
                .build();
    }

    private boolean isTemplateFile(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        for (String ext : TEMPLATE_EXTENSIONS) {
            if (name.endsWith("." + ext)) {
                return true;
            }
        }
        return false;
    }

    private String detectTemplateEngine(List<Path> files) {
        for (Path f : files) {
            String name = f.getFileName().toString().toLowerCase();
            if (name.endsWith(".jinja") || name.endsWith(".jinja2")) return "Jinja2";
            if (name.endsWith(".blade.php")) return "Laravel Blade";
            if (name.endsWith(".erb")) return "Rails ERB";
            if (name.endsWith(".twig")) return "Twig";
            if (name.endsWith(".ejs")) return "EJS";
            if (name.endsWith(".hbs") || name.endsWith(".handlebars")) return "Handlebars";
            if (name.endsWith(".pug") || name.endsWith(".jade")) return "Pug";
            if (name.endsWith(".gohtml") || name.endsWith(".tmpl")) return "Go Templates";
            if (name.endsWith(".jsp")) return "JSP";
            if (name.endsWith(".th.html") || (name.endsWith(".html") && readFileContent(f).contains("xmlns:th"))) return "Thymeleaf";
        }
        if (files.stream().anyMatch(this::isTemplateFile)) return "Generic HTML Templates";
        return "None";
    }

    private RuntimeCompatibilityContract.StaticBehavior discoverStaticBehavior(List<Path> files, Path root, String basePath) {
        List<String> staticDirs = new ArrayList<>();
        boolean requiresStaticCollection = false;
        boolean handlesStaticViaFinders = false;
        Set<RuntimeCompatibilityContract.StaticAssetStrategy> strategies = new HashSet<>();

        for (Path f : files) {
            String rel = root.relativize(f).toString().replace("\\", "/");
            if (rel.startsWith("static/") || rel.contains("/static/")) {
                if (!staticDirs.contains("static")) staticDirs.add("static");
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.STATIC_FOLDER);
            }
            if (rel.startsWith("public/") || rel.contains("/public/")) {
                if (!staticDirs.contains("public")) staticDirs.add("public");
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.PUBLIC_FOLDER);
            }
            if (rel.startsWith("assets/") || rel.contains("/assets/")) {
                if (!staticDirs.contains("assets")) staticDirs.add("assets");
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.ASSETS_FOLDER);
            }
            if (rel.startsWith("dist/") || rel.contains("/dist/")) {
                if (!staticDirs.contains("dist")) staticDirs.add("dist");
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.DIST_FOLDER);
            }

            String content = readFileContent(f);
            if (content.contains("collectstatic") || content.contains("STATIC_ROOT")) {
                requiresStaticCollection = true;
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.COLLECTSTATIC);
            }
            if (content.contains("STATICFILES_FINDERS") || content.contains("staticfiles") || content.contains("whitenoise")) {
                handlesStaticViaFinders = true;
            }
            if (content.contains("STATIC_URL")) {
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.STATIC_URL_VARIABLE);
            }
            if (content.contains("asset(") || content.contains("mix(") || content.contains("vite(")) {
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.ASSET_HELPER);
            }
            if (content.contains("url_for('static'")) {
                strategies.add(RuntimeCompatibilityContract.StaticAssetStrategy.URL_FOR_STATIC);
            }
        }

        String prefix = (basePath != null && !basePath.isEmpty()) ? basePath + "/static/" : "/static/";

        return RuntimeCompatibilityContract.StaticBehavior.builder()
                .staticUrlPrefix(prefix)
                .staticDirs(staticDirs)
                .requiresStaticCollection(requiresStaticCollection)
                .handlesStaticViaFinders(handlesStaticViaFinders)
                .detectedStrategies(strategies)
                .build();
    }

    private RuntimeCompatibilityContract.MediaBehavior discoverMediaBehavior(List<Path> files, Path root, String basePath) {
        List<String> mediaDirs = new ArrayList<>();
        for (Path f : files) {
            String rel = root.relativize(f).toString().replace("\\", "/");
            if (rel.startsWith("media/") || rel.contains("/media/")) {
                if (!mediaDirs.contains("media")) mediaDirs.add("media");
            }
            if (rel.startsWith("uploads/") || rel.contains("/uploads/")) {
                if (!mediaDirs.contains("uploads")) mediaDirs.add("uploads");
            }
        }
        String prefix = (basePath != null && !basePath.isEmpty()) ? basePath + "/media/" : "/media/";
        return RuntimeCompatibilityContract.MediaBehavior.builder()
                .mediaUrlPrefix(prefix)
                .mediaDirs(mediaDirs)
                .uploadPath("media/uploads")
                .build();
    }

    private RuntimeCompatibilityContract.RoutingBehavior discoverRoutingBehavior(List<Path> files) {
        RuntimeCompatibilityContract.RouteGenerationStyle style = RuntimeCompatibilityContract.RouteGenerationStyle.HARDCODED_HTML;
        Set<String> routePatterns = new HashSet<>();

        for (Path f : files) {
            String content = readFileContent(f);
            if (content.contains("reverse(") || content.contains("{% url ")) {
                style = RuntimeCompatibilityContract.RouteGenerationStyle.REVERSE_FUNCTIONS;
                routePatterns.add("REVERSE_FUNCTIONS");
            } else if (content.contains("url_for(")) {
                style = RuntimeCompatibilityContract.RouteGenerationStyle.TEMPLATE_HELPERS;
                routePatterns.add("TEMPLATE_HELPERS");
            } else if (content.contains("route(") || content.contains("ActionLink") || content.contains("asset(")) {
                style = RuntimeCompatibilityContract.RouteGenerationStyle.ROUTE_HELPERS;
                routePatterns.add("ROUTE_HELPERS");
            } else if (content.contains("createBrowserRouter") || content.contains("createNativeStackNavigator") || content.contains("VueRouter")) {
                style = RuntimeCompatibilityContract.RouteGenerationStyle.JAVASCRIPT;
                routePatterns.add("JS_ROUTER");
            }
        }

        return RuntimeCompatibilityContract.RoutingBehavior.builder()
                .routeStyle(style)
                .enforcesSubpathPrefix(true)
                .normalizesRedirects(true)
                .detectedRoutePatterns(routePatterns)
                .build();
    }

    private RuntimeCompatibilityContract.RedirectBehavior discoverRedirectBehavior(List<Path> files, RuntimeCompatibilityContract.ApplicationBehavior appBehavior) {
        boolean locationHeaderRewriteNeeded = appBehavior.isSupportsServerRendering();
        boolean doublePrefixSanitizationNeeded = appBehavior.isSupportsServerRendering();

        return RuntimeCompatibilityContract.RedirectBehavior.builder()
                .locationHeaderRewriteNeeded(locationHeaderRewriteNeeded)
                .doublePrefixSanitizationNeeded(doublePrefixSanitizationNeeded)
                .build();
    }

    private RuntimeCompatibilityContract.ProxyBehavior discoverProxyBehavior(List<Path> files) {
        Set<RuntimeCompatibilityContract.RuntimeCapability> capabilities = new HashSet<>();
        capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.SCRIPT_NAME);
        capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.X_FORWARDED_PREFIX);
        capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.BASE_PATH);
        capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.PUBLIC_URL);

        for (Path f : files) {
            String content = readFileContent(f);
            if (content.contains("FORCE_SCRIPT_NAME")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.FORCE_SCRIPT_NAME);
            if (content.contains("APPLICATION_ROOT")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.APPLICATION_ROOT);
            if (content.contains("ROOT_PATH") || content.contains("root_path")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.ROOT_PATH);
            if (content.contains("USE_X_FORWARDED_HOST")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.USE_X_FORWARDED_HOST);
            if (content.contains("server.servlet.context-path") || content.contains("servletContext")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.SERVER_CONTEXT_PATH);
            if (content.contains("APP_URL")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.APP_URL);
            if (content.contains("ASSET_URL")) capabilities.add(RuntimeCompatibilityContract.RuntimeCapability.ASSET_URL);
        }

        return RuntimeCompatibilityContract.ProxyBehavior.builder()
                .expectedPrefixHeader("X-Forwarded-Prefix")
                .trustsForwardedHeaders(true)
                .requiresScriptNameInject(true)
                .supportedCapabilities(capabilities)
                .build();
    }

    private RuntimeCompatibilityContract.TemplateBehavior discoverTemplateBehavior(List<Path> files, Path root) {
        Set<String> templateExts = new HashSet<>();
        boolean containsHardcodedRootPaths = false;
        boolean containsStaticTags = false;
        int hardcodedCount = 0;

        for (Path f : files) {
            if (isTemplateFile(f)) {
                String ext = getFileExtension(f.getFileName().toString());
                templateExts.add(ext);
                String content = readFileContent(f);
                if (content.contains("href=\"/") || content.contains("src=\"/") || content.contains("action=\"/")) {
                    containsHardcodedRootPaths = true;
                    hardcodedCount++;
                }
                if (content.contains("{% static") || content.contains("url_for('static'") || content.contains("th:src") || content.contains("th:href")) {
                    containsStaticTags = true;
                }
            }
        }

        return RuntimeCompatibilityContract.TemplateBehavior.builder()
                .templateExtensions(templateExts)
                .containsHardcodedRootPaths(containsHardcodedRootPaths)
                .containsStaticTags(containsStaticTags)
                .hardcodedRootPathCount(hardcodedCount)
                .build();
    }

    private RuntimeCompatibilityContract.AssetBehavior discoverAssetBehavior(List<Path> files) {
        Set<String> assetTypes = Set.of("css", "js", "png", "jpg", "jpeg", "svg", "woff", "woff2", "ico", "json", "ttf", "eot");
        return RuntimeCompatibilityContract.AssetBehavior.builder()
                .assetFileTypes(assetTypes)
                .assetPathRewritingStrategy("UNIVERSAL_RUNTIME_ASSET_PATCHING")
                .requiresBaseTagInjection(true)
                .build();
    }

    private RuntimeCompatibilityContract.NavigationBehavior discoverNavigationBehavior(List<Path> files) {
        return RuntimeCompatibilityContract.NavigationBehavior.builder()
                .formActionScopeCheckNeeded(true)
                .hyperLinkPrefixRequirement(true)
                .build();
    }

    private RuntimeCompatibilityContract.URLGenerationBehavior discoverUrlGenerationBehavior(List<Path> files, RuntimeCompatibilityContract.ProxyBehavior proxyBehavior) {
        return RuntimeCompatibilityContract.URLGenerationBehavior.builder()
                .generationMode(RuntimeCompatibilityContract.URLGenerationMode.PREFIX_AWARE)
                .prefixHandlingStrategy("DYNAMIC_SUBPATH_INTERCEPTOR")
                .build();
    }

    private RuntimeCompatibilityContract.BasePathBehavior discoverBasePathBehavior(List<Path> files, RuntimeCompatibilityContract.ProxyBehavior proxyBehavior) {
        boolean assumesRoot = files.stream().anyMatch(f -> {
            if (!isTemplateFile(f)) return false;
            String c = readFileContent(f);
            return c.contains("href=\"/css") || c.contains("src=\"/js") || c.contains("action=\"/login\"");
        });

        return RuntimeCompatibilityContract.BasePathBehavior.builder()
                .applicationAssumesRootDeployment(assumesRoot)
                .supportsRuntimeBasePath(true)
                .basePathMechanisms(proxyBehavior.getSupportedCapabilities())
                .build();
    }

    private RuntimeCompatibilityContract.LinkGenerationBehavior discoverLinkGenerationBehavior(List<Path> files) {
        boolean relative = false;
        boolean rootRelative = false;
        boolean templateGen = false;
        boolean jsGen = false;

        for (Path f : files) {
            String content = readFileContent(f);
            if (content.contains("href=\"./") || content.contains("src=\"./")) relative = true;
            if (content.contains("href=\"/") || content.contains("src=\"/")) rootRelative = true;
            if (content.contains("{% url") || content.contains("url_for") || content.contains("th:href")) templateGen = true;
            if (content.contains("history.push") || content.contains("navigate(") || content.contains("router.push")) jsGen = true;
        }

        return RuntimeCompatibilityContract.LinkGenerationBehavior.builder()
                .linksAreRelative(relative)
                .linksAreRootRelative(rootRelative)
                .linksAreTemplateGenerated(templateGen)
                .linksAreJavaScriptGenerated(jsGen)
                .build();
    }

    private RuntimeCompatibilityContract.FormBehavior discoverFormBehavior(List<Path> files) {
        boolean detected = false;
        boolean rootPaths = false;
        boolean relPaths = false;

        for (Path f : files) {
            if (!isTemplateFile(f)) continue;
            String content = readFileContent(f);
            if (content.contains("<form") || content.contains("action=")) {
                detected = true;
                if (content.contains("action=\"/")) rootPaths = true;
                if (content.contains("action=\"./") || content.contains("action=\"\"") || content.contains("action=\"#\"")) relPaths = true;
            }
        }

        return RuntimeCompatibilityContract.FormBehavior.builder()
                .formsDetected(detected)
                .formActionsUseRootPaths(rootPaths)
                .formActionsUseRelativePaths(relPaths)
                .build();
    }

    private String readFileContent(Path file) {
        try {
            if (Files.size(file) > 1_000_000) return "";
            return Files.readString(file);
        } catch (Exception e) {
            return "";
        }
    }

    private String getFileExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        return idx > 0 ? filename.substring(idx + 1) : "";
    }
}
