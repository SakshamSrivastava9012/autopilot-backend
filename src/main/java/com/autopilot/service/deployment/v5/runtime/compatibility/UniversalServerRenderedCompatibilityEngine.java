package com.autopilot.service.deployment.v5.runtime.compatibility;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Universal Server-Rendered Application Compatibility Engine.
 * Configures application runtime dynamically based on capability contracts rather than framework names.
 */
@Service
public class UniversalServerRenderedCompatibilityEngine {

    public Map<String, String> buildRuntimeEnvironment(RuntimeCompatibilityContract contract) {
        Map<String, String> env = new HashMap<>();

        if (contract == null) {
            return env;
        }

        String basePath = contract.getBasePath();
        if (basePath == null || basePath.isBlank()) {
            return env;
        }

        RuntimeCompatibilityContract.ProxyBehavior proxyBehavior = contract.getProxyBehavior();
        if (basePath != null && !basePath.isBlank() && !"/".equals(basePath)) {
            // Inject standard proxy subpath environment contracts
            env.put("SCRIPT_NAME", basePath);
            env.put("FORCE_SCRIPT_NAME", basePath);
            env.put("APPLICATION_ROOT", basePath);
            env.put("ROOT_PATH", basePath);
            env.put("BASE_PATH", basePath);
            env.put("PUBLIC_BASE_PATH", basePath);
            env.put("X_FORWARDED_PREFIX", basePath);
            env.put("PUBLIC_URL", basePath);
            env.put("RAILS_RELATIVE_URL_ROOT", basePath);
            env.put("APP_URL", basePath);
            env.put("ASSET_URL", basePath + "/static/");
            env.put("SERVER_SERVLET_CONTEXT_PATH", basePath);
            env.put("SERVER_CONTEXT_PATH", basePath);
            env.put("NEXT_PUBLIC_BASE_PATH", basePath);
            env.put("NUXT_APP_BASE_URL", basePath);
            env.put("VITE_BASE_PATH", basePath);

            // Inject runtime capability aliases if supported/needed
            if (proxyBehavior != null && proxyBehavior.getSupportedCapabilities() != null) {
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.FORCE_SCRIPT_NAME)) {
                    env.put("FORCE_SCRIPT_NAME", basePath);
                }
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.APPLICATION_ROOT)) {
                    env.put("APPLICATION_ROOT", basePath);
                }
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.ROOT_PATH)) {
                    env.put("ROOT_PATH", basePath);
                }
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.SERVER_CONTEXT_PATH)) {
                    env.put("SERVER_SERVLET_CONTEXT_PATH", basePath);
                    env.put("SERVER_CONTEXT_PATH", basePath);
                }
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.APP_URL)) {
                    env.put("APP_URL", basePath);
                }
                if (proxyBehavior.getSupportedCapabilities().contains(RuntimeCompatibilityContract.RuntimeCapability.ASSET_URL)) {
                    env.put("ASSET_URL", basePath + "/static/");
                }
            }
        }

        RuntimeCompatibilityContract.StaticBehavior staticBehavior = contract.getStaticBehavior();
        if (staticBehavior != null && basePath != null && !basePath.isBlank()) {
            env.put("STATIC_URL", "/static/");
            if (staticBehavior.isHandlesStaticViaFinders()) {
                env.put("WHITENOISE_USE_FINDERS", "True");
                env.put("WHITENOISE_AUTORELOAD", "True");
            }
        }

        RuntimeCompatibilityContract.MediaBehavior mediaBehavior = contract.getMediaBehavior();
        if (mediaBehavior != null && basePath != null && !basePath.isBlank()) {
            env.put("MEDIA_URL", "/media/");
        }

        return env;
    }
}
