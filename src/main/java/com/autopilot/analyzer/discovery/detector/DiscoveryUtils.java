package com.autopilot.analyzer.discovery.detector;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Common file system & pattern matching utilities for framework detectors.
 */
public final class DiscoveryUtils {

    private DiscoveryUtils() {}

    public static boolean hasFile(Path dir, String fileName) {
        if (dir == null || fileName == null) return false;
        Path file = dir.resolve(fileName);
        return Files.isRegularFile(file);
    }

    public static boolean hasAnyFile(Path dir, String... fileNames) {
        if (dir == null || fileNames == null) return false;
        for (String fn : fileNames) {
            if (hasFile(dir, fn)) return true;
        }
        return false;
    }

    public static boolean fileContains(Path dir, String fileName, String searchString) {
        if (!hasFile(dir, fileName) || searchString == null) return false;
        Path file = dir.resolve(fileName);
        try {
            String content = Files.readString(file);
            return content.toLowerCase().contains(searchString.toLowerCase());
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean hasDirectory(Path dir, String subDirName) {
        if (dir == null || subDirName == null) return false;
        Path sub = dir.resolve(subDirName);
        return Files.isDirectory(sub);
    }

    public static boolean packageJsonHasDependency(Path dir, String depName) {
        if (!hasFile(dir, "package.json") || depName == null) return false;
        return fileContains(dir, "package.json", "\"" + depName.toLowerCase() + "\"");
    }

    public static boolean hasMatchingFileInTree(Path dir, String fileName, int maxDepth) {
        if (dir == null || !Files.isDirectory(dir)) return false;
        try (Stream<Path> stream = Files.walk(dir, maxDepth)) {
            return stream.anyMatch(p -> p.getFileName() != null && p.getFileName().toString().equals(fileName));
        } catch (Exception e) {
            return false;
        }
    }
}
