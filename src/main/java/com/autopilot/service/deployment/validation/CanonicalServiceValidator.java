package com.autopilot.service.deployment.validation;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.dto.DeploymentManifest;
import com.autopilot.dto.RouteDescriptor;
import com.autopilot.dto.ServiceDescriptor;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Canonical Service Identity System (CSIS) Validator.
 * Enforces architectural invariants:
 * 1. No duplicate service IDs inside a deployment context.
 * 2. No missing or blank service IDs.
 * 3. Valid dependency references pointing to known service IDs.
 * 4. Route descriptors targeting valid service IDs.
 * 5. Deployment manifest service descriptors containing valid canonical IDs.
 *
 * @since CSIS V5.4
 */
@Component
public class CanonicalServiceValidator {

    /**
     * Validates ServiceConfig instances discovered by RepoAnalyzerService.
     */
    public void validateServiceConfigs(String repositoryRoot, List<ServiceConfig> services) {
        if (services == null || services.isEmpty()) {
            throw new IllegalStateException("CSIS Validation Error: Service list cannot be empty for repo: " + repositoryRoot);
        }

        Set<String> seenIds = new HashSet<>();
        for (ServiceConfig s : services) {
            String serviceId = s.getServiceId();
            if (serviceId == null || serviceId.isBlank()) {
                throw new IllegalStateException("CSIS Validation Error: Missing serviceId for service with display name '" + s.getDisplayName() + "'");
            }
            if (!seenIds.add(serviceId)) {
                throw new IllegalStateException("CSIS Validation Error: Duplicate serviceId detected: '" + serviceId + "' for service '" + s.getDisplayName() + "'");
            }
        }

        // Validate dependencies reference valid service IDs or known infrastructure dependencies
        for (ServiceConfig s : services) {
            if (s.getDependencies() != null) {
                for (String depId : s.getDependencies()) {
                    if (depId != null && !depId.isBlank()) {
                        boolean valid = seenIds.contains(depId)
                                || isInfrastructureDependency(depId)
                                || services.stream().anyMatch(other -> depId.equalsIgnoreCase(other.getDisplayName()) || depId.equalsIgnoreCase(other.getName()));
                        if (!valid) {
                            throw new IllegalStateException("CSIS Validation Error: Service '" + s.getServiceId()
                                    + "' references unknown dependency serviceId '" + depId + "'");
                        }
                    }
                }
            }
        }
    }

    /**
     * Validates DeploymentManifest for valid canonical service IDs and route targets.
     */
    public void validateDeploymentManifest(DeploymentManifest manifest) {
        if (manifest == null) return;

        List<ServiceDescriptor> services = manifest.getServices();
        if (services == null || services.isEmpty()) return;

        Set<String> validServiceIds = new HashSet<>();
        for (ServiceDescriptor sd : services) {
            String id = sd.getServiceId() != null ? sd.getServiceId() : sd.getId();
            if (id == null || id.isBlank()) {
                throw new IllegalStateException("CSIS Validation Error: Manifest ServiceDescriptor has missing or blank serviceId");
            }
            if (!validServiceIds.add(id)) {
                throw new IllegalStateException("CSIS Validation Error: Manifest contains duplicate serviceId: '" + id + "'");
            }
        }

        // Validate route descriptors point to valid serviceId
        if (manifest.getRoutes() != null) {
            for (RouteDescriptor route : manifest.getRoutes()) {
                String targetId = route.getServiceId() != null ? route.getServiceId() : route.getTargetService();
                if (targetId != null && !validServiceIds.contains(targetId)) {
                    boolean matchesName = services.stream().anyMatch(s -> targetId.equals(s.getDisplayName()) || targetId.equals(s.getName()));
                    if (!matchesName) {
                        throw new IllegalStateException("CSIS Validation Error: Route path '" + route.getPath() + "' targets unknown serviceId '" + targetId + "'");
                    }
                }
            }
        }
    }

    private boolean isInfrastructureDependency(String dep) {
        if (dep == null) return false;
        String d = dep.toLowerCase();
        return d.contains("postgres") || d.contains("mysql") || d.contains("sqlite") || d.contains("mongo") || d.contains("redis") || d.contains("db");
    }
}
