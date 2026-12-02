package com.autopilot.service.deployment.v5.runtime.compatibility;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UniversalServerRenderedCompatibilityEngineTest {

    @Test
    void testBuildRuntimeEnvironmentFromContract() {
        RuntimeCompatibilityContract contract = RuntimeCompatibilityContract.builder()
                .deploymentId("dep-999")
                .basePath("/app-999")
                .proxyBehavior(RuntimeCompatibilityContract.ProxyBehavior.builder()
                        .requiresScriptNameInject(true)
                        .supportedCapabilities(Set.of(
                                RuntimeCompatibilityContract.RuntimeCapability.FORCE_SCRIPT_NAME,
                                RuntimeCompatibilityContract.RuntimeCapability.APPLICATION_ROOT,
                                RuntimeCompatibilityContract.RuntimeCapability.ROOT_PATH
                        ))
                        .build())
                .staticBehavior(RuntimeCompatibilityContract.StaticBehavior.builder()
                        .handlesStaticViaFinders(true)
                        .build())
                .mediaBehavior(RuntimeCompatibilityContract.MediaBehavior.builder().build())
                .build();

        UniversalServerRenderedCompatibilityEngine engine = new UniversalServerRenderedCompatibilityEngine();
        Map<String, String> env = engine.buildRuntimeEnvironment(contract);

        assertEquals("/app-999", env.get("SCRIPT_NAME"));
        assertEquals("/app-999", env.get("BASE_PATH"));
        assertEquals("/app-999", env.get("X_FORWARDED_PREFIX"));
        assertEquals("/app-999", env.get("FORCE_SCRIPT_NAME"));
        assertEquals("/app-999", env.get("APPLICATION_ROOT"));
        assertEquals("/app-999", env.get("ROOT_PATH"));

        assertEquals("/app-999/static/", env.get("STATIC_URL"));
        assertEquals("/app-999/media/", env.get("MEDIA_URL"));
        assertEquals("True", env.get("WHITENOISE_USE_FINDERS"));
    }
}
