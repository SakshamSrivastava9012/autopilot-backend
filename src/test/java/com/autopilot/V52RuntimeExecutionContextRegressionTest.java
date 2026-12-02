package com.autopilot;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContextViolationException;
import com.autopilot.service.deployment.runtime.dependency.WaitEngine;
import com.autopilot.service.infrastructure.ec2.StatefulWaitEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

public class V52RuntimeExecutionContextRegressionTest {

    @Test
    @DisplayName("Valid runtimes and frameworks should pass validation")
    void testValidRuntimes() {
        String[] validFrameworks = {
            "django", "flask", "fastapi", "spring-boot", "laravel", "node", "go", "rust"
        };

        for (String fw : validFrameworks) {
            RuntimeExecutionContext context = new RuntimeExecutionContext(
                "container-123",
                "my-service-container",
                fw,
                "http",
                "/usr/bin/" + fw,
                "/app",
                "/app",
                "migrate",
                "start",
                "/health"
            );
            assertDoesNotThrow(context::validate, "Should be valid: " + fw);
        }
    }

    @Test
    @DisplayName("Corrupt framework names containing container/deployment/service/image/generated identifiers should fail validation")
    void testCorruptFrameworks() {
        String[] corruptFrameworks = {
            "autopilot-django-12345",
            "django_container",
            "service_db_postgres",
            "image-tag-latest",
            "generated-uuid-abc-123",
            "123e4567-e89b-12d3-a456-426614174000"
        };

        for (String fw : corruptFrameworks) {
            RuntimeExecutionContext context = new RuntimeExecutionContext(
                "container-123",
                "my-service-container",
                fw,
                "http",
                "/usr/bin/python",
                "/app",
                "/app",
                "migrate",
                "start",
                "/health"
            );
            assertThrows(RuntimeContextViolationException.class, context::validate,
                "Should fail validation because framework is corrupt: " + fw);
        }
    }

    @Test
    @DisplayName("Working directory and application root mismatch should fail validation")
    void testWorkingDirMismatch() {
        RuntimeExecutionContext context = new RuntimeExecutionContext(
            "container-123",
            "my-service-container",
            "django",
            "http",
            "/usr/bin/python",
            "/app/src",
            "/app",
            "migrate",
            "start",
            "/health"
        );
        assertThrows(RuntimeContextViolationException.class, context::validate,
            "Should fail validation because workingDirectory doesn't match applicationRoot");
    }

    @Test
    @DisplayName("WaitEngine constructor should reject null or corrupt contexts")
    void testWaitEngineValidation() {
        assertThrows(RuntimeContextViolationException.class, () -> new WaitEngine(null));

        RuntimeExecutionContext corruptContext = new RuntimeExecutionContext(
            "container-123",
            "my-service-container",
            "image-tag-latest",
            "http",
            "/usr/bin/python",
            "/app",
            "/app",
            "migrate",
            "start",
            "/health"
        );
        assertThrows(RuntimeContextViolationException.class, () -> new WaitEngine(corruptContext));
    }

    @Test
    @DisplayName("StatefulWaitEngine constructor should reject null or corrupt contexts")
    void testStatefulWaitEngineValidation() {
        assertThrows(RuntimeContextViolationException.class, () -> new StatefulWaitEngine(null));

        RuntimeExecutionContext corruptContext = new RuntimeExecutionContext(
            "container-123",
            "my-service-container",
            "image-tag-latest",
            "http",
            "/usr/bin/python",
            "/app",
            "/app",
            "migrate",
            "start",
            "/health"
        );
        assertThrows(RuntimeContextViolationException.class, () -> new StatefulWaitEngine(corruptContext));
    }
}
