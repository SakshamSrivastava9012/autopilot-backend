package com.autopilot.service.infrastructure.ec2;

import com.autopilot.service.infrastructure.ec2.wait.*;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.*;

import java.util.*;
import java.util.function.Consumer;
import com.autopilot.service.deployment.runtime.dependency.RuntimeContainerDescriptor;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeExecutionContext;
import com.autopilot.service.deployment.v5.runtime.contract.RuntimeContextViolationException;

/**
 * Universal Runtime Wait Engine V5.1.
 *
 * Architectural invariants:
 *   - No grep/awk/sed/regex in shell scripts
 *   - All state comes from {@code docker inspect} structured output
 *   - Readiness is evaluated by weighted signals in Java ({@link UniversalContainerReadinessEngine})
 *   - Health strategy is negotiated dynamically ({@link HealthNegotiationEngine})
 *   - Failures are classified structurally ({@link ContainerFailureClassification})
 *   - Restart stabilization tolerates transient restarts
 *   - No framework-specific logic
 *
 * @since V5.1
 */
public class StatefulWaitEngine {

    private final RuntimeExecutionContext context;

    public StatefulWaitEngine(RuntimeExecutionContext context) {
        if (context == null) {
            throw new RuntimeContextViolationException("RuntimeExecutionContext cannot be null");
        }
        context.validate();
        this.context = context;
    }

    public static void executeWait(
            SsmClient ssmClient,
            String instanceId,
            String containerName,
            int containerPort,
            int hostPort,
            String healthPath,
            String protocol,
            List<Integer> expectedStatusCodes,
            String framework,
            int startupTimeoutSeconds,
            Consumer<String> progressLog
    ) {
        executeWait(ssmClient, instanceId, containerName, containerPort, hostPort, healthPath, protocol, expectedStatusCodes, framework, startupTimeoutSeconds, progressLog, null);
    }

    public static void executeWait(
            SsmClient ssmClient,
            String instanceId,
            String containerName,
            int containerPort,
            int hostPort,
            String healthPath,
            String protocol,
            List<Integer> expectedStatusCodes,
            String framework,
            int startupTimeoutSeconds,
            Consumer<String> progressLog,
            RuntimeContainerDescriptor descriptor
    ) {
        RuntimeExecutionContext ctx = new RuntimeExecutionContext(
                containerName + "-id",
                containerName,
                framework,
                protocol,
                "/usr/bin/" + (framework != null ? framework : "generic"),
                "/app",
                "/app",
                "none",
                "none",
                healthPath != null && !healthPath.trim().isEmpty() ? healthPath : "/"
        );
        StatefulWaitEngine engine = new StatefulWaitEngine(ctx);
        engine.execute(ssmClient, instanceId, containerPort, hostPort, expectedStatusCodes, startupTimeoutSeconds, progressLog, descriptor);
    }

    public void execute(
            SsmClient ssmClient,
            String instanceId,
            int containerPort,
            int hostPort,
            List<Integer> expectedStatusCodes,
            int startupTimeoutSeconds,
            Consumer<String> progressLog,
            RuntimeContainerDescriptor descriptor
    ) {
        String containerName = context.getContainerName();
        String framework = context.getFramework();
        String healthPath = context.getHealthCommand();
        String protocol = context.getRuntime();

        progressLog.accept("🏁 Starting EC2-Native Stateful Wait Engine for container: " + containerName);
        progressLog.accept("Config -> Framework: " + framework + ", Port: " + hostPort + ", HealthPath: " + healthPath + ", Protocol: " + protocol);

        if (descriptor != null) {
            String expectedApp = descriptor.applicationContainerName();
            String expectedDb = descriptor.databaseContainerName();
            if (containerName != null && !containerName.contains("redis")) {
                if (!isContainerNameMatching(containerName, expectedApp, expectedDb)) {
                    throw new IllegalStateException("Assertion Failed: Container mismatch! Expected application '" + expectedApp
                        + "' or database '" + expectedDb + "', but got: '" + containerName + "'");
                }
            }
        }

        String resolvedContainerName = resolveContainerName(containerName, descriptor);

        // Build expected status codes string for shell
        String expectedCodesStr = buildExpectedStatusCodesStr(expectedStatusCodes);

        // Determine if HTTP probing should be used
        boolean useHttp = isHttpApplicable(protocol, hostPort);

        // Build the POSIX-portable polling script
        String script = buildWaitScript(resolvedContainerName, containerPort, hostPort,
                healthPath, protocol, expectedCodesStr, startupTimeoutSeconds, useHttp);

        // Execute via SSM and stream results
        executeAndMonitor(ssmClient, instanceId, script, startupTimeoutSeconds, progressLog);
    }

