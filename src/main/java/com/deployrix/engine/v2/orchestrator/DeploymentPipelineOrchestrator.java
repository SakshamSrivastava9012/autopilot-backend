package com.deployrix.engine.v2.orchestrator;

import com.deployrix.engine.v2.model.RepositoryContext;
import com.deployrix.engine.v2.model.RuntimeSpec;
import com.deployrix.engine.v2.plugin.FrameworkPlugin;

public class DeploymentPipelineOrchestrator {

    private final PluginRegistry pluginRegistry;

    public DeploymentPipelineOrchestrator(PluginRegistry pluginRegistry) {
        this.pluginRegistry = pluginRegistry;
    }

    public DeploymentResult executeDeployment(RepositoryContext context) {
        System.out.println("🚀 Initializing Deployrix V2 pipeline for repository: " + context.repositoryId());

        // 1. Detection Phase
        FrameworkPlugin plugin = pluginRegistry.findPlugin(context);
        System.out.println("🎯 Discovered framework plugin: " + plugin.getFrameworkId());

        // 2. Resolution Phase
        RuntimeSpec spec = plugin.getRuntimeResolver().resolve(context);
        System.out.println("⚙️ Resolved RuntimeSpec: " + spec.runtimeType() + " | " + spec.dockerStrategy());

        // 3. Container Generation Phase
        String dockerfile = plugin.getDockerGenerator().generateDockerfile(spec);
        System.out.println("📦 Generated Dockerfile:\n" + dockerfile);

        // 4. Health Strategy Mapping
        var healthStrategy = plugin.getHealthStrategy();
        System.out.println("📡 Mapped Health Command: " + healthStrategy.getHealthCommand(spec));

        return new DeploymentResult(
            context.repositoryId(),
            plugin.getFrameworkId(),
            spec,
            dockerfile,
            true
        );
    }

    public record DeploymentResult(
        String repositoryId,
        String frameworkId,
        RuntimeSpec spec,
        String generatedDockerfile,
        boolean success
    ) {}
}
