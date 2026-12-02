package com.autopilot.service.deployment.v5.runtime.compatibility;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Universal Framework-Capability Runtime Compatibility Contract.
 *
 * Models the observable behavior of a repository independent of any framework name.
 * The deployment platform configures runtime environment exclusively from this contract,
 * never from "if framework == X" checks.
 *
 * @since V6.0 — Universal Application Compatibility Engine
 */
@Getter
@Builder
@ToString
public class RuntimeCompatibilityContract {

    private final String deploymentId;
    private final String basePath;

    private final ApplicationBehavior applicationBehavior;
    private final StaticBehavior staticBehavior;
    private final MediaBehavior mediaBehavior;
    private final RoutingBehavior routingBehavior;
    private final RedirectBehavior redirectBehavior;
    private final ProxyBehavior proxyBehavior;
    private final TemplateBehavior templateBehavior;
    private final AssetBehavior assetBehavior;
    private final NavigationBehavior navigationBehavior;
    private final URLGenerationBehavior urlGenerationBehavior;
    private final BasePathBehavior basePathBehavior;
    private final LinkGenerationBehavior linkGenerationBehavior;
    private final FormBehavior formBehavior;

    // ───────── Enums ─────────

    public enum ApplicationStyle {
        API_ONLY,
        SERVER_RENDERED,
        STATIC_SITE,
        SPA,
        HYBRID_SPA_BACKEND,
        HYBRID_SERVER_RENDERED,
        MULTI_SERVICE,
        MICROSERVICE
    }

    public enum RouteGenerationStyle {
        REVERSE_FUNCTIONS,
        TEMPLATE_HELPERS,
        ROUTE_HELPERS,
        ROUTER_MAP,
        HARDCODED_HTML,
        JAVASCRIPT,
        GENERATED_CONFIG
    }

    public enum StaticAssetStrategy {
        STATIC_URL_VARIABLE, MEDIA_URL_VARIABLE, COLLECTSTATIC,
        PUBLIC_FOLDER, ASSETS_FOLDER, STATIC_FOLDER, BUILD_FOLDER, DIST_FOLDER,
        WEBPACK, VITE, PARCEL, ROLLUP,
        TEMPLATE_TAG, URL_FOR_STATIC, ASSET_PIPELINE, MIX, ASSET_HELPER
    }

    public enum URLGenerationMode {
        RELATIVE, ABSOLUTE_HOST_RELATIVE, HOST_BASED,
        BASE_PATH_PREPENDED, PREFIX_AWARE, PROXY_AWARE
    }

    public enum RuntimeCapability {
        SCRIPT_NAME, X_FORWARDED_PREFIX, BASE_PATH, PUBLIC_URL,
        FORCE_SCRIPT_NAME, APPLICATION_ROOT, ROOT_PATH,
        USE_X_FORWARDED_HOST, PROXY_HEADERS,
        SERVER_CONTEXT_PATH, PATH_BASE, APP_URL, ASSET_URL
    }

    // ───────── Sub-Behaviors ─────────

    @Getter @Builder @ToString
    public static class ApplicationBehavior {
        private final ApplicationStyle style;
        private final boolean supportsServerRendering;
        private final boolean hasTemplates;
        private final String templateEngineDetected;
        private final boolean isSPA;
        private final boolean isHybrid;
    }

    @Getter @Builder @ToString
    public static class StaticBehavior {
        private final String staticUrlPrefix;
        private final List<String> staticDirs;
        private final boolean requiresStaticCollection;
        private final boolean handlesStaticViaFinders;
        private final Set<StaticAssetStrategy> detectedStrategies;
    }

    @Getter @Builder @ToString
    public static class MediaBehavior {
        private final String mediaUrlPrefix;
        private final List<String> mediaDirs;
        private final String uploadPath;
    }

    @Getter @Builder @ToString
    public static class RoutingBehavior {
        private final RouteGenerationStyle routeStyle;
        private final boolean enforcesSubpathPrefix;
        private final boolean normalizesRedirects;
        private final Set<String> detectedRoutePatterns;
    }

    @Getter @Builder @ToString
    public static class RedirectBehavior {
        private final boolean locationHeaderRewriteNeeded;
        private final boolean doublePrefixSanitizationNeeded;
    }

    @Getter @Builder @ToString
    public static class ProxyBehavior {
        private final String expectedPrefixHeader;
        private final boolean trustsForwardedHeaders;
        private final boolean requiresScriptNameInject;
        private final Set<RuntimeCapability> supportedCapabilities;
    }

    @Getter @Builder @ToString
    public static class TemplateBehavior {
        private final Set<String> templateExtensions;
        private final boolean containsHardcodedRootPaths;
        private final boolean containsStaticTags;
        private final int hardcodedRootPathCount;
    }

    @Getter @Builder @ToString
    public static class AssetBehavior {
        private final Set<String> assetFileTypes;
        private final String assetPathRewritingStrategy;
        private final boolean requiresBaseTagInjection;
    }

    @Getter @Builder @ToString
    public static class NavigationBehavior {
        private final boolean formActionScopeCheckNeeded;
        private final boolean hyperLinkPrefixRequirement;
    }

    @Getter @Builder @ToString
    public static class URLGenerationBehavior {
        private final URLGenerationMode generationMode;
        private final String prefixHandlingStrategy;
    }

    @Getter @Builder @ToString
    public static class BasePathBehavior {
        private final boolean applicationAssumesRootDeployment;
        private final boolean supportsRuntimeBasePath;
        private final Set<RuntimeCapability> basePathMechanisms;
    }

    @Getter @Builder @ToString
    public static class LinkGenerationBehavior {
        private final boolean linksAreRelative;
        private final boolean linksAreRootRelative;
        private final boolean linksAreTemplateGenerated;
        private final boolean linksAreJavaScriptGenerated;
    }

    @Getter @Builder @ToString
    public static class FormBehavior {
        private final boolean formsDetected;
        private final boolean formActionsUseRootPaths;
        private final boolean formActionsUseRelativePaths;
    }
}
