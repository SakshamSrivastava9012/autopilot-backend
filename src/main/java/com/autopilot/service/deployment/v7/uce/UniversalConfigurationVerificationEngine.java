package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityGraph;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityHop;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityFailure;
import com.autopilot.service.deployment.v7.uce.model.ConnectivityReport;
import com.autopilot.service.deployment.v7.uce.model.HopType;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Verifies that injected configuration (environment variables, config files)
 * actually reached the running container.
 *
 * Deployrix injects environment variables into containers. This engine
 * verifies that those variables are visible inside the running process.
 * If configuration injection failed, it produces a precise root cause
 * report identifying which variables are missing and why.
 */
@Service
public class UniversalConfigurationVerificationEngine {

    private final SSMDeployService ssmDeployService;

    public UniversalConfigurationVerificationEngine(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    /**
     * Verify that all expected configuration reached the running container.
     */
    public ConnectivityReport verify(
            String instanceId,
            ConnectivityGraph graph,
            String awsRegion,
            AwsCredentialsDto creds) {

        List<ConnectivityHop> hops = new ArrayList<>();
        String containerName = graph.getContainerName();

        // 1. Verify environment variables inside container
        Map<String, String> actualEnv = getContainerEnvironment(instanceId, containerName, awsRegion, creds);

        List<String> missingVars = new ArrayList<>();
        Map<String, String> mismatchedVars = new HashMap<>();

        for (Map.Entry<String, String> expected : graph.getExpectedConfig().entrySet()) {
            String key = expected.getKey();
            String expectedValue = expected.getValue();
            String actualValue = actualEnv.get(key);

            if (actualValue == null) {
                missingVars.add(key);
            } else if (expectedValue != null && !expectedValue.isEmpty()
                    && !actualValue.equals(expectedValue)) {
                mismatchedVars.put(key, "expected=" + expectedValue + " actual=" + actualValue);
            }
        }

        if (!missingVars.isEmpty()) {
            String detail = "Missing: " + String.join(", ", missingVars);
            hops.add(new ConnectivityHop(HopType.CONFIGURATION, false, detail, "Environment variables not found in container"));
            return new ConnectivityReport(
                    graph.getServiceName(),
                    graph.getFramework(),
                    false,
                    hops,
                    new ConnectivityFailure(
                            HopType.CONFIGURATION,
                            "Configuration injection failed for container " + containerName,
                            "Environment variables [" + String.join(", ", missingVars) + "] were injected but are not visible inside the running container.",
                            "Verify docker run -e or docker-compose environment blocks include these variables."));
        }

        if (!mismatchedVars.isEmpty()) {
            String detail = "Mismatched: " + mismatchedVars;
            hops.add(new ConnectivityHop(HopType.CONFIGURATION, false, detail, "Values do not match"));
            return new ConnectivityReport(
                    graph.getServiceName(),
                    graph.getFramework(),
                    false,
                    hops,
                    new ConnectivityFailure(
                            HopType.CONFIGURATION,
                            "Configuration values mismatched for container " + containerName,
                            "Variables exist but values differ: " + mismatchedVars,
                            "Check if environment variables are being overridden by application defaults or .env files."));
        }

        hops.add(new ConnectivityHop(HopType.CONFIGURATION, true,
                "All " + graph.getExpectedConfig().size() + " expected config values verified", ""));

        // 2. Verify working directory
        String pwd = executeSsm(instanceId, "docker exec " + containerName + " pwd", awsRegion, creds).trim();
        hops.add(new ConnectivityHop(HopType.CONFIGURATION, true, "Working directory: " + pwd, ""));

        // 3. Verify runtime executable exists
        String exec = graph.getRuntimeExecutable();
        if (exec != null && !exec.isEmpty()) {
            String firstToken = exec.split("\\s+")[0];
            String whichCmd = "docker exec " + containerName + " which " + firstToken + " 2>/dev/null || docker exec " + containerName + " ls " + firstToken + " 2>/dev/null || echo NOT_FOUND";
            String whichResult = executeSsm(instanceId, whichCmd, awsRegion, creds).trim();
            if (whichResult.contains("NOT_FOUND") || whichResult.isEmpty()) {
                hops.add(new ConnectivityHop(HopType.CONFIGURATION, false,
                        "Runtime executable not found: " + firstToken, ""));
                return new ConnectivityReport(
                        graph.getServiceName(),
                        graph.getFramework(),
                        false,
                        hops,
                        new ConnectivityFailure(
                                HopType.CONFIGURATION,
                                "Runtime executable '" + firstToken + "' not found in container " + containerName,
                                "The configured startup command references an executable that does not exist in the image.",
                                "Verify that the Dockerfile installs the required runtime and the executable path is correct."));
            }
            hops.add(new ConnectivityHop(HopType.CONFIGURATION, true,
                    "Runtime executable verified: " + whichResult, ""));
        }

        return new ConnectivityReport(graph.getServiceName(), graph.getFramework(), true, hops, null);
    }

    private Map<String, String> getContainerEnvironment(String instanceId, String containerName, String region, AwsCredentialsDto creds) {
        String output = executeSsm(instanceId, "docker exec " + containerName + " printenv", region, creds);
        Map<String, String> env = new HashMap<>();
        if (output == null || output.isEmpty()) return env;
        for (String line : output.split("\n")) {
            line = line.trim();
            int eq = line.indexOf('=');
            if (eq > 0) {
                env.put(line.substring(0, eq), line.substring(eq + 1));
            }
        }
        return env;
    }

    private String executeSsm(String instanceId, String cmd, String region, AwsCredentialsDto creds) {
        try {
            String out = ssmDeployService.runCommandAndGetOutput(instanceId, cmd, region, creds);
            return out != null ? out : "";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
