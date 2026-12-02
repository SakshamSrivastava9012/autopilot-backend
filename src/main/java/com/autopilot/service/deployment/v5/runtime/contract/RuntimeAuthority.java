package com.autopilot.service.deployment.v5.runtime.contract;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeAuthority {
    private static final ThreadLocal<Boolean> globalBuildCompleted = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Map<String, Boolean>> serviceBuildCompleted = ThreadLocal.withInitial(ConcurrentHashMap::new);

    private RuntimeAuthority() {}

    public static void setBuildCompleted(boolean completed) {
        globalBuildCompleted.set(completed);
    }

    public static void setBuildCompleted(String serviceId, boolean completed) {
        if (serviceId != null && !serviceId.trim().isEmpty()) {
            serviceBuildCompleted.get().put(serviceId, completed);
        }
    }

    public static boolean isBuildCompleted() {
        return globalBuildCompleted.get();
    }

    public static boolean isBuildCompleted(String serviceId) {
        if (globalBuildCompleted.get()) {
            return true;
        }
        if (serviceId == null || serviceId.trim().isEmpty()) {
            return false;
        }
        return serviceBuildCompleted.get().getOrDefault(serviceId, false);
    }

    public static void clear() {
        globalBuildCompleted.remove();
        serviceBuildCompleted.remove();
    }
}
