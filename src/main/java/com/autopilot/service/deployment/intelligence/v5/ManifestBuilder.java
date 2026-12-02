package com.autopilot.service.deployment.intelligence.v5;

import com.autopilot.dto.*;
import com.autopilot.service.deployment.intelligence.v5.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Transforms an immutable RepositoryModelV5 into an immutable DeploymentManifest.
 *
 * This is a pure data transformation — no filesystem access, no provisioning, no side effects.
 * The resulting DeploymentManifest is consumed by all downstream deployment subsystems.
 *
 * @since V5 — ADR-004
 */
@Service
public class ManifestBuilder {

    /**
     * Converts the V5 RepositoryModel into the platform's DeploymentManifest.
     * This bridge maintains backward compatibility with all existing pipeline stages.
     */
    public DeploymentManifest buildManifest(RepositoryModelV5 model, String deploymentId) {
        System.out.println("📋 Building Deployment Manifest from RepositoryModelV5...");

        // ─── Map V5 services to legacy ServiceDescriptors ─────
        List<ServiceDescriptor> services = model.getServices().stream()
                .map(svc -> ServiceDescriptor.builder()
                        .id(svc.getServiceId())
                        .serviceId(svc.getServiceId())
                        .name(svc.getName())
                        .displayName(svc.getName())
                        .language(svc.getLanguage())
                        .type(svc.getFramework())
                        .serviceRoot(svc.getRoot())
                        .role(svc.getRole() != null ? ServiceRole.valueOf(svc.getRole()) : null)
                        .dockerfile(svc.isDockerfileExists() ? svc.getDockerfilePath() : null)
                        .build())
                .collect(Collectors.toList());

        // ─── Map V5 assets ────────────────────────────────────
        List<AssetManifestEntry> assets = model.getAssets().stream()
                .map(a -> AssetManifestEntry.builder()
                        .logicalPath(a.getPath())
                        .containerPath(a.getPath())
                        .publicUrl(a.getPath())
                        .requiresPrefix(false)
                        .cacheable(true)
                        .build())
                .collect(Collectors.toList());

        // ─── Map V5 capabilities ──────────────────────────────
        List<String> capabilities = new ArrayList<>(model.getCapabilities());

        // ─── Map V5 dependencies to database descriptor (legacy compat) ──
        DatabaseDescriptor database = null;
        if (!model.getDependencies().isEmpty()) {
            DependencyDefinition primary = model.getDependencies().stream()
                    .filter(d -> d.getType().equalsIgnoreCase("sqlite") || d.getType().equalsIgnoreCase("mysql") || d.getType().equalsIgnoreCase("postgres") || d.getType().equalsIgnoreCase("mongodb"))
                    .findFirst()
                    .orElse(model.getDependencies().get(0));

            if ("sqlite".equalsIgnoreCase(primary.getType())) {
                String detectedPath = primary.getConnectionHint(); // Relative path to database file
                if (detectedPath == null || detectedPath.isBlank()) {
                    detectedPath = "data/database.sqlite";
                }

                String mountPath = "/app/data";
                if (detectedPath.contains("/")) {
                    int lastSlash = detectedPath.lastIndexOf('/');
                    mountPath = "/app/" + detectedPath.substring(0, lastSlash);
                }

                String volumeName = "deployrix-db-" + deploymentId;

                database = DatabaseDescriptor.builder()
                        .engine("SQLITE")
                        .provider("LOCAL_VOLUME")
                        .requiresProvisioning(true)
                        .databaseType("SQLITE")
                        .persistenceStrategy("LOCAL_VOLUME")
                        .volumeName(volumeName)
                        .mountPath(mountPath)
                        .storageDriver("local")
                        .connectionString("sqlite:///" + mountPath + "/" + (detectedPath.contains("/") ? detectedPath.substring(detectedPath.lastIndexOf('/') + 1) : detectedPath))
                        .build();
            } else {
                database = DatabaseDescriptor.builder()
                        .engine(primary.getType())
                        .provider(primary.getDetectedProvider() != null ? primary.getDetectedProvider() : "UNKNOWN")
                        .requiresProvisioning(true)
                        .build();
            }
        }

        // ─── Build RuntimeReports map for dashboard ───────────
        HashMap<String, Object> runtimeReports = new HashMap<>();
        runtimeReports.put("discoveryTimeline", model.getDiscoveryTimeline());
        runtimeReports.put("repositoryHash", model.getRepositoryHash());
        runtimeReports.put("schemaVersion", model.getSchemaVersion());
        runtimeReports.put("warningCount", model.getWarnings().size());

        DeploymentManifest manifest = DeploymentManifest.builder()
                .deploymentId(deploymentId)
                .application(model.getRepositoryUrl())
                .services(services)
                .routes(new ArrayList<>())
                .volumes(new ArrayList<>())
                .networks(new ArrayList<>())
                .assets(assets)
                .capabilities(capabilities)
                .database(database)
                .runtimeReports(runtimeReports)
                .buildValidated();

        if (database != null && "SQLITE".equalsIgnoreCase(database.getEngine())) {
            manifest = manifest.toBuilder()
                    .databaseType("SQLITE")
                    .persistenceStrategy("LOCAL_VOLUME")
                    .volumeName(database.getVolumeName())
                    .mountPath(database.getMountPath())
                    .storageDriver(database.getStorageDriver())
                    .buildValidated();
        }

        System.out.println("✅ Deployment Manifest built. Services: " + services.size()
                + ", Assets: " + assets.size()
                + ", Capabilities: " + capabilities.size());

        return manifest;
    }
}
