package com.autopilot.analyzer.discovery.engine;

import com.autopilot.analyzer.discovery.detector.UniversalFrameworkDetector;
import com.autopilot.analyzer.discovery.model.DiscoveryReport;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import com.autopilot.analyzer.discovery.scanner.RepositoryScanner;
import com.autopilot.analyzer.identity.CanonicalServiceIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Universal Repository Discovery Engine.
 * Walks workspace directories recursively, executes framework detectors, resolves candidate conflicts,
 * generates CSIS serviceId, and produces DiscoveryReport.
 */
@Component
public class RepositoryDiscoveryEngine {

    private final RepositoryScanner scanner;
    private final List<UniversalFrameworkDetector> detectors;
    private final CanonicalServiceIdGenerator idGenerator;

    @Autowired
    public RepositoryDiscoveryEngine(RepositoryScanner scanner,
                                       List<UniversalFrameworkDetector> detectors,
                                       CanonicalServiceIdGenerator idGenerator) {
        this.scanner = scanner;
        this.detectors = detectors != null ? detectors : Collections.emptyList();
        this.idGenerator = idGenerator != null ? idGenerator : new CanonicalServiceIdGenerator();
    }

    public DiscoveryReport discover(Path repositoryRoot) {
        if (repositoryRoot == null) {
            return DiscoveryReport.builder()
                    .visitedDirectoriesCount(0)
                    .ignoredDirectoriesCount(0)
                    .detectedServices(Collections.emptyList())
                    .logs(List.of("Error: null repositoryRoot"))
                    .build();
        }

        Path normRoot = repositoryRoot.toAbsolutePath().normalize();
        RepositoryScanner.ScanResult scanResult = scanner.scan(normRoot);

        List<String> logs = new ArrayList<>();
        logs.add("🚀 Universal Repository Discovery Engine initialized.");
        logs.add("Scanned " + scanResult.getVisitedCount() + " directories, ignored " + scanResult.getIgnoredCount() + " directories.");

        Map<Path, List<ServiceCandidate>> candidatesByDir = new HashMap<>();

        // Evaluate detectors for each directory
        for (Path dir : scanResult.getVisitedDirectories()) {
            for (UniversalFrameworkDetector detector : detectors) {
                if (detector.supports(dir, normRoot)) {
                    Optional<ServiceCandidate> candOpt = detector.detect(dir, normRoot);
                    if (candOpt.isPresent()) {
                        candidatesByDir.computeIfAbsent(dir, k -> new ArrayList<>()).add(candOpt.get());
                    }
                }
            }
        }

        List<ServiceCandidate> resolvedCandidates = new ArrayList<>();

        // Conflict Resolution for multiple detectors matching the SAME root
        for (Map.Entry<Path, List<ServiceCandidate>> entry : candidatesByDir.entrySet()) {
            Path dir = entry.getKey();
            List<ServiceCandidate> matches = entry.getValue();

            if (matches.size() == 1) {
                resolvedCandidates.add(matches.get(0));
            } else if (matches.size() > 1) {
                // Sort by confidence descending
                matches.sort((c1, c2) -> Integer.compare(c2.getConfidence(), c1.getConfidence()));
                ServiceCandidate winner = matches.get(0);
                List<String> runnersUp = matches.subList(1, matches.size()).stream()
                        .map(c -> c.getFramework() + " (" + c.getConfidence() + "%)")
                        .collect(Collectors.toList());

                logs.add("⚡ Conflict Resolution at [" + normRoot.relativize(dir) + "]: Winner "
                        + winner.getFramework() + " (" + winner.getConfidence() + "%) selected over " + runnersUp);

                Map<String, String> meta = new HashMap<>(winner.getMetadata());
                meta.put("conflictRunnersUp", String.join(", ", runnersUp));

                ServiceCandidate winnerWithMeta = winner.toBuilder().metadata(meta).build();
                resolvedCandidates.add(winnerWithMeta);
            }
        }

        // Subfolder deduplication (If parent is a service and a child is detected only due to nested asset, filter child)
        List<ServiceCandidate> finalCandidates = pruneOverlappingCandidates(resolvedCandidates, logs);

        // Generate CSIS canonical serviceId and human readable displayName for each service candidate
        List<ServiceCandidate> candidatesWithIdentity = finalCandidates.stream().map(cand -> {
            String relPath = normRoot.relativize(cand.getServiceRoot()).toString();
            if (relPath.isEmpty()) relPath = ".";

            String generatedId = idGenerator.generateServiceId(
                    normRoot.toString(),
                    relPath,
                    cand.getFramework(),
                    cand.getLanguage(),
                    cand.getStartCommand()
            );

            // Compute human readable display name from directory basename or framework
            String folderName = cand.getServiceRoot().getFileName() != null ? cand.getServiceRoot().getFileName().toString() : cand.getFramework();
            if (folderName.equals(".") || folderName.isEmpty()) {
                folderName = cand.getFramework();
            }

            return cand.toBuilder()
                    .serviceId(generatedId)
                    .displayName(folderName)
                    .build();
        }).collect(Collectors.toList());

        for (ServiceCandidate sc : candidatesWithIdentity) {
            logs.add("✅ Discovered Service: ID=" + sc.getServiceId() + ", DisplayName=" + sc.getDisplayName()
                    + ", Framework=" + sc.getFramework() + ", Confidence=" + sc.getConfidence() + "%");
        }

        return DiscoveryReport.builder()
                .visitedDirectoriesCount(scanResult.getVisitedCount())
                .ignoredDirectoriesCount(scanResult.getIgnoredCount())
                .detectedServices(candidatesWithIdentity)
                .logs(logs)
                .build();
    }

    private List<ServiceCandidate> pruneOverlappingCandidates(List<ServiceCandidate> candidates, List<String> logs) {
        if (candidates.size() <= 1) return candidates;

        // Sort by path length ascending
        candidates.sort(Comparator.comparingInt(c -> c.getServiceRoot().getNameCount()));

        List<ServiceCandidate> pruned = new ArrayList<>();
        for (ServiceCandidate cand : candidates) {
            boolean isRedundantSubdir = false;
            for (ServiceCandidate existing : pruned) {
                if (cand.getServiceRoot().startsWith(existing.getServiceRoot()) && !cand.getServiceRoot().equals(existing.getServiceRoot())) {
                    // Check if framework is same or if it's internal source directory
                    if (cand.getFramework().equalsIgnoreCase(existing.getFramework())) {
                        isRedundantSubdir = true;
                        logs.add("ℹ️ Pruned duplicate nested candidate at " + cand.getServiceRoot() + " (parent " + existing.getServiceRoot() + ")");
                        break;
                    }
                }
            }
            if (!isRedundantSubdir) {
                pruned.add(cand);
            }
        }
        return pruned;
    }
}
