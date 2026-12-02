package com.autopilot.analyzer.discovery.scanner;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

/**
 * Recursively scans the entire workspace repository tree.
 * Ignores only system build/cache/git directories without stopping early.
 */
@Component
public class RepositoryScanner {

    private static final Set<String> IGNORED_DIRECTORY_NAMES = Set.of(
            ".git",
            "node_modules",
            "target",
            "build",
            "dist",
            ".venv",
            "venv",
            ".idea",
            ".next",
            ".gradle",
            ".mvn",
            "out",
            ".cache",
            ".nx",
            ".docker",
            ".github",
            ".antigravity",
            ".generated",
            "generated",
            "artifacts",
            ".artifacts",
            "tmp",
            ".tmp",
            "temp",
            ".terraform",
            "terraform",
            "deployments",
            ".deployments",
            "runtime",
            ".runtime",
            "scratch"
    );

    private static final Set<String> IGNORED_FILE_NAMES = Set.of(
            "dockerfile.generated",
            "docker-compose.generated.yml",
            "nginx.conf",
            "deployment-manifest.json",
            "deployed-services.json",
            "container-metadata.json",
            "runtime-metadata.json",
            "terraform.tfstate",
            "docker-inspect.json",
            "docker-ps.json"
    );

    public ScanResult scan(Path repositoryRoot) {
        if (repositoryRoot == null || !Files.exists(repositoryRoot)) {
            return new ScanResult(Collections.emptyList(), 0, 0);
        }

        List<Path> visitedDirectories = new ArrayList<>();
        int[] visitedCount = new int[]{0};
        int[] ignoredCount = new int[]{0};

        try {
            Files.walkFileTree(repositoryRoot.toAbsolutePath().normalize(), new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    String name = dir.getFileName() != null ? dir.getFileName().toString() : "";
                    if (IGNORED_DIRECTORY_NAMES.contains(name.toLowerCase())) {
                        ignoredCount[0]++;
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    visitedCount[0]++;
                    visitedDirectories.add(dir);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String fileName = file.getFileName() != null ? file.getFileName().toString().toLowerCase() : "";
                    if (IGNORED_FILE_NAMES.contains(fileName) || fileName.contains(".generated.") || fileName.endsWith(".manifest.json")) {
                        return FileVisitResult.CONTINUE;
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            // Log or handle scan exception gracefully
        }

        return new ScanResult(visitedDirectories, visitedCount[0], ignoredCount[0]);
    }

    public static class ScanResult {
        private final List<Path> visitedDirectories;
        private final int visitedCount;
        private final int ignoredCount;

        public ScanResult(List<Path> visitedDirectories, int visitedCount, int ignoredCount) {
            this.visitedDirectories = visitedDirectories;
            this.visitedCount = visitedCount;
            this.ignoredCount = ignoredCount;
        }

        public List<Path> getVisitedDirectories() {
            return visitedDirectories;
        }

        public int getVisitedCount() {
            return visitedCount;
        }

        public int getIgnoredCount() {
            return ignoredCount;
        }
    }
}
