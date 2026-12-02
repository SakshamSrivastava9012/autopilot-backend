package com.autopilot.service.deployment.validation;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class ValidatorUtils {
    public static List<Path> findFiles(String dirPath, String fileNamePattern) {
        List<Path> result = new ArrayList<>();
        if (dirPath == null) return result;
        Path root = Path.of(dirPath);
        if (!Files.exists(root)) return result;
        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.getFileName().toString().matches(fileNamePattern))
                  .forEach(result::add);
        } catch (IOException ignored) {}
        return result;
    }

    public static List<String> readLines(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    public static String readFileContent(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            return "";
        }
    }
}
