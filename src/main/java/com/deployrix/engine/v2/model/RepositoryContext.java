package com.deployrix.engine.v2.model;

import java.io.File;
import java.util.Map;
import java.util.Optional;

public record RepositoryContext(
    String repositoryId,
    File workspaceRoot,
    Map<String, String> manifestProperties
) {
    public boolean fileExists(String relativePath) {
        return new File(workspaceRoot, relativePath).exists();
    }

    public Optional<String> readFileContent(String relativePath) {
        File file = new File(workspaceRoot, relativePath);
        if (!file.exists() || !file.isFile()) {
            return Optional.empty();
        }
        try {
            return Optional.of(java.nio.file.Files.readString(file.toPath()));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
