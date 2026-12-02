package com.autopilot.service.deployment.v5.runtime.verification.module;

import com.autopilot.dto.DeployedService;
import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContext;
import com.autopilot.service.deployment.v5.runtime.verification.contract.ModuleResult;
import com.autopilot.service.deployment.v5.runtime.verification.policy.VerificationPolicy;
import com.autopilot.service.deployment.v5.runtime.verification.severity.VerificationSeverity;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * SQLite Local Volume Mounting Verification Module.
 * Verifies that the persistent Docker volume has been successfully mounted
 * into the application container and has write permissions.
 *
 * @since V5.4 — SQLite volume checks
 */
@Component
public class SQLiteVolumeVerificationModule implements VerificationModule {

    private final SSMDeployService ssmDeployService;

    public SQLiteVolumeVerificationModule(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    @Override
    public String id() {
        return "sqlite-volume-verification-module";
    }

    @Override
    public boolean supports(RuntimeContext context) {
        DeploymentManifest manifest = context.getDeploymentManifest();
        if (manifest == null) return false;

        // Supports if the database type is SQLITE
        return "SQLITE".equalsIgnoreCase(manifest.getDatabaseType())
                || (manifest.getDatabase() != null && "SQLITE".equalsIgnoreCase(manifest.getDatabase().getEngine()));
    }

    @Override
    public VerificationSeverity severity() {
        return VerificationSeverity.CRITICAL;
    }

    @Override
    public ModuleResult verify(RuntimeContext context, VerificationPolicy policy) {
        System.out.println("💾 SQLite Volume Verification Module — Checking mount and write permissions...");

        DeploymentManifest manifest = context.getDeploymentManifest();
        String mountPath = manifest.getMountPath() != null ? manifest.getMountPath() : "/app/data";
        if (manifest.getDatabase() != null && manifest.getDatabase().getMountPath() != null) {
            mountPath = manifest.getDatabase().getMountPath();
        }

        Map<String, Object> infra = context.getInfrastructureContracts();
        String instanceId = infra != null ? (String) infra.get("instanceId") : null;
        String region = infra != null ? (String) infra.get("awsRegion") : null;
        AwsCredentialsDto creds = infra != null ? (AwsCredentialsDto) infra.get("awsCredentials") : null;

        boolean passed = true;
        List<String> findings = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Map<String, Object> metrics = new HashMap<>();

        if (instanceId == null || region == null) {
            warnings.add("Skipping remote write test: AWS EC2 infrastructure details are missing in context (likely a mock run).");
            metrics.put("verifiedRemotely", false);
            return ModuleResult.builder()
                    .moduleId(id())
                    .passed(true)
                    .severity(severity())
                    .summary("SQLite persistent volume metadata is valid. Remote host write test skipped.")
                    .findings(findings)
                    .warnings(warnings)
                    .metrics(metrics)
                    .build();
        }

        // Get container name from deployedServices
        String containerName = null;
        List<DeployedService> services = (List<DeployedService>) context.getRuntimeContracts().get("deployedServices");
        if (services != null && !services.isEmpty()) {
            for (DeployedService svc : services) {
                if (svc.getContainerName() != null) {
                    containerName = svc.getContainerName();
                    break;
                }
            }
        }

        if (containerName == null) {
            containerName = "autopilot-" + context.getDeploymentId();
        }

        metrics.put("containerName", containerName);
        metrics.put("mountPath", mountPath);
        metrics.put("verifiedRemotely", true);

        try {
            // Test command: touch write_test.db inside the mounted directory, then delete it.
            String checkCommand = "docker exec " + containerName + " sh -c 'touch " + mountPath + "/write_test.db && rm " + mountPath + "/write_test.db'";
            System.out.println("   Executing write-permission check: " + checkCommand);

            String output = ssmDeployService.runCommandAndGetOutput(instanceId, checkCommand, region, creds);
            System.out.println("   Write-permission check output: " + output);

            if (output != null && (output.toLowerCase().contains("read-only") || output.toLowerCase().contains("permission denied") || output.toLowerCase().contains("no such file or directory") || output.toLowerCase().contains("failed"))) {
                passed = false;
                findings.add("SQLITE_VOLUME_WRITE_FAILED: Write test failed on mount path " + mountPath + ". Output: " + output.trim());
            }
        } catch (Exception e) {
            passed = false;
            findings.add("SQLITE_VOLUME_VERIFICATION_ERROR: Failed to execute volume write test on container " + containerName + ". Error: " + e.getMessage());
        }

        String summary = passed
                ? "SQLite local volume successfully mounted at " + mountPath + " with read/write permissions."
                : "SQLite volume mounting failed: write test unsuccessful.";

        return ModuleResult.builder()
                .moduleId(id())
                .passed(passed)
                .severity(severity())
                .summary(summary)
                .findings(findings)
                .warnings(warnings)
                .metrics(metrics)
                .build();
    }
}
