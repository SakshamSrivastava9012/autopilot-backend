package com.deployrix.engine.v2.orchestrator;

import com.deployrix.engine.v2.model.RepositoryContext;
import com.deployrix.engine.v2.plugin.FrameworkPlugin;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;

public class PluginRegistry {

    private final List<FrameworkPlugin> plugins = new ArrayList<>();

    public PluginRegistry() {
        // Load dynamically via SPI
        ServiceLoader.load(FrameworkPlugin.class).forEach(plugins::add);

        // Fallback: manually register built-in plugins if none are loaded via SPI
        if (plugins.isEmpty()) {
            plugins.add(new com.deployrix.engine.v2.impl.react.ReactPlugin());
            plugins.add(new com.deployrix.engine.v2.impl.go.GoPlugin());
        }

        // Sort by detector priority descending
        plugins.sort(Comparator.comparingInt((FrameworkPlugin p) -> p.getDetector().priority()).reversed());
    }

    public void registerPlugin(FrameworkPlugin plugin) {
        plugins.add(plugin);
        plugins.sort(Comparator.comparingInt((FrameworkPlugin p) -> p.getDetector().priority()).reversed());
    }

    public List<FrameworkPlugin> getPlugins() {
        return List.copyOf(plugins);
    }

    public FrameworkPlugin findPlugin(RepositoryContext context) {
        return plugins.stream()
            .filter(p -> p.getDetector().detect(context))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No matching framework plugin discovered for repository: " + context.repositoryId()));
    }
}
