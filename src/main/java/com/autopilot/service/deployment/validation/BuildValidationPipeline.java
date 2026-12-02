package com.autopilot.service.deployment.validation;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.contract.ContainerSelfVerificationEngine;
import com.autopilot.service.deployment.v5.runtime.contract.ContainerVerificationReport;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import com.autopilot.service.deployment.v5.runtime.startup.ExecutionContract;
import com.autopilot.service.deployment.v5.runtime.startup.ExecutionContractResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class BuildValidationPipeline {

    private final RuntimeExecutableDiscovery executableDiscovery;
    private final ExecutionContractResolver executionContractResolver;
    private final ContainerSelfVerificationEngine containerSelfVerificationEngine;

    public void validateAndPopulateContext(String imageName, ServiceConfig service, Map<String, Object> resolvedObjects) throws Exception {
        PipelineLogger.logEnter("BuildValidationPipeline", "validateAndPopulateContext", imageName, service, resolvedObjects);
        try {
            System.out.println("🔍 Running Build Validation Pipeline for image: " + imageName);

            // Resolve and validate ExecutionContract
            ExecutionContract executionContract = executionContractResolver.resolve(service);
            StageInvariantValidator.validate("Build Validation - ExecutionContract", executionContract);
            resolvedObjects.put("ExecutionContract_" + service.getServiceId(), executionContract);
            System.out.println("✅ Discovered and validated ExecutionContract for service: " + service.getServiceId());

            // Stage 2 Audit: Runtime Discovery BEFORE
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
                "Runtime Discovery",
                "BEFORE",
                service.getStartCommand(),
                service.getEntrypoint(),
                null,
                null,
                service.getServiceRoot(),
                service.getOriginalFramework() != null ? service.getOriginalFramework() : service.getFramework(),
                null,
                null,
                null
            );

            // 1. Run Executable Discovery
            RuntimeExecutableDiscovery.DiscoveryResult discoveryResult = executableDiscovery.discover(imageName, service);
            if (!discoveryResult.success) {
                String errorMsg = "Runtime executable discovery failed.\n" +
                        "Image inspected successfully.\n" +
                        discoveryResult.reason + "\n" +
                        "Deployment aborted.";
                throw new RuntimeException(errorMsg);
            }

            String resolvedExecutable = discoveryResult.resolvedExecutable;
            System.out.println("✅ Discovered executable: " + resolvedExecutable);

            // Store resolved executable in Context map
            resolvedObjects.put("resolvedRuntimeExecutable_" + service.getServiceId(), resolvedExecutable);

            // 2. Run docker image inspect to collect metadata
            String entrypoint = runInspect(imageName, "{{json .Config.Entrypoint}}");
            String cmd = runInspect(imageName, "{{json .Config.Cmd}}");
            String sizeStr = runInspect(imageName, "{{.Size}}");
            String workingDir = runInspect(imageName, "{{.Config.WorkingDir}}");
            String exposedPorts = runInspect(imageName, "{{json .Config.ExposedPorts}}");

            System.out.println("  • Size: " + sizeStr + " bytes");
            System.out.println("  • WorkingDir: " + workingDir);
            System.out.println("  • ExposedPorts: " + exposedPorts);

            // 3. Store collected metadata in Context map
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("Runtime", service.getLanguage());
            metadata.put("Entrypoint", entrypoint);
            metadata.put("Cmd", cmd);
            metadata.put("Size", sizeStr);
            metadata.put("WorkingDir", workingDir);
            metadata.put("ExposedPorts", exposedPorts);
            metadata.put("DetectedExecutable", resolvedExecutable);

            resolvedObjects.put("imageMetadata_" + service.getServiceId(), metadata);

            // Stage 2 Audit: Runtime Discovery AFTER
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
                "Runtime Discovery",
                "AFTER",
                service.getStartCommand(),
                entrypoint,
                cmd,
                resolvedExecutable,
                workingDir,
                service.getOriginalFramework() != null ? service.getOriginalFramework() : service.getFramework(),
                null,
                null,
                null
            );

            // 4. Validate Startup Contract
            if (resolvedExecutable == null || resolvedExecutable.isBlank()) {
                throw new RuntimeException("Startup contract cannot be satisfied: No runtime executable detected.");
            }

            // Stage 4 Audit: RuntimeExecutionContract BEFORE
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
                "RuntimeExecutionContract",
                "BEFORE",
                service.getStartCommand(),
                entrypoint,
                cmd,
                resolvedExecutable,
                workingDir,
                service.getOriginalFramework() != null ? service.getOriginalFramework() : service.getFramework(),
                null,
                null,
                null
            );

            // 5. Container Self-Verification — Universal Runtime Contract
            System.out.println("🔬 Running Container Self-Verification Engine...");
            ContainerVerificationReport report = containerSelfVerificationEngine.verify(imageName, service);
            System.out.println(report.toSummary());

            // Store contract and report
            RuntimeExecutionContract runtimeContract = report.getContract();
            PipelineLogger.dumpObject(runtimeContract, "Build Validation");
            PipelineLogger.dumpObject(report, "Build Validation");

            if (runtimeContract == null) {
                throw new com.autopilot.service.deployment.validation.DeploymentContractViolationException(
                    "BuildValidationPipeline", "RuntimeExecutionContract",
                    "Container verification failed, contract is uninitialized. Report verdict: " + report.getVerdict()
                );
            }

            StageInvariantValidator.validate("Build Validation - RuntimeExecutionContract", runtimeContract);

            com.autopilot.service.deployment.v5.runtime.contract.ImmutableDeploymentRuntime immutableRuntime =
                com.autopilot.service.deployment.v5.runtime.contract.ImmutableDeploymentRuntime.construct(report);
            if (immutableRuntime != null) {
                resolvedObjects.put("ImmutableDeploymentRuntime_" + service.getServiceId(), immutableRuntime);
                resolvedObjects.put("ImmutableDeploymentRuntime", immutableRuntime);
            }
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeAuthority.setBuildCompleted(service.getServiceId(), true);

            resolvedObjects.put("RuntimeExecutionContract_" + service.getServiceId(), runtimeContract);
            resolvedObjects.put("ContainerVerificationReport_" + service.getServiceId(), report);

            // Stage 4 Audit: RuntimeExecutionContract AFTER
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeContractAuditor.audit(
                "RuntimeExecutionContract",
                "AFTER",
                runtimeContract.getStartupCommand() != null ? String.join(" ", runtimeContract.getStartupCommand()) : null,
                runtimeContract.getResolvedEntrypoint() != null ? String.join(" ", runtimeContract.getResolvedEntrypoint()) : null,
                runtimeContract.getResolvedCmd() != null ? String.join(" ", runtimeContract.getResolvedCmd()) : null,
                runtimeContract.getResolvedExecutable(),
                runtimeContract.getWorkingDirectory(),
                runtimeContract.getFramework(),
                runtimeContract.getPreStartupCommands(),
                runtimeContract.getMigrationCommands(),
                runtimeContract.getPostStartupCommands()
            );
            runtimeContract.checkMutation("RuntimeExecutionContract");

            if (report.isFailed()) {
                throw new RuntimeException("Container Self-Verification FAILED for " + imageName
                        + ". Failed checks: " + report.getFailedCheckNames());
            }

            // Override resolved executable with contract-verified executable
            if (runtimeContract.getResolvedExecutable() != null) {
                resolvedObjects.put("resolvedRuntimeExecutable_" + service.getServiceId(),
                        runtimeContract.getResolvedExecutable());
                System.out.println("✅ Contract-verified executable: " + runtimeContract.getResolvedExecutable());
            }

            System.out.println("✅ Container Self-Verification " + report.getVerdict() + " for " + service.getServiceId());
            PipelineLogger.logExit("BuildValidationPipeline", "validateAndPopulateContext", null);
        } catch (Exception e) {
            System.err.println("Exception in BuildValidationPipeline.validateAndPopulateContext: " + e.getMessage());
            PipelineLogger.logExit("BuildValidationPipeline", "validateAndPopulateContext", e.getClass().getSimpleName());
            throw e;
        }
    }

    private String runInspect(String imageName, String format) {
        PipelineLogger.logEnter("BuildValidationPipeline", "runInspect", imageName, format);
        try {
            ProcessBuilder pb = new ProcessBuilder("bash", "-c",
                "docker inspect --format='" + format + "' " + imageName);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            p.waitFor();
            String result = line != null ? line.trim() : "";
            PipelineLogger.logExit("BuildValidationPipeline", "runInspect", result);
            return result;
        } catch (Exception e) {
            PipelineLogger.logExit("BuildValidationPipeline", "runInspect", "");
            return "";
        }
    }
}