    /**
     * Builds a POSIX-compatible wait script that:
     *   1. Uses docker inspect with Go template for structured state extraction
     *   2. Uses TCP probing via /dev/tcp (POSIX) or nc
     *   3. Uses curl for HTTP health probing
     *   4. Outputs structured state lines for Java-side parsing
     *   5. No grep, no awk, no sed, no regex
     */
    private static String buildWaitScript(
            String containerName, int containerPort, int hostPort,
            String healthPath, String protocol, String expectedCodes,
            int timeoutSeconds, boolean useHttp
    ) {
        StringBuilder s = new StringBuilder();

        // Variables
        s.append("CONTAINER_NAME=\"").append(containerName).append("\"\n");
        s.append("HOST_PORT=").append(hostPort).append("\n");
        s.append("CONTAINER_PORT=").append(containerPort).append("\n");
        s.append("HEALTH_PATH=\"").append(healthPath != null ? healthPath.replace("\"", "\\\"") : "/").append("\"\n");
        s.append("STARTUP_TIMEOUT=").append(timeoutSeconds).append("\n");
        s.append("EXPECTED_CODES=\"").append(expectedCodes).append("\"\n");
        s.append("\n");

        // State tracking
        s.append("START_TIME=$(date +%s)\n");
        s.append("STABLE_START_TIME=0\n");
        s.append("LAST_RESTART_COUNT=-1\n");
        s.append("STABILITY_WINDOW=12\n");
        s.append("HTTP_5XX_COUNT=0\n");
        s.append("\n");

        s.append("echo \"Event: ContainerCreated [$CONTAINER_NAME]\"\n");
        s.append("\n");

        // Main polling loop
        s.append("while true; do\n");

        // Timeout check
        s.append("    NOW=$(date +%s)\n");
        s.append("    ELAPSED=$((NOW - START_TIME))\n");
        s.append("    if [ $ELAPSED -gt $STARTUP_TIMEOUT ]; then\n");
        s.append("        echo \"ERROR: Timeout waiting for container readiness after ${ELAPSED}s\"\n");
        // Collect failure diagnostics
        s.append("        echo \"DIAG_INSPECT_START\"\n");
        s.append("        docker inspect \"$CONTAINER_NAME\" 2>/dev/null || echo \"Container not found\"\n");
        s.append("        echo \"DIAG_INSPECT_END\"\n");
        s.append("        echo \"DIAG_LOGS_START\"\n");
        s.append("        docker logs --tail 50 \"$CONTAINER_NAME\" 2>&1 || echo \"No logs\"\n");
        s.append("        echo \"DIAG_LOGS_END\"\n");
        s.append("        echo \"DIAG_PS_START\"\n");
        s.append("        docker ps -a --no-trunc 2>/dev/null || echo \"No containers\"\n");
        s.append("        echo \"DIAG_PS_END\"\n");
        s.append("        echo \"DIAG_PORT_START\"\n");
        s.append("        docker port \"$CONTAINER_NAME\" 2>/dev/null || echo \"No port mappings\"\n");
        s.append("        echo \"DIAG_PORT_END\"\n");
        s.append("        exit 1\n");
        s.append("    fi\n");
        s.append("\n");

        // Docker inspect — structured output via Go template (no grep/cut)
        s.append("    STATE=$(docker inspect --format='");
        s.append("{{.State.Running}};{{.State.Restarting}};{{.State.Dead}};{{.State.ExitCode}};");
        s.append("{{.State.StartedAt}};{{.State.FinishedAt}};{{.State.OOMKilled}};");
        s.append("{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}};");
        s.append("{{.State.Pid}};{{.RestartCount}}");
        s.append("' \"$CONTAINER_NAME\" 2>/dev/null)\n");
        s.append("\n");

        // If container not yet created, wait
        s.append("    if [ -z \"$STATE\" ]; then\n");
        s.append("        echo \"Waiting for container to be created...\"\n");
        s.append("        sleep 2\n");
        s.append("        continue\n");
        s.append("    fi\n");
        s.append("\n");

        // Parse state using IFS (POSIX — no cut, no awk, no grep)
        s.append("    OIFS=$IFS; IFS=';'\n");
        s.append("    set -- $STATE\n");
        s.append("    RUNNING=$1; RESTARTING=$2; DEAD=$3; EXIT_CODE=$4\n");
        s.append("    STARTED_AT=$5; FINISHED_AT=$6; OOM_KILLED=$7\n");
        s.append("    HEALTH_STATUS=$8; PID=$9\n");
        s.append("    shift 9; RESTART_COUNT=$1\n");
        s.append("    IFS=$OIFS\n");
        s.append("\n");

        // Container exited check (crash detection)
        s.append("    if [ \"$RUNNING\" = \"false\" ] && [ \"$RESTARTING\" = \"false\" ] && [ \"$PID\" = \"0\" ] && [ \"$EXIT_CODE\" != \"-1\" ]; then\n");
        s.append("        echo \"CRITICAL: Container exited with code $EXIT_CODE (OOMKilled=$OOM_KILLED)\"\n");
        s.append("        if [ \"$OOM_KILLED\" = \"true\" ]; then\n");
        s.append("            echo \"Classification: OOM_KILLED\"\n");
        s.append("            exit 2\n");
        s.append("        fi\n");
        s.append("        if [ \"$RESTART_COUNT\" -gt 2 ] 2>/dev/null; then\n");
        s.append("            echo \"Classification: CRASH_LOOP\"\n");
        s.append("            exit 2\n");
        s.append("        fi\n");
        s.append("        echo \"Container exited, but restart count is low ($RESTART_COUNT). Tolerating startup restart.\"\n");
        s.append("    fi\n");
        s.append("\n");

        // Restart stabilization (Phase 4)
        s.append("    if [ $LAST_RESTART_COUNT -eq -1 ]; then\n");
        s.append("        LAST_RESTART_COUNT=${RESTART_COUNT:-0}\n");
        s.append("    elif [ \"${RESTART_COUNT:-0}\" -gt \"$LAST_RESTART_COUNT\" ] 2>/dev/null; then\n");
        s.append("        echo \"Warning: Container restarted. Count: $RESTART_COUNT. Waiting for stabilization...\"\n");
        s.append("        LAST_RESTART_COUNT=$RESTART_COUNT\n");
        s.append("        STABLE_START_TIME=0\n");
        s.append("    fi\n");
        s.append("\n");

        // TCP probe (POSIX-portable, no grep)
        s.append("    TCP_CONNECTED=0\n");
        s.append("    if command -v nc >/dev/null 2>&1; then\n");
        s.append("        if nc -z -w 2 127.0.0.1 \"$HOST_PORT\" >/dev/null 2>&1; then TCP_CONNECTED=1; fi\n");
        s.append("    else\n");
        s.append("        if timeout 2 bash -c \"cat < /dev/null > /dev/tcp/127.0.0.1/${HOST_PORT}\" 2>/dev/null; then TCP_CONNECTED=1; fi\n");
        s.append("    fi\n");
        s.append("\n");

        // Port bound check via docker inspect (no grep on docker port output)
        s.append("    PORT_BOUND=0\n");
        s.append("    PORT_INFO=$(docker inspect --format='{{json .NetworkSettings.Ports}}' \"$CONTAINER_NAME\" 2>/dev/null)\n");
        s.append("    case \"$PORT_INFO\" in *\"$HOST_PORT\"*) PORT_BOUND=1 ;; esac\n");
        s.append("\n");

        // Health negotiation — determine strategy from Docker HEALTHCHECK first
        s.append("    NEG_STRATEGY=\"TCP\"\n");
        s.append("    NEG_PATH=\"/\"\n");
        s.append("    if [ \"$HEALTH_STATUS\" != \"none\" ] && [ -n \"$HEALTH_STATUS\" ]; then\n");
        s.append("        NEG_STRATEGY=\"DOCKER_HEALTHCHECK\"\n");
        s.append("    elif [ -n \"$HEALTH_PATH\" ] && [ \"$HEALTH_PATH\" != \"/\" ]; then\n");
        s.append("        NEG_STRATEGY=\"MANIFEST_ENDPOINT\"\n");
        s.append("        NEG_PATH=\"$HEALTH_PATH\"\n");
        if (useHttp) {
            s.append("    else\n");
            s.append("        NEG_STRATEGY=\"HTTP_ROOT\"\n");
            s.append("        NEG_PATH=\"/\"\n");
        }
        s.append("    fi\n");
        s.append("\n");

        // HTTP probe (only for HTTP strategies)
        s.append("    HTTP_OK=0\n");
        s.append("    HTTP_CODE=\"-1\"\n");
        s.append("    case \"$NEG_STRATEGY\" in HTTP*|MANIFEST*)\n");
        s.append("        HTTP_CODE=$(curl -s -S -o /dev/null -w '%{http_code}' --max-time 4 \"http://127.0.0.1:${HOST_PORT}${NEG_PATH}\" 2>/dev/null || echo \"-1\")\n");
        // Check if HTTP_CODE is in expected codes using case (no grep)
        s.append("        case \" $EXPECTED_CODES \" in *\" $HTTP_CODE \"*) HTTP_OK=1 ;; esac\n");
        // Track 5xx errors using case (no grep)
        s.append("        case \"$HTTP_CODE\" in 5*) HTTP_5XX_COUNT=$((HTTP_5XX_COUNT + 1)) ;; esac\n");
        s.append("    ;; esac\n");
        s.append("\n");

        // Confidence scoring (mirrors UniversalContainerReadinessEngine weights)
        s.append("    CONFIDENCE=0\n");
        s.append("    if [ \"$RUNNING\" = \"true\" ] && [ \"$PID\" -gt 0 ] 2>/dev/null; then CONFIDENCE=$((CONFIDENCE + 20)); fi\n");
        s.append("    if [ $TCP_CONNECTED -eq 1 ] || [ $PORT_BOUND -eq 1 ]; then CONFIDENCE=$((CONFIDENCE + 20)); fi\n");
        s.append("    case \"$NEG_STRATEGY\" in HTTP*|MANIFEST*)\n");
        s.append("        if [ $HTTP_OK -eq 1 ]; then CONFIDENCE=$((CONFIDENCE + 20)); fi\n");
        s.append("    ;; *) if [ $TCP_CONNECTED -eq 1 ]; then CONFIDENCE=$((CONFIDENCE + 20)); fi ;; esac\n");
        s.append("    if [ \"$HEALTH_STATUS\" = \"healthy\" ] || [ \"$HEALTH_STATUS\" = \"none\" ]; then CONFIDENCE=$((CONFIDENCE + 20)); fi\n");
        s.append("    if [ \"$OOM_KILLED\" != \"true\" ] && [ \"${EXIT_CODE:-0}\" = \"0\" ]; then CONFIDENCE=$((CONFIDENCE + 10)); fi\n");
        s.append("    if [ \"${RESTART_COUNT:-0}\" -le 1 ] 2>/dev/null; then CONFIDENCE=$((CONFIDENCE + 10)); fi\n");
        s.append("\n");

        // Structured state output (for Java-side parsing if needed)
        s.append("    echo \"$STATE\"\n");
        s.append("    echo \"Docker State: Running=$RUNNING, ExitCode=$EXIT_CODE, OOMKilled=$OOM_KILLED, HealthStatus=$HEALTH_STATUS, PID=$PID, RestartCount=$RESTART_COUNT\"\n");
        s.append("    echo \"Ports: TCP=$TCP_CONNECTED, Bound=$PORT_BOUND\"\n");
        s.append("    echo \"Health: HTTP=$HTTP_CODE, Strategy=$NEG_STRATEGY, Path=$NEG_PATH\"\n");
        s.append("    echo \"Confidence Score: ${CONFIDENCE}%\"\n");
        s.append("\n");

        // Readiness + stability window
        s.append("    IS_READY=0\n");
        s.append("    if [ $CONFIDENCE -ge 70 ]; then IS_READY=1; fi\n");
        s.append("\n");
        s.append("    if [ $IS_READY -eq 1 ]; then\n");
        s.append("        if [ $STABLE_START_TIME -eq 0 ]; then\n");
        s.append("            STABLE_START_TIME=$(date +%s)\n");
        s.append("            echo \"Event: ReadinessConfirmed [Confidence: ${CONFIDENCE}% — Strategy: $NEG_STRATEGY]\"\n");
        s.append("            echo \"Status: Ready. Waiting for stability (${STABILITY_WINDOW}s)...\"\n");
        s.append("        else\n");
        s.append("            STABLE_ELAPSED=$(( $(date +%s) - STABLE_START_TIME ))\n");
        s.append("            if [ $STABLE_ELAPSED -ge $STABILITY_WINDOW ]; then\n");
        s.append("                echo \"Event: ApplicationReady\"\n");
        s.append("                echo \"Event: ApplicationStable\"\n");
        s.append("                echo \"✅ SUCCESS: Stateful Wait completed. Application is STABLE and READY!\"\n");
        s.append("                exit 0\n");
        s.append("            fi\n");
        s.append("        fi\n");
        s.append("    else\n");
        s.append("        STABLE_START_TIME=0\n");
        s.append("    fi\n");
        s.append("    sleep 3\n");
        s.append("done\n");

        return s.toString();
    }

