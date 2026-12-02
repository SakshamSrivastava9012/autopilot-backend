package com.autopilot.service.deployment.validation;

import com.autopilot.service.deployment.configurer.ApplicationBlueprint;
import com.autopilot.service.deployment.configurer.DeploymentContext;
import com.autopilot.service.deployment.configurer.ImmutableEnvironmentContract;
import com.autopilot.service.deployment.production.engine.ProductionReadinessEngine;
import com.autopilot.service.deployment.production.engine.UniversalConfigurationResolutionEngine;
import com.autopilot.service.deployment.production.model.ResolvedProductionRuntime;
import com.autopilot.service.deployment.production.report.ProductionFinding;
import com.autopilot.service.deployment.production.report.ProductionReadinessReport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Deployment Validation Engine — the single entry point used by
 * {@link com.autopilot.service.deployment.DeploymentPipelineService}.
 *
 * <p>This engine delegates ALL validation to the Universal Production
 * Readiness architecture:
 * <ol>
 *   <li>{@link UniversalConfigurationResolutionEngine} selects the framework
 *       adapter and resolves configuration into a {@link ResolvedProductionRuntime}</li>
 *   <li>{@link ProductionReadinessEngine} runs capability-driven validators
 *       against the resolved runtime</li>
 * </ol>
 *
 * <p>The legacy {@link DeploymentReadinessValidator} beans are still injected
 * by Spring but are no longer executed. They remain for backward compatibility
 * only and will be removed in a future version.
 */
@Component
@RequiredArgsConstructor
public class DeploymentValidationEngine {

    @SuppressWarnings("deprecation")
    private final List<DeploymentReadinessValidator> legacyValidators;

    private final UniversalConfigurationResolutionEngine resolutionEngine;
    private final ProductionReadinessEngine readinessEngine;

    /**
     * Validate a single service. Called once per service in the pipeline.
     */
    public ValidationReport validate(
            DeploymentContext context,
            ApplicationBlueprint blueprint,
            ImmutableEnvironmentContract environment,
            DependencyGraph dependencyGraph,
            ResolvedDeploymentContract resolvedContract) {

        // ── Step 1: Resolve production runtime via framework adapter ────
        ResolvedProductionRuntime runtime = resolutionEngine.resolve(
                context, blueprint, environment, resolvedContract);

        // ── Step 2: Run capability-driven validators ────────────────────
        ProductionReadinessReport productionReport = readinessEngine.validate(runtime);

        // ── Step 3: Convert to legacy ValidationReport for pipeline ─────
        return toLegacyReport(productionReport);
    }

    /**
     * Converts the new {@link ProductionReadinessReport} into the legacy
     * {@link ValidationReport} format consumed by the pipeline.
     */
    private static ValidationReport toLegacyReport(ProductionReadinessReport productionReport) {
        ValidationReport report = new ValidationReport();

        for (ProductionFinding finding : productionReport.getFindings()) {
            ValidationReport.Severity severity = switch (finding.getSeverity()) {
                case ERROR -> ValidationReport.Severity.ERROR;
                case WARNING -> ValidationReport.Severity.WARNING;
                case INFO -> ValidationReport.Severity.INFO;
            };

            ValidationReport.Category category = mapCategory(finding.getCapability());

            String affectedFile = finding.getSource() != null && finding.getSource().getFile() != null
                    ? finding.getSource().getFile()
                    : finding.getCapability();

            Integer affectedLine = 1;
            if (finding.getSource() != null && finding.getSource().getLine() != null) {
                affectedLine = finding.getSource().getLine();
            }

            report.addFinding(new ValidationReport.Finding(
                    severity,
                    category,
                    finding.getProblem(),
                    finding.getSuggestedFix(),
                    affectedFile,
                    affectedLine,
                    finding.getDocumentation()
            ));
        }

        return report;
    }

    private static ValidationReport.Category mapCategory(String capability) {
        return switch (capability) {
            case "database" -> ValidationReport.Category.DATABASE;
            case "security", "secrets", "cors" -> ValidationReport.Category.SECURITY;
            case "reverse_proxy", "http_server" -> ValidationReport.Category.INFRASTRUCTURE;
            case "host_validation" -> ValidationReport.Category.CONFIGURATION;
            default -> ValidationReport.Category.GENERIC;
        };
    }
}
