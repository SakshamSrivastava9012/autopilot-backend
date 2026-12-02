package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class DjangoConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.DJANGO;
    }

    @Override
    public int priority() { return 100; }

    @Override
    public void resolve(
            ResolvedProductionRuntime.Builder builder,
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();
        String path = blueprint.getPath();

        // ── HTTP ─────────────────────────────────────────────────────────
        builder.port(ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port")));

        // ── Host Validation ──────────────────────────────────────────────
        resolveHostValidation(builder, env, path, context);

        // ── Reverse Proxy ────────────────────────────────────────────────
        resolveProxyTrust(builder, path);

        // ── Debug / Production Mode ──────────────────────────────────────
        resolveSecurityMode(builder, env, path);

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        resolveSecrets(builder, env);

        // ── Static Files ─────────────────────────────────────────────────
        resolveStaticFiles(builder, path);

        // ── CORS ─────────────────────────────────────────────────────────
        resolveCors(builder, path);

        // ── CSRF ─────────────────────────────────────────────────────────
        resolveCsrf(builder, env, path);
    }

    private void resolveHostValidation(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path, DeploymentContext context) {
        String envHosts = AdapterUtils.getEnv(env, "ALLOWED_HOSTS");
        if (envHosts != null) {
            List<String> hosts = Arrays.asList(envHosts.split(","));
            builder.trustedHosts(ResolvedCapability.resolved(hosts, ConfigurationSource.environment("ALLOWED_HOSTS")));
            return;
        }

        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "settings\\.py")) {
                String content = AdapterUtils.readContent(file);
                String relPath = Path.of(path).relativize(file).toString();
                if (content.contains("os.environ") || content.contains("os.getenv") || content.contains("environ.Env")) {
                    builder.trustedHosts(ResolvedCapability.resolved(
                            List.of("environment-driven"),
                            ConfigurationSource.code(relPath, 0)));
                    return;
                }
                List<String> lines = AdapterUtils.readLines(file);
                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (line.startsWith("ALLOWED_HOSTS")) {
                        if (line.contains("[]") || line.contains("= []") || line.contains("=()")) {
                            builder.trustedHosts(ResolvedCapability.developmentOnly(
                                    Collections.emptyList(),
                                    ConfigurationSource.configFile(relPath, i + 1, "ALLOWED_HOSTS")));
                        } else {
                            builder.trustedHosts(ResolvedCapability.resolved(
                                    List.of("file-configured"),
                                    ConfigurationSource.configFile(relPath, i + 1, "ALLOWED_HOSTS")));
                        }
                        return;
                    }
                }
            }
        }

        builder.trustedHosts(ResolvedCapability.unresolved());
    }

    private void resolveProxyTrust(ResolvedProductionRuntime.Builder builder, String path) {
        if (path == null) { builder.proxyTrustEnabled(ResolvedCapability.unresolved()); return; }
        for (Path file : AdapterUtils.findFiles(path, ".*\\.py")) {
            String content = AdapterUtils.readContent(file);
            String relPath = Path.of(path).relativize(file).toString();
            if (content.contains("ProxyFix") || content.contains("USE_X_FORWARDED_HOST")
                    || content.contains("SECURE_PROXY_SSL_HEADER") || content.contains("ProxyHeadersMiddleware")) {
                builder.proxyTrustEnabled(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                return;
            }
        }
        builder.proxyTrustEnabled(ResolvedCapability.unresolved());
    }

    private void resolveSecurityMode(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        String debugEnv = AdapterUtils.getEnv(env, "DEBUG");
        if (debugEnv != null) {
            boolean debug = "true".equalsIgnoreCase(debugEnv) || "1".equals(debugEnv);
            builder.debugDisabled(debug
                    ? ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("DEBUG"))
                    : ResolvedCapability.resolved(true, ConfigurationSource.environment("DEBUG")));
            builder.productionMode(debug
                    ? ResolvedCapability.developmentOnly(false, ConfigurationSource.environment("DEBUG"))
                    : ResolvedCapability.resolved(true, ConfigurationSource.environment("DEBUG")));
            return;
        }

        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "settings\\.py")) {
                String relPath = Path.of(path).relativize(file).toString();
                for (String line : AdapterUtils.readLines(file)) {
                    if (line.trim().replaceAll("\\s", "").equals("DEBUG=True")) {
                        builder.debugDisabled(ResolvedCapability.developmentOnly(false, ConfigurationSource.configFile(relPath, 0, "DEBUG")));
                        builder.productionMode(ResolvedCapability.developmentOnly(false, ConfigurationSource.configFile(relPath, 0, "DEBUG")));
                        return;
                    }
                }
            }
        }

        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("DEBUG")));
        builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("production")));
    }

    private void resolveDatabase(ResolvedProductionRuntime.Builder builder, ResolvedDeploymentContract contract, Map<String, String> env) {
        if (contract.getActiveDatabases() != null) {
            for (String db : contract.getActiveDatabases()) {
                String engine = db.toLowerCase();
                com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiated = AdapterUtils.findNegotiatedDatabase(contract, engine);
                if (negotiated != null && negotiated.getConnectionUri() != null) {
                    builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
                    builder.databaseConnection(ResolvedCapability.resolved(negotiated.getConnectionUri(), ConfigurationSource.provider(negotiated.getProvider())));
                    return;
                }

                if ("SQLITE".equalsIgnoreCase(db)) {
                    builder.databaseEngine(ResolvedCapability.resolved("sqlite", ConfigurationSource.provider("active_databases")));
                    builder.databaseConnection(ResolvedCapability.resolved("db.sqlite3", ConfigurationSource.runtimeDefault("sqlite")));
                    return;
                }
                if ("POSTGRES".equalsIgnoreCase(db) || "POSTGRESQL".equalsIgnoreCase(db)) {
                    String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "DB_URL", "POSTGRES_URL");
                    builder.databaseEngine(ResolvedCapability.resolved("postgresql", ConfigurationSource.provider("active_databases")));
                    builder.databaseConnection(conn != null
                            ? ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL"))
                            : ResolvedCapability.unresolved());
                    return;
                }
                if ("MYSQL".equalsIgnoreCase(db)) {
                    String conn = AdapterUtils.getEnv(env, "DATABASE_URL", "DB_URL", "MYSQL_URL");
                    builder.databaseEngine(ResolvedCapability.resolved("mysql", ConfigurationSource.provider("active_databases")));
                    builder.databaseConnection(conn != null
                            ? ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL"))
                            : ResolvedCapability.unresolved());
                    return;
                }
            }
        }

        // Django default is SQLite
        builder.databaseEngine(ResolvedCapability.resolved("sqlite", ConfigurationSource.runtimeDefault("django_default")));
        builder.databaseConnection(ResolvedCapability.resolved("db.sqlite3", ConfigurationSource.runtimeDefault("django_default")));
    }

    private void resolveSecrets(ResolvedProductionRuntime.Builder builder, Map<String, String> env) {
        List<ResolvedSecret> secrets = new ArrayList<>();
        String secretKey = AdapterUtils.getEnv(env, "SECRET_KEY", "DJANGO_SECRET_KEY");
        if (secretKey == null) {
            secrets.add(new ResolvedSecret("application_key", false, false, null));
        } else {
            secrets.add(new ResolvedSecret("application_key", true, AdapterUtils.isDevelopmentSecret(secretKey),
                    ConfigurationSource.environment("SECRET_KEY")));
        }
        builder.secrets(ResolvedCapability.resolved(secrets, ConfigurationSource.runtimeDefault("secrets")));
    }

    private void resolveStaticFiles(ResolvedProductionRuntime.Builder builder, String path) {
        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "settings\\.py")) {
                String content = AdapterUtils.readContent(file);
                if (content.contains("STATIC_ROOT") || content.contains("STATICFILES_DIRS")) {
                    builder.staticFilesServed(ResolvedCapability.resolved(true, ConfigurationSource.code(
                            Path.of(path).relativize(file).toString(), 0)));
                    return;
                }
            }
        }
        builder.staticFilesServed(ResolvedCapability.unresolved());
    }

    private void resolveCors(ResolvedProductionRuntime.Builder builder, String path) {
        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "settings\\.py")) {
                String content = AdapterUtils.readContent(file);
                String relPath = Path.of(path).relativize(file).toString();
                if (content.contains("corsheaders") || content.contains("CorsMiddleware")) {
                    builder.corsConfigured(ResolvedCapability.resolved(true, ConfigurationSource.code(relPath, 0)));
                    if (content.contains("CORS_ALLOW_ALL_ORIGINS") && content.contains("True")) {
                        builder.corsAllowedOrigins(ResolvedCapability.developmentOnly(
                                List.of("*"), ConfigurationSource.configFile(relPath, 0, "CORS_ALLOW_ALL_ORIGINS")));
                    } else {
                        builder.corsAllowedOrigins(ResolvedCapability.resolved(
                                List.of("configured"), ConfigurationSource.configFile(relPath, 0, "CORS_ALLOWED_ORIGINS")));
                    }
                    return;
                }
            }
        }
        builder.corsConfigured(ResolvedCapability.notApplicable());
    }

    private void resolveCsrf(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        String csrfOrigins = AdapterUtils.getEnv(env, "CSRF_TRUSTED_ORIGINS");
        if (csrfOrigins != null) {
            builder.csrfEnabled(ResolvedCapability.resolved(true, ConfigurationSource.environment("CSRF_TRUSTED_ORIGINS")));
            builder.csrfTrustedOrigins(ResolvedCapability.resolved(
                    Arrays.asList(csrfOrigins.split(",")), ConfigurationSource.environment("CSRF_TRUSTED_ORIGINS")));
            return;
        }

        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, "settings\\.py")) {
                String relPath = Path.of(path).relativize(file).toString();
                for (String line : AdapterUtils.readLines(file)) {
                    if (line.trim().startsWith("CSRF_TRUSTED_ORIGINS")) {
                        if (line.contains("[]") || line.contains("= []")) {
                            builder.csrfEnabled(ResolvedCapability.developmentOnly(false, ConfigurationSource.configFile(relPath, 0, "CSRF_TRUSTED_ORIGINS")));
                            builder.csrfTrustedOrigins(ResolvedCapability.developmentOnly(
                                    Collections.emptyList(), ConfigurationSource.configFile(relPath, 0, "CSRF_TRUSTED_ORIGINS")));
                        } else {
                            builder.csrfEnabled(ResolvedCapability.resolved(true, ConfigurationSource.configFile(relPath, 0, "CSRF_TRUSTED_ORIGINS")));
                        }
                        return;
                    }
                }
            }
        }

        builder.csrfEnabled(ResolvedCapability.notApplicable());
    }
}
