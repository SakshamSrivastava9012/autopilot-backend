package com.autopilot.service.deployment.configurer;

import com.autopilot.analyzer.model.FrameworkType;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DjangoDeploymentConfigurer implements FrameworkDeploymentConfigurer {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.DJANGO;
    }

    @Override
    public Map<String, String> buildEnvironment(DeploymentContext context, ApplicationBlueprint blueprint) {
        Map<String, String> env = new HashMap<>();

        // ── Detect repository capability type ────────────────────────────
        String projPathStr = blueprint.getPath();
        java.nio.file.Path projPath = projPathStr != null && !projPathStr.isBlank() ? java.nio.file.Paths.get(projPathStr) : null;
        com.autopilot.service.deployment.v5.runtime.python.DjangoCapabilityDetector.DjangoCapability capability =
                com.autopilot.service.deployment.v5.runtime.python.DjangoCapabilityDetector.detectCapability(projPath, blueprint.getUserEnvironment());

        System.out.println("Django Capability Classification: " + capability);

        // ── Build required host set from deployment context ──────────────
        RequiredHostSet requiredHosts = RequiredHostSet.from(context);

        // ── Generate ALLOWED_HOSTS ───────────────────────────────────────
        String allowedHostsVal = requiredHosts.toCommaSeparated();
        if (!allowedHostsVal.contains("*")) {
            allowedHostsVal = allowedHostsVal + ",*";
        }
        env.put("ALLOWED_HOSTS", allowedHostsVal);
        env.put("DJANGO_ALLOWED_HOSTS", allowedHostsVal);

        // ── Generate CSRF_TRUSTED_ORIGINS ────────────────────────────────
        String publicIp = context.getPublicIp();
        String domain = context.getApplicationDomain();
        Set<String> origins = new LinkedHashSet<>();
        if (publicIp != null && !publicIp.isBlank()) {
            origins.add("http://" + publicIp);
            origins.add("https://" + publicIp);
            origins.add("http://" + publicIp + ":8080");
            origins.add("http://" + publicIp + ":8000");
        }
        origins.add("http://localhost");
        origins.add("http://127.0.0.1");
        origins.add("http://0.0.0.0");
        origins.add("http://localhost:8080");
        origins.add("http://127.0.0.1:8080");
        if (domain != null && !domain.isBlank()) {
            origins.add("http://" + domain);
            origins.add("https://" + domain);
        }
        String trustedOrigins = String.join(",", origins);
        env.put("CSRF_TRUSTED_ORIGINS", trustedOrigins);
        env.put("DJANGO_CSRF_TRUSTED_ORIGINS", trustedOrigins);

        // ── Production defaults ──────────────────────────────────────────
        env.put("DEBUG", "False");
        env.put("DJANGO_DEBUG", "False");
        env.put("USE_X_FORWARDED_HOST", "True");
        env.put("DJANGO_USE_X_FORWARDED_HOST", "True");
        env.put("SECURE_PROXY_SSL_HEADER", "HTTP_X_FORWARDED_PROTO,https");
        env.put("DJANGO_SECURE_PROXY_SSL_HEADER", "HTTP_X_FORWARDED_PROTO,https");
        env.put("PYTHONUNBUFFERED", "1");

        if (context.getRoutePrefix() != null && !context.getRoutePrefix().isBlank() && !"/".equals(context.getRoutePrefix())) {
            String routePrefix = context.getRoutePrefix();
            env.put("SCRIPT_NAME", routePrefix);
            env.put("FORCE_SCRIPT_NAME", routePrefix);
            env.put("STATIC_URL", "/static/");
            env.put("MEDIA_URL", "/media/");
            env.put("X_FORWARDED_PREFIX", routePrefix);
        }

        // ── User values always win ───────────────────────────────────────
        Map<String, String> userEnv = blueprint.getUserEnvironment();

        if (userEnv != null) {
            for (Map.Entry<String, String> entry : userEnv.entrySet()) {
                env.put(entry.getKey(), entry.getValue());
            }
        }

        // ── Diagnostics ─────────────────────────────────────────────────
        String finalAllowedHosts = env.get("ALLOWED_HOSTS");
        requiredHosts.printDiagnostics(publicIp, domain, finalAllowedHosts);

        // ── Context-driven validation ────────────────────────────────────
        List<String> parsedHosts = Arrays.asList(finalAllowedHosts.split(","));
        requiredHosts.validate(parsedHosts);

        // ── DEBUG production guard ───────────────────────────────────────
        String finalDebug = env.get("DEBUG");
        if ("True".equalsIgnoreCase(finalDebug) && !"Development".equalsIgnoreCase(context.getDeploymentMode())) {
            throw new DeploymentInvariantViolationException("DEBUG=True is not allowed unless deployment mode is Development");
        }

        // ── Logging ──────────────────────────────────────────────────────
        System.out.println("Validation Passed");
        System.out.println();
        System.out.println("Detected Framework : Django");
        System.out.println("Generated Django Environment");
        env.forEach((k, v) -> System.out.println(k + "=" + v));

        return env;
    }
}
