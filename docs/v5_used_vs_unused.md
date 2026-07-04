# V5 Deployrix Engine: Active vs Unused Component Summary

This file summarizes the current usage of the V5 architecture (`com.autopilot.service.deployment.v5`) in the production deployment pipeline.

---

## 1. Actively Used Components
These V5 features are fully integrated and run on every deployment:

### A. V5 Verification Platform (`v5.runtime.verification`)
*   **`RuntimeVerificationPlatformV5`**: The main post-deployment engine.
*   **`UniversalVerificationHelper`**: Manages Puppeteer instances and asset filtering.
*   **`PuppeteerVerificationRunner`**: Spawns node/Puppeteer diagnostics.
*   **`BrowserVerificationModule`**: Inspects page DOM, status, and fatal JavaScript console errors.
*   **`AssetVerificationModule`**: Performs localized JS/CSS bundle path checks, downgrades CDN failures to warnings, and ignores project files.
*   **`ContainerVerificationModule`**: Confirms container bind ports and endpoint accessibility.

### B. Startup & Negotiation Platform (`v5.runtime.startup`)
*   **`StartupNegotiationEngineV5`**: Manages framework-specific port contracts.
*   **`HealthNegotiationEngineV5`**: Resolves Spring Actuator, general HTTP, and TCP socket checks.
*   **`RuntimeLifecycleEngineV5`**: Monitors container state changes.

### C. Migration & Legacy Analysis (`v5.migration`)
*   **`PlatformMigrationEngine`**: Automatically executes on startup to verify legacy-to-V5 code parity and check for dead code.

---

## 2. Unused & Sidelined Components
These parts compile successfully but are either sidelined or contain return stubs:

### A. Alternant Web Servers & Proxy Adapters
*   `CaddyAdapter` & `TraefikAdapter` are sidelined because **Nginx** is the only supported web server in production.

### B. Verification Stubs (Future Expansion Modules)
These modules are called during verification but return static success results:
*   `APIVerificationModule`
*   `DependencyVerificationModule`
*   `OAuthVerificationModule`
*   `PerformanceVerificationModule`
*   `SecurityVerificationModule`
*   `RouteVerificationModule`

### C. Graph Runner & Process Tracking
*   `DeploymentRuntimeEngineV5` and its step execution graph (`ExecutionGraph`, `ExecutionNode`) are sidelined. The main service (`DeploymentPipelineService.java`) runs stages sequentially in java code.
*   `DeploymentExecutionEngine` and progress tracking components (`DeploymentProgressTracker`, `LogStreamingEngine`, `DeploymentTimeline`) are bypassed because live logging and progress updates are handled by the older, legacy service.
