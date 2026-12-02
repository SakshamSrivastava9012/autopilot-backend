package com.autopilot.service.deployment.v5.runtime.preparation;

import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContract;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RuntimePreparationServiceTest {

    @Test
    void testFilesystemPreparationModule() {
        FilesystemPreparationModule module = new FilesystemPreparationModule();
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python")
                .workingDirectory("/app/src")
                .framework("django")
                .applicationRoot("/app/src")
                .build();

        assertTrue(module.supports(contract, null));

        StringBuilder sb = new StringBuilder();
        module.appendPrepareCommands(sb, contract, null);
        String result = sb.toString();

        assertTrue(result.contains("RUNNING_UID"));
        assertTrue(result.contains("chown -R"));
        assertTrue(result.contains("/app/src"));
    }

    @Test
    void testSQLitePreparationModule() {
        SQLitePreparationModule module = new SQLitePreparationModule();
        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python")
                .workingDirectory("/app/src")
                .framework("django")
                .applicationRoot("/app/src")
                .build();

        assertFalse(module.supports(contract, null));
        assertFalse(module.supports(contract, ""));
        assertTrue(module.supports(contract, "db.sqlite3"));

        StringBuilder sb = new StringBuilder();
        module.appendPrepareCommands(sb, contract, "db.sqlite3");
        String result = sb.toString();

        assertTrue(result.contains("mkdir -p /app/data"));
        assertTrue(result.contains("db.sqlite3"));
        assertTrue(result.contains("ln -sf"));
    }

    @Test
    void testRuntimePreparationService() {
        RuntimePreparationService service = new RuntimePreparationService(
                List.of(new FilesystemPreparationModule(), new SQLitePreparationModule())
        );

        RuntimeExecutionContract contract = RuntimeExecutionContract.builder()
                .resolvedExecutable("python")
                .workingDirectory("/app/src")
                .framework("django")
                .applicationRoot("/app/src")
                .build();

        String script = service.generatePrepareScript(contract, "db.sqlite3");

        assertTrue(script.startsWith("#!/bin/sh"));
        assertTrue(script.contains("Filesystem & Permissions Preparation Module"));
        assertTrue(script.contains("SQLite Database & Volume Preparation Module"));
    }
}
