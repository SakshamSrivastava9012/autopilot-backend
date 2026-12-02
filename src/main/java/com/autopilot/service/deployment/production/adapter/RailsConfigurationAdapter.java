package com.autopilot.service.deployment.production.adapter;

import com.autopilot.analyzer.model.FrameworkType;
import com.autopilot.service.deployment.configurer.*;
import com.autopilot.service.deployment.production.model.*;
import com.autopilot.service.deployment.validation.ResolvedDeploymentContract;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;

@Component
public class RailsConfigurationAdapter implements FrameworkConfigurationAdapter {

    @Override
    public boolean supports(ApplicationBlueprint blueprint) {
        return blueprint.getFramework() == FrameworkType.RUBY_ON_RAILS;
    }

    @Override public int priority() { return 100; }

    @Override
    public void resolve(ResolvedProductionRuntime.Builder builder, DeploymentContext context,
                        ApplicationBlueprint blueprint, ImmutableEnvironmentContract environment,
                        ResolvedDeploymentContract resolvedContract) {

        Map<String, String> env = environment.getEnvironment();
        String path = blueprint.getPath();

        builder.port(ResolvedCapability.resolved(blueprint.getPort(), ConfigurationSource.runtimeDefault("port")));

        // ── Host Validation ──────────────────────────────────────────────
        resolveHostValidation(builder, path);

        // ── Security ─────────────────────────────────────────────────────
        resolveSecurity(builder, path);

        // ── Reverse Proxy (Rails uses force_ssl and config.hosts) ─────────
        builder.proxyTrustEnabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("rails_default")));

        // ── Database ─────────────────────────────────────────────────────
        resolveDatabase(builder, resolvedContract, env, path);

        // ── Health ───────────────────────────────────────────────────────
        builder.healthEndpoint(ResolvedCapability.resolved("/health", ConfigurationSource.runtimeDefault("health")));

        // ── Secrets ──────────────────────────────────────────────────────
        resolveSecrets(builder, env, path);
    }

    private void resolveHostValidation(ResolvedProductionRuntime.Builder builder, String path) {
        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, ".*\\.rb")) {
                String content = AdapterUtils.readContent(file);
                if (content.contains("config.hosts")) {
                    builder.trustedHosts(ResolvedCapability.resolved(
                            List.of("configured"), ConfigurationSource.code(Path.of(path).relativize(file).toString(), 0)));
                    return;
                }
            }
        }
        builder.trustedHosts(ResolvedCapability.unresolved());
    }

    private void resolveSecurity(ResolvedProductionRuntime.Builder builder, String path) {
        boolean forceSsl = false;
        if (path != null) {
            for (Path file : AdapterUtils.findFiles(path, ".*\\.rb")) {
                String content = AdapterUtils.readContent(file);
                if (content.contains("config.force_ssl = true")) { forceSsl = true; break; }
            }
        }
        builder.httpsRedirection(forceSsl
                ? ResolvedCapability.resolved(true, ConfigurationSource.code("config/environments/production.rb", 0))
                : ResolvedCapability.unresolved());
        builder.productionMode(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
        builder.debugDisabled(ResolvedCapability.resolved(true, ConfigurationSource.runtimeDefault("default")));
    }

    private void resolveDatabase(ResolvedProductionRuntime.Builder builder, ResolvedDeploymentContract contract,
                                 Map<String, String> env, String path) {
        boolean dbActive = contract.getActiveDatabases() != null && !contract.getActiveDatabases().isEmpty();
        if (!dbActive) { builder.databaseEngine(ResolvedCapability.notApplicable()); builder.databaseConnection(ResolvedCapability.notApplicable()); return; }
        String engine = contract.getActiveDatabases().iterator().next().toLowerCase();

        com.autopilot.service.deployment.runtime.dependency.DependencyDescriptor negotiated = AdapterUtils.findNegotiatedDatabase(contract, engine);
        if (negotiated != null && negotiated.getConnectionUri() != null) {
            builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));
            builder.databaseConnection(ResolvedCapability.resolved(negotiated.getConnectionUri(), ConfigurationSource.provider(negotiated.getProvider())));
            return;
        }

        String conn = AdapterUtils.getEnv(env, "DATABASE_URL");
        builder.databaseEngine(ResolvedCapability.resolved(engine, ConfigurationSource.provider("active_databases")));

        // Check if database.yml references development sqlite
        if (path != null && conn == null) {
            for (Path file : AdapterUtils.findFiles(path, ".*\\.rb")) {
                for (String line : AdapterUtils.readLines(file)) {
                    if (line.contains("database: db/development.sqlite3")) {
                        builder.databaseConnection(ResolvedCapability.developmentOnly(
                                "db/development.sqlite3", ConfigurationSource.configFile(
                                        Path.of(path).relativize(file).toString(), 0, "database")));
                        return;
                    }
                }
            }
        }

        builder.databaseConnection(conn != null
                ? (AdapterUtils.isLocalhostConnection(conn)
                    ? ResolvedCapability.developmentOnly(conn, ConfigurationSource.environment("DATABASE_URL"))
                    : ResolvedCapability.resolved(conn, ConfigurationSource.environment("DATABASE_URL")))
                : ResolvedCapability.unresolved());
    }

    private void resolveSecrets(ResolvedProductionRuntime.Builder builder, Map<String, String> env, String path) {
        List<ResolvedSecret> secrets = new ArrayList<>();
        String masterKey = AdapterUtils.getEnv(env, "RAILS_MASTER_KEY");
        String secretKeyBase = AdapterUtils.getEnv(env, "SECRET_KEY_BASE");

        if (masterKey != null) {
            secrets.add(new ResolvedSecret("master_key", true, AdapterUtils.isDevelopmentSecret(masterKey),
                    ConfigurationSource.environment("RAILS_MASTER_KEY")));
        }
        if (secretKeyBase != null) {
            secrets.add(new ResolvedSecret("application_key", true, AdapterUtils.isDevelopmentSecret(secretKeyBase),
                    ConfigurationSource.environment("SECRET_KEY_BASE")));
        }

        // If neither is present in environment, determine which one is required
        if (masterKey == null && secretKeyBase == null) {
            boolean hasEncryptedCredentials = false;
            if (path != null) {
                try {
                    java.nio.file.Path credsFile = java.nio.file.Path.of(path, "config", "credentials.yml.enc");
                    java.nio.file.Path masterKeyFile = java.nio.file.Path.of(path, "config", "master.key");
                    if (java.nio.file.Files.exists(credsFile) && !java.nio.file.Files.exists(masterKeyFile)) {
                        hasEncryptedCredentials = true;
                    }
                } catch (Exception ignored) {}
            }
            if (hasEncryptedCredentials) {
                secrets.add(new ResolvedSecret("master_key", false, false, null));
            } else {
                secrets.add(new ResolvedSecret("application_key", false, false, null));
            }
        }

        builder.secrets(ResolvedCapability.resolved(secrets, ConfigurationSource.runtimeDefault("secrets")));
    }
}
