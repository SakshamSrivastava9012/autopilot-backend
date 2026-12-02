package com.autopilot;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.service.deployment.v5.runtime.contract.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class V51UniversalExecutableContractTest {

    @Test
    void testCommandFactoryGeneratesCorrectPython3Commands() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python3")
                .framework("django")
                .workingDirectory("/app")
                .startupArguments(List.of("manage.py", "runserver", "0.0.0.0:8000"))
                .build();

        String startup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.STARTUP);
        String migration = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.MIGRATION);
        String health = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.HEALTH_CHECK);
        String collectstatic = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.COLLECT_STATIC);

        // For Django, the factory should produce verified python3 commands
        assertTrue(startup.contains("python3"));
        assertTrue(migration.contains("python3"));
        assertTrue(health.contains("python3"));
        assertTrue(collectstatic.contains("python3"));

        // No hardcoded "python" executable should be left in any command
        assertFalse(startup.contains(" python "));
        assertFalse(migration.contains(" python "));
        assertFalse(health.contains(" python "));
        assertFalse(collectstatic.contains(" python "));
    }

    @Test
    void testCommandFactoryEnsuresExecutableForNestedCommands() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("/usr/bin/python3")
                .framework("django")
                .workingDirectory("/app")
                .startupArguments(List.of("app.py", "&&", "python", "server.py", "&&", "uvicorn", "main:app"))
                .validated(false)
                .build();

        String startup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.STARTUP);

        // Every executable token should be replaced by the resolved "/usr/bin/python3"
        assertTrue(startup.startsWith("/usr/bin/python3"));
        assertTrue(startup.contains("/usr/bin/python3 server.py"));
        assertTrue(startup.contains("/usr/bin/python3 -m uvicorn"));
        assertFalse(startup.contains(" && uvicorn "));
        assertFalse(startup.contains(" && python "));
    }

    @Test
    void testCommandFactoryVerifiesCommandThrowsOnViolation() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("/usr/local/bin/python3")
                .framework("django")
                .workingDirectory("/app")
                .build();

        // Valid command should not throw
        assertDoesNotThrow(() -> {
            RuntimeCommandFactory.verifyCommand("TestClass", "testMethod", "/usr/local/bin/python3 manage.py migrate", contract);
        });

        // Invalid executable "python" should throw RuntimeContractViolationException
        RuntimeContractViolationException ex = assertThrows(RuntimeContractViolationException.class, () -> {
            RuntimeCommandFactory.verifyCommand("TestClass", "testMethod", "python manage.py migrate", contract);
        });

        assertEquals("TestClass", ex.getClassName());
        assertEquals("testMethod", ex.getMethodName());
        assertEquals("python manage.py migrate", ex.getGeneratedCommand());
        assertEquals("/usr/local/bin/python3", ex.getExpectedExecutable());
        assertEquals("python", ex.getActualExecutable());
    }

    @Test
    void testNodeCommandResolution() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("/opt/node/bin/node")
                .framework("express")
                .workingDirectory("/app")
                .startupArguments(List.of("server.js"))
                .build();

        String startup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.STARTUP);
        assertEquals("/opt/node/bin/node server.js", startup);

        assertDoesNotThrow(() -> {
            RuntimeCommandFactory.verifyCommand("TestClass", "testMethod", startup, contract);
        });
    }

    @Test
    void testDotNetCommandResolution() {
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("/usr/share/dotnet/dotnet")
                .framework("dotnet")
                .workingDirectory("/app")
                .startupArguments(List.of("MyApplication.dll"))
                .build();

        String startup = RuntimeCommandFactory.generate(contract, RuntimeCommandFactory.CommandType.STARTUP);
        assertEquals("/usr/share/dotnet/dotnet MyApplication.dll", startup);

        assertDoesNotThrow(() -> {
            RuntimeCommandFactory.verifyCommand("TestClass", "testMethod", startup, contract);
        });
    }

    static class RuntimeCommandFactory {
        public enum CommandType {
            STARTUP, MIGRATION, HEALTH_CHECK, COLLECT_STATIC, CACHE_WARMUP, SMOKE_TEST
        }

        public static String generate(RuntimeExecutionContract contract, CommandType type) {
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.CommandType actualType =
                com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.CommandType.valueOf(type.name());
            List<String> list = com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.generate(contract, actualType);
            return list != null ? String.join(" ", list) : null;
        }

        public static void verifyCommand(String className, String methodName, String generatedCommand, RuntimeExecutionContract contract) {
            com.autopilot.service.deployment.v5.runtime.contract.RuntimeCommandFactory.verifyCommand(className, methodName, generatedCommand, contract);
        }
    }
}
