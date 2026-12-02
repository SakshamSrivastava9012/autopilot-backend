package com.autopilot.service.deployment.intelligence.v5.detector.impl;

import com.autopilot.service.deployment.intelligence.v5.detector.DetectorResultV5;
import com.autopilot.service.deployment.intelligence.v5.detector.RepositoryDetector;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Detects database and external service dependencies from configuration files.
 * Detection only — never provisions or connects.
 */
@Component
public class DependencyDetectorV5 implements RepositoryDetector {
    @Override public String name() { return "DependencyDetector"; }
    @Override public String version() { return "5.0.0"; }

    @Override
    public List<DetectorResultV5> detect(String repositoryPath) {
        List<DetectorResultV5> results = new ArrayList<>();
        File root = new File(repositoryPath);
        Path rootPath = root.toPath();

        // Track sqlite indicators using final array wrappers to be safe within the lambda expression
        final boolean[] sqliteDetected = new boolean[]{false};
        final String[] bestSqlitePath = new String[]{null};
        final double[] sqliteConfidence = new double[]{0.0};
        final String[] sqliteProvenance = new String[]{null};
        final List<String> sqliteEvidence = new ArrayList<>();

        // Spring Boot datasource detection
        if (new File(root, "application.properties").exists() || new File(root, "application.yml").exists()
                || new File(root, "src/main/resources/application.properties").exists()
                || new File(root, "src/main/resources/application.yml").exists()) {
            results.add(DetectorResultV5.builder()
                    .detectorName(name()).category("DEPENDENCY").key("DATABASE")
                    .value("detected_from_spring_config").confidence(0.80).provenance("application.yml / application.properties")
                    .evidence(Arrays.asList("Spring datasource configuration file exists")).build());
        }

        // .env based detection
        for (String envFile : new String[]{".env", ".env.local", ".env.production"}) {
            if (new File(root, envFile).exists()) {
                results.add(DetectorResultV5.builder()
                        .detectorName(name()).category("ENV_SOURCE").key(envFile)
                        .confidence(0.90).provenance(envFile)
                        .evidence(Arrays.asList("Environment file '" + envFile + "' found")).build());
            }
        }

        // Docker Compose dependency detection
        if (new File(root, "docker-compose.yml").exists() || new File(root, "compose.yaml").exists()) {
            results.add(DetectorResultV5.builder()
                    .detectorName(name()).category("DEPENDENCY").key("COMPOSE_SERVICES")
                    .confidence(0.85).provenance("docker-compose.yml / compose.yaml")
                    .evidence(Arrays.asList("Compose file may define database and cache services")).build());
        }

        // Walk workspace to find SQLite database files and scan configs
        try {
            if (root.exists()) {
                Files.walk(rootPath)
                        .filter(Files::isRegularFile)
                        .filter(p -> !p.toString().contains("node_modules"))
                        .filter(p -> !p.toString().contains(".git/"))
                        .forEach(path -> {
                            String filename = path.getFileName().toString().toLowerCase();
                            String relPath = rootPath.relativize(path).toString();

                            // 1. Physical file detection (db.sqlite3, database.sqlite, storage/database.sqlite, app.db, data/database.sqlite, etc.)
                            if (filename.endsWith(".sqlite") || filename.endsWith(".sqlite3") || filename.endsWith(".db")) {
                                if (filename.contains("sqlite") || filename.equals("app.db") || filename.endsWith(".db")) {
                                    double confidence = 0.95;
                                    if (filename.equals("db.sqlite3") || filename.equals("database.sqlite")) {
                                        confidence = 0.98; // Highest confidence for standard names
                                    }
                                    sqliteEvidence.add("Physical SQLite database file found: " + relPath);
                                    sqliteDetected[0] = true;
                                    // Choose the best/highest confidence database path
                                    if (sqliteConfidence[0] < confidence) {
                                        sqliteConfidence[0] = confidence;
                                        bestSqlitePath[0] = relPath;
                                        sqliteProvenance[0] = relPath;
                                    }
                                }
                            }

                            // 2. Scan file contents for SQLite URI patterns or configuration keys (under 1MB)
                            try {
                                if (Files.size(path) <= 1_000_000) {
                                    String content = Files.readString(path);
                                    if (content.contains("sqlite://") || content.contains("sqlite3://") || content.contains("jdbc:sqlite:")) {
                                        sqliteDetected[0] = true;
                                        sqliteEvidence.add("SQLite connection URI pattern found in " + relPath);
                                        if (sqliteConfidence[0] < 0.90) {
                                            sqliteConfidence[0] = 0.90;
                                            sqliteProvenance[0] = relPath;
                                        }
                                    }
                                    if (content.contains("django.db.backends.sqlite3") ||
                                            (content.contains("sqlite") && filename.equals("settings.py")) ||
                                            (content.contains("sqlite") && (filename.endsWith(".properties") || filename.endsWith(".yml") || filename.endsWith(".yaml") || filename.equals(".env")))) {
                                        sqliteDetected[0] = true;
                                        sqliteEvidence.add("SQLite configuration keys or backend driver found in " + relPath);
                                        if (sqliteConfidence[0] < 0.85) {
                                            sqliteConfidence[0] = 0.85;
                                            sqliteProvenance[0] = relPath;
                                        }
                                    }
                                }
                            } catch (Exception ignored) {}
                        });
            }
        } catch (Exception e) {
            System.err.println("⚠️ SQLite detection walk failed: " + e.getMessage());
        }

        if (sqliteDetected[0]) {
            // Default path if no physical file was found but config indicates sqlite
            if (bestSqlitePath[0] == null) {
                bestSqlitePath[0] = "data/database.sqlite"; // Default fallback structure
            }
            results.add(DetectorResultV5.builder()
                    .detectorName(name())
                    .category("DEPENDENCY")
                    .key("sqlite")
                    .value(bestSqlitePath[0])
                    .confidence(sqliteConfidence[0] > 0 ? sqliteConfidence[0] : 0.85)
                    .provenance(sqliteProvenance[0] != null ? sqliteProvenance[0] : "detected_from_source_code")
                    .evidence(sqliteEvidence)
                    .build());
        }

        return results;
    }
}
