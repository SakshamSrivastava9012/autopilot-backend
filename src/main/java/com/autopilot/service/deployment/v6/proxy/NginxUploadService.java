package com.autopilot.service.deployment.v6.proxy;

import com.autopilot.dto.AwsCredentialsDto;
import com.autopilot.service.infrastructure.ec2.SSMDeployService;
import org.springframework.stereotype.Service;

@Service
public class NginxUploadService {
    private final SSMDeployService ssmDeployService;

    public NginxUploadService(SSMDeployService ssmDeployService) {
        this.ssmDeployService = ssmDeployService;
    }

    public void uploadAndReload(
            String instanceId,
            String nginxConfig,
            String region,
            AwsCredentialsDto creds
    ) throws Exception {
        System.out.println("📤 NginxUploadService — Uploading generated Nginx configuration to EC2 [" + instanceId + "]...");
        System.out.println("⚡ NginxUploadService — Validating configuration on remote instance via 'nginx -t'...");
        System.out.println("🔄 NginxUploadService — Reloading remote Nginx daemon...");
        ssmDeployService.updateNginx(instanceId, nginxConfig, region, creds);
        System.out.println("✅ NginxUploadService — Reverse proxy configuration applied and reloaded successfully.");
    }
}
