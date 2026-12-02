package com.autopilot;

import com.autopilot.service.deployment.v5.runtime.startup.FrameworkIdentityViolationException;
import com.autopilot.service.deployment.v5.runtime.startup.FrameworkIdentityValidator;
import com.autopilot.service.deployment.v5.runtime.startup.InvalidProcessLaunchSpecificationException;
import com.autopilot.service.deployment.v5.runtime.startup.ProcessLaunchSpec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ProcessLaunchAndFrameworkIdentityRegressionTest {

    @Test
    @DisplayName("ProcessLaunchSpec — Valid specifications are accepted")
    void testValidProcessLaunchSpecification() {
        List<String> command = Arrays.asList("python", "manage.py", "runserver");
        Map<String, String> env = new HashMap<>();
        env.put("DJANGO_SETTINGS_MODULE", "backend.settings");
        env.put("PORT", "8000");

        ProcessLaunchSpec spec = new ProcessLaunchSpec(command, env, "/app", false);
        assertEquals("python", spec.getCommand().get(0));
        assertEquals(3, spec.getCommand().size());
        assertEquals("backend.settings", spec.getEnvironment().get("DJANGO_SETTINGS_MODULE"));
        assertFalse(spec.isUseShell());
    }

    @Test
    @DisplayName("ProcessLaunchSpec — Reject first command token containing '='")
    void testRejectFirstTokenContainingEquals() {
        List<String> command = Arrays.asList("DJANGO_SETTINGS_MODULE=backend.settings", "python", "manage.py");
        Map<String, String> env = new HashMap<>();

        InvalidProcessLaunchSpecificationException ex = assertThrows(
            InvalidProcessLaunchSpecificationException.class,
            () -> new ProcessLaunchSpec(command, env, "/app", false)
        );
        assertTrue(ex.getMessage().contains("First command token contains '='"));
    }

    @Test
    @DisplayName("ProcessLaunchSpec — fromCommandString parses leading environment variables")
    void testFromCommandStringParsesLeadingEnvVars() {
        String cmdStr = "DJANGO_SETTINGS_MODULE=backend.settings PORT=8000 python manage.py runserver";
        Map<String, String> env = new HashMap<>();
        env.put("ORIGINAL_VAR", "yes");

        ProcessLaunchSpec spec = ProcessLaunchSpec.fromCommandString(cmdStr, env, "/app", false);
        assertEquals("python", spec.getCommand().get(0));
        assertEquals("manage.py", spec.getCommand().get(1));
        assertEquals("runserver", spec.getCommand().get(2));
        assertEquals(3, spec.getCommand().size());
        assertEquals("backend.settings", spec.getEnvironment().get("DJANGO_SETTINGS_MODULE"));
        assertEquals("8000", spec.getEnvironment().get("PORT"));
        assertEquals("yes", spec.getEnvironment().get("ORIGINAL_VAR"));
    }

    @Test
    @DisplayName("ProcessLaunchSpec — Reject empty command list")
    void testRejectEmptyCommandList() {
        List<String> command = Collections.emptyList();
        Map<String, String> env = new HashMap<>();

        assertThrows(
            InvalidProcessLaunchSpecificationException.class,
            () -> new ProcessLaunchSpec(command, env, "/app", false)
        );
    }

    @Test
    @DisplayName("ProcessLaunchSpec — Reject environment variable assignment inside command")
    void testRejectEnvVarInsideCommand() {
        List<String> command = Arrays.asList("python", "manage.py", "runserver", "DB_HOST=localhost");
        Map<String, String> env = new HashMap<>();

        InvalidProcessLaunchSpecificationException ex = assertThrows(
            InvalidProcessLaunchSpecificationException.class,
            () -> new ProcessLaunchSpec(command, env, "/app", false)
        );
        assertTrue(ex.getMessage().contains("Environment variable assignment appears inside command"));
    }

    @Test
    @DisplayName("FrameworkIdentityValidator — Reject mismatched frameworks")
    void testFrameworkIdentityMismatch() {
        assertThrows(
            FrameworkIdentityViolationException.class,
            () -> FrameworkIdentityValidator.verifyFrameworkIdentity(
                "django", "spring_boot", "django", "django", "django"
            )
        );

        assertThrows(
            FrameworkIdentityViolationException.class,
            () -> FrameworkIdentityValidator.verifyFrameworkIdentity(
                "fastapi", "fastapi", "express", "fastapi", "fastapi"
            )
        );
    }

    @Test
    @DisplayName("FrameworkIdentityValidator — Accept matching/normalized frameworks")
    void testFrameworkIdentityMatch() {
        // Test normalization matching
        assertDoesNotThrow(() ->
            FrameworkIdentityValidator.verifyFrameworkIdentity(
                "spring-boot", "spring_boot", "SpringBoot", "spring", "spring_boot"
            )
        );

        assertDoesNotThrow(() ->
            FrameworkIdentityValidator.verifyFrameworkIdentity(
                "django", "django", "django", "django", "django"
            )
        );
    }
}
