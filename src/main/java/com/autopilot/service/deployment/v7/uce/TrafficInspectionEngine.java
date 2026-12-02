package com.autopilot.service.deployment.v7.uce;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TrafficInspectionEngine {

    private final SSMDeployService ssmDeployService;

    public TrafficInspectionEngine(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    public Map<String, String> inspectTraffic(String instanceId, String containerName, String awsRegion, AwsCredentialsDto credsDto) {
        Map<String, String> inspectionData = new HashMap<>();

        // 1. Docker Logs
        inspectionData.put("docker_logs", executeSsmCommand(instanceId, "docker logs --tail 100 " + containerName, awsRegion, credsDto));

        // 2. Nginx Access Logs
        inspectionData.put("nginx_access_log", executeSsmCommand(instanceId, "tail -n 100 /var/log/nginx/access.log", awsRegion, credsDto));

        // 3. Nginx Error Logs
        inspectionData.put("nginx_error_log", executeSsmCommand(instanceId, "tail -n 100 /var/log/nginx/error.log", awsRegion, credsDto));

        // 4. Docker Inspect
        inspectionData.put("docker_inspect", executeSsmCommand(instanceId, "docker inspect " + containerName, awsRegion, credsDto));

        // 5. Docker Network Inspect
        inspectionData.put("docker_network_inspect", executeSsmCommand(instanceId, "docker network inspect autopilot", awsRegion, credsDto));

        return inspectionData;
    }

    public String correlateFailures(Map<String, String> trafficData, String hopFailureContext) {
        StringBuilder correlation = new StringBuilder();
        correlation.append("🔍 Traffic Correlation Report\n");

        String nginxError = trafficData.getOrDefault("nginx_error_log", "");
        if (nginxError.contains("Connection refused")) {
            correlation.append("-> Nginx Error: Connection Refused. Upstream container is either not running or not listening on mapped host port.\n");
        } else if (nginxError.contains("No route to host")) {
            correlation.append("-> Nginx Error: No Route to Host. Docker networking issue.\n");
        }

        String dockerLogs = trafficData.getOrDefault("docker_logs", "");
        if (dockerLogs.contains("Exception") || dockerLogs.contains("Error") || dockerLogs.contains("Traceback")) {
            correlation.append("-> Container Error: Application threw an exception during runtime. Check application startup.\n");
        }

        return correlation.toString();
    }

    private String executeSsmCommand(String instanceId, String command, String region, AwsCredentialsDto creds) {
        try {
            String output = ssmDeployService.runCommandAndGetOutput(instanceId, command, region, creds);
            return output != null ? output : "";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
