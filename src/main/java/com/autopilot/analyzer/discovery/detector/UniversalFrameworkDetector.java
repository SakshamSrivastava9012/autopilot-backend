package com.autopilot.analyzer.discovery.detector;

import com.autopilot.analyzer.discovery.model.ServiceCandidate;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Pluggable framework detector interface.
 * Detectors evaluate directory markers and file content independent of folder naming conventions.
 */
public interface UniversalFrameworkDetector {

    /**
     * Unique identifier for this framework detector.
     */
    String getDetectorName();

    /**
     * Returns true if the directory contains structural markers matching this framework.
     */
    boolean supports(Path directory, Path repositoryRoot);

    /**
     * Analyzes directory contents and produces a ServiceCandidate with confidence score.
     */
    Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot);
}
