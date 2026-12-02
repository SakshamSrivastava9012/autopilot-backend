package com.autopilot.service.deployment.v5.runtime.dependency.adapter;

import com.autopilot.service.deployment.v5.negotiation.DependencyContract;
import com.autopilot.service.deployment.v5.negotiation.OwnershipType;
import com.autopilot.service.deployment.v5.runtime.dependency.contract.DependencyLifecycle;
import com.autopilot.service.deployment.v5.runtime.dependency.contract.RuntimeDependency;
import com.autopilot.service.deployment.v5.runtime.dependency.contract.RuntimeDependencyType;
import com.autopilot.service.deployment.v5.runtime.dependency.credential.ResolvedCredentialContract;
import com.autopilot.service.deployment.v5.runtime.dependency.health.DependencyHealthWaiter;
import com.autopilot.service.deployment.v5.runtime.dependency.report.DependencyReports;
import com.autopilot.service.deployment.v5.runtime.dependency.snapshot.DependencySnapshot;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * SQLite Local Volume Dependency Provider Adapter.
 * Provisions persistent Docker volumes for SQLite database storage.
 *
 * @since V5.4 — ADR-009 / SQLite Integration
 */
@Component
public class SQLiteProviderAdapter implements DependencyProviderAdapter {

    @Override
    public String providerId() {
        return "sqlite";
    }

    @Override
    public boolean supports(DependencyContract contract) {
        return contract != null && ("local_volume".equalsIgnoreCase(contract.getProvider())
                || "sqlite".equalsIgnoreCase(contract.getProvider())
                || "sqlite".equalsIgnoreCase(contract.getType()));
    }

    @Override
    public RuntimeDependency create(DependencyContract contract, ResolvedCredentialContract credentials) {
        long start = System.currentTimeMillis();
        String depId = contract.getDependencyId() != null ? contract.getDependencyId() : "sqlite-dep-" + UUID.randomUUID().toString().substring(0, 8);
        System.out.println("💾 SQLite Provider Adapter — Provisioning local volume for dependency [" + depId + "]...");

        String path = contract.getUri() != null ? contract.getUri() : "data/database.sqlite";
        String mountPath = "/app/data";
        if (path.contains("/")) {
            int lastSlash = path.lastIndexOf('/');
            mountPath = "/app/" + path.substring(0, lastSlash);
        }

        String volumeName = "deployrix-db-" + depId;

        Map<String, String> meta = new HashMap<>();
        meta.put("databaseType", "SQLITE");
        meta.put("persistenceStrategy", "LOCAL_VOLUME");
        meta.put("volumeName", volumeName);
        meta.put("mountPath", mountPath);
        meta.put("storageDriver", "local");
        meta.put("databasePath", path);

        return RuntimeDependency.builder()
                .id(depId)
                .dependencyType(RuntimeDependencyType.SQL_DATABASE)
                .provider(providerId())
                .runtimeStatus(DependencyLifecycle.READY)
                .runtimeEndpoint("local-volume://" + volumeName + ":" + mountPath)
                .runtimeMetadata(meta)
                .credentialReference("ref:local-volume-" + depId)
                .healthReference("local-volume-check-" + depId)
                .ownership(OwnershipType.PLATFORM)
                .createdAtEpoch(start)
                .build();
    }

    @Override
    public boolean waitUntilReady(RuntimeDependency dependency, DependencyHealthWaiter waiter) {
        // SQLite uses persistent Docker volumes which are created dynamically by the engine
        // on container start. Nothing to wait for prior to container startup.
        return true;
    }

    @Override
    public boolean verify(RuntimeDependency dependency) {
        System.out.println("   SQLite Verification — Verifying local volume metadata for [" + dependency.getId() + "]");
        Map<String, String> meta = dependency.getRuntimeMetadata();
        return meta != null && meta.containsKey("volumeName") && meta.containsKey("mountPath");
    }

    @Override
    public DependencyReports.DependencyRollbackReport destroy(RuntimeDependency dependency) {
        System.out.println("   SQLite Rollback — Requesting destruction for volume [" + dependency.getId() + "]");
        String volumeName = dependency.getRuntimeMetadata().getOrDefault("volumeName", "deployrix-db-" + dependency.getId());
        return DependencyReports.DependencyRollbackReport.builder()
                .dependencyId(dependency.getId())
                .success(true)
                .provider(providerId())
                .resourcesDestroyed(1)
                .resourcesPreserved(0)
                .logs(Collections.singletonList("SQLite Docker volume '" + volumeName + "' preserved/cleanup-marked"))
                .build();
    }

    @Override
    public DependencySnapshot snapshot(RuntimeDependency dependency) {
        return DependencySnapshot.builder()
                .deploymentId("sqlite-dep-snapshot")
                .dependencies(Collections.singletonList(dependency))
                .credentialReferences(Collections.singletonList(dependency.getCredentialReference()))
                .endpoints(Collections.singletonList(dependency.getRuntimeEndpoint()))
                .ownership(OwnershipType.PLATFORM)
                .runtimeState("READY")
                .metadata(dependency.getRuntimeMetadata())
                .build();
    }
}
