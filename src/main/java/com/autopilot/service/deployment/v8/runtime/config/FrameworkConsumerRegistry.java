package com.autopilot.service.deployment.v8.runtime.config;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class FrameworkConsumerRegistry {

    private final List<RuntimeConfigurationConsumer> consumers;

    public FrameworkConsumerRegistry(List<RuntimeConfigurationConsumer> consumers) {
        this.consumers = consumers;
    }

    public RuntimeConfigurationConsumer getConsumer(String framework) {
        if (framework == null || framework.isBlank()) {
            return getFallbackConsumer();
        }
        return consumers.stream()
                .filter(c -> c.supports(framework))
                .findFirst()
                .orElseGet(this::getFallbackConsumer);
    }

    private RuntimeConfigurationConsumer getFallbackConsumer() {
        return consumers.stream()
                .filter(c -> c instanceof FallbackRuntimeConfigurationConsumer)
                .findFirst()
                .orElseGet(() -> new FallbackRuntimeConfigurationConsumer(null));
    }
}
