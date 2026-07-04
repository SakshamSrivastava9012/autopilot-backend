package com.autopilot.service.deployment.v5.runtime.verification.engine;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContext;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class UniversalVerificationHelper {

    private final PuppeteerVerificationRunner runner;

    public UniversalVerificationHelper(PuppeteerVerificationRunner runner) {
        this.runner = runner;
    }

    public synchronized PuppeteerResult getOrRunBrowserDiagnostics(RuntimeContext context) {
        PuppeteerResult cached = (PuppeteerResult) context.getResolvedObject("PUPPETEER_VERIFICATION_RESULT");
        if (cached != null) {
            return cached;
        }

        String accessUrl = (String) context.getRuntimeContracts().get("accessUrl");
        if (accessUrl == null) {
            System.err.println("⚠️ UniversalVerificationHelper — accessUrl is missing in RuntimeContext!");
            accessUrl = "http://localhost:3000"; // fallback
        }

        // Safe extraction of base path
        String basePath = "";
        try {
            URI uri = URI.create(accessUrl);
            basePath = uri.getPath();
            if (basePath == null) basePath = "";
            if (basePath.endsWith("/")) {
                basePath = basePath.substring(0, basePath.length() - 1);
            }
        } catch (Exception ignored) {}

        PuppeteerResult result = runner.run(accessUrl, basePath);
        context.putResolvedObject("PUPPETEER_VERIFICATION_RESULT", result);
        return result;
    }

    public boolean isRepositoryFile(String url) {
        if (url == null) return false;
        String path = url.toLowerCase();
        
        // Match standard repository and build artifacts
        return path.endsWith("/package.json") ||
               path.endsWith("/package-lock.json") ||
               path.endsWith("/tsconfig.json") ||
               path.endsWith("/components.json") ||
               path.contains("/node_modules/") ||
               path.contains("/.next/") ||
               path.contains("/src/") ||
               path.endsWith("/build.gradle") ||
               path.endsWith("/pom.xml") ||
               path.endsWith("/vite.config.ts") ||
               path.endsWith("/next.config.js") ||
               path.endsWith("/next.config.mjs") ||
               path.contains("/.orchids/");
    }

    public boolean isLocalAsset(String url, String accessUrl) {
        if (url == null) return false;
        if (url.startsWith("/") && !url.startsWith("//")) return true;

        try {
            URI resourceUri = URI.create(url);
            URI appUri = URI.create(accessUrl);
            
            // If host matches, it's local
            String resourceHost = resourceUri.getHost();
            String appHost = appUri.getHost();
            
            if (resourceHost != null && resourceHost.equalsIgnoreCase(appHost)) {
                return true;
            }
        } catch (Exception ignored) {}

        return false;
    }

    public boolean isCriticalAsset(PuppeteerResult.PuppeteerRequest req, String accessUrl) {
        // Critical assets are local scripts or stylesheets that are not prefetch,
        // and are required for core page loading.
        if (req == null) return false;
        
        String type = req.getResourceType();
        if (type == null) return false;
        
        boolean isCssOrJs = "script".equalsIgnoreCase(type) || "stylesheet".equalsIgnoreCase(type);
        if (!isCssOrJs) return false;

        // Skip ignored repository files
        if (isRepositoryFile(req.getUrl())) {
            return false;
        }

        // Only local files are critical (CDNs or third party assets are warning-level)
        return isLocalAsset(req.getUrl(), accessUrl);
    }
}