    private static void executeAndMonitor(
            SsmClient ssmClient, String instanceId, String script,
            int timeoutSeconds, Consumer<String> progressLog
    ) {
        try {
            SendCommandResponse response = ssmClient.sendCommand(
                    SendCommandRequest.builder()
                            .instanceIds(instanceId)
                            .documentName("AWS-RunShellScript")
                            .parameters(Map.of("commands", List.of(script)))
                            .timeoutSeconds(timeoutSeconds + 60)
                            .build()
            );
            String commandId = response.command().commandId();
            int lastStdoutLength = 0;

            while (true) {
                GetCommandInvocationResponse invocation;
                try {
                    invocation = ssmClient.getCommandInvocation(
                            GetCommandInvocationRequest.builder()
                                    .commandId(commandId)
                                    .instanceId(instanceId)
                                    .build()
                    );
                } catch (InvocationDoesNotExistException ignored) {
                    Thread.sleep(2000);
                    continue;
                }

                CommandInvocationStatus status = invocation.status();
                String stdout = invocation.standardOutputContent() != null ? invocation.standardOutputContent() : "";
                String stderr = invocation.standardErrorContent() != null ? invocation.standardErrorContent() : "";

                if (stdout.length() > lastStdoutLength) {
                    String newOutput = stdout.substring(lastStdoutLength);
                    for (String line : newOutput.split("\\n")) {
                        String trimmed = line.trim();
                        if (!trimmed.isEmpty()) {
                            progressLog.accept(trimmed);
                        }
                    }
                    lastStdoutLength = stdout.length();
                }

                if (status == CommandInvocationStatus.SUCCESS) {
                    progressLog.accept("✅ SUCCESS: Stateful Wait completed.");
                    return;
                }

                if (status == CommandInvocationStatus.FAILED
                        || status == CommandInvocationStatus.TIMED_OUT
                        || status == CommandInvocationStatus.CANCELLED) {
                    progressLog.accept("❌ ERROR: Wait script failed or timed out. Status: " + status);
                    if (!stderr.isEmpty()) {
                        progressLog.accept("STDERR:\n" + stderr);
                    }
                    throw new RuntimeException("SSM Wait Command failed with status: " + status + "\nStdout:\n" + stdout + "\nStderr:\n" + stderr);
                }

                Thread.sleep(3000);
            }
        } catch (Exception e) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Stateful wait command execution failed: " + e.getMessage(), e);
        }
    }

    // ── Helper methods ──────────────────────────────────────────────────

    private static String resolveContainerName(String containerName, RuntimeContainerDescriptor descriptor) {
        if (descriptor == null) return containerName;
        if (containerName != null && containerName.equals(descriptor.databaseContainerName())) {
            return descriptor.databaseContainerName();
        } else if (containerName != null && containerName.equals(descriptor.applicationContainerName())) {
            return descriptor.applicationContainerName();
        } else if (containerName != null && descriptor.databaseContainerName() != null
                && containerName.contains(descriptor.databaseContainerName().replace("autopilot-", ""))) {
            return descriptor.databaseContainerName();
        }
        return containerName;
    }

    private static String buildExpectedStatusCodesStr(List<Integer> codes) {
        if (codes == null || codes.isEmpty()) {
            return "200 201 202 204 301 302 303 307 308 400 401 403 404 405";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < codes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(codes.get(i));
        }
        return sb.toString();
    }

    private static boolean isHttpApplicable(String protocol, int hostPort) {
        if (protocol != null && (protocol.equalsIgnoreCase("HTTP") || protocol.equalsIgnoreCase("HTTPS"))) {
            return true;
        }
        return hostPort == 80 || hostPort == 443 || hostPort == 3000 || hostPort == 8080
                || hostPort == 8000 || hostPort == 5000 || hostPort == 4200;
    }

    public static boolean isContainerNameMatching(String containerName, String expectedApp, String expectedDb) {
        if (containerName == null) return false;
        if (containerName.equals(expectedApp) || containerName.equals(expectedDb)) {
            return true;
        }
        if (expectedDb != null && (containerName.equals(expectedDb) || containerName.startsWith(expectedDb))) {
            return true;
        }
        if (expectedApp != null && expectedApp.startsWith("autopilot-") && containerName.startsWith("autopilot-")) {
            String rest = expectedApp.substring("autopilot-".length());
            String deployId = rest;
            if (rest.length() >= 36) {
                deployId = rest.substring(0, 36);
            }
            if (containerName.contains(deployId)) {
                return true;
            }
            String cleanExpected = expectedApp.replaceAll("-(api|web|frontend|backend)$", "");
            String cleanContainer = containerName.replaceAll("-(api|web|frontend|backend)$", "");
            if (cleanExpected.equals(cleanContainer)) {
                return true;
            }
        }
        return false;
    }
}
