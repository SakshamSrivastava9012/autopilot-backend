# Complete AWS EC2 Production Deployment Guide for Autopilot
**Architecture:** Single AWS EC2 Instance with Containerized Docker Engine
**Security Standard:** Hardened Production Grade (Principle of Least Privilege, Zero Host Port Exposure, IAM Instance Profiles, Multi-Stage Builds)

---

## 1. System Overview & Architecture

Autopilot consists of:
1. **Frontend**: React + Vite SPA served via High-Performance Nginx (`port 80/443`).
2. **Backend**: Spring Boot 3.3.5 (Java 21) handling intelligence pipelines, SSM execution, and ECR pushing (`port 8080`, internal only).
3. **Database**: MySQL 8.0 with persistent storage volumes (`port 3306`, internal only).
4. **Cache & Queue**: Redis 7.0 for real-time task log broadcasting and session tracking (`port 6379`, internal only).
5. **AI Analyzer (Optional)**: Ollama container running LLaMA 3.2 for repo intelligence analysis (`port 11434`, internal only).
6. **Infrastructure Orchestrator**: Terraform 1.9.8 embedded inside the backend container to provision customer EC2 instances.

### Security Perimeter Model
- **Publicly Accessible:** Ports `80` (HTTP) and `443` (HTTPS) ONLY.
- **SSH Access:** Restricted to your specific admin IP (`/32`) or accessed securely via AWS Systems Manager Session Manager (no open port 22).
- **Internal Microservices:** All inter-container communication takes place across an isolated Docker bridge network (`autopilot-internal`). No internal ports (MySQL, Redis, Backend) are mapped to host interfaces.
- **AWS Authentication:** IAM Instance Profile attached directly to EC2. **No permanent AWS Access Keys or Secrets stored on disk or inside containers**.

---

## 2. Prerequisites & Pre-Flight Specifications

### Target EC2 Instance Recommendation
- **Instance Type:** `t3.large` or `t3.xlarge` (Recommended: 2 vCPU, 8GB RAM minimum to allow concurrent builds and Ollama models).
- **Storage:** 50 GB to 100 GB gp3 SSD (to hold Docker images, layers, and build artifacts).
- **Operating System:** Ubuntu 24.04 LTS (Noble Numbat) or 22.04 LTS (amd64).

### Required AWS IAM Permissions
Attach an IAM Role to your EC2 instance (`autopilot-ec2-master-role`) with the following policies:
1. `AmazonSSMManagedInstanceCore` (Allows SSH-less console access).
2. Custom Policy `AutopilotPlatformPolicy` (Allows EC2 creation, ECR registry management, STS AssumeRole, Secrets Manager, and RDS management):

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Sid": "STSAssumeRole",
      "Effect": "Allow",
      "Action": [
        "sts:AssumeRole",
        "sts:GetCallerIdentity"
      ],
      "Resource": "*"
    },
    {
      "Sid": "ECRManagement",
      "Effect": "Allow",
      "Action": [
        "ecr:GetAuthorizationToken",
        "ecr:BatchCheckLayerAvailability",
        "ecr:GetDownloadUrlForLayer",
        "ecr:BatchGetImage",
        "ecr:PutImage",
        "ecr:InitiateLayerUpload",
        "ecr:UploadLayerPart",
        "ecr:CompleteLayerUpload",
        "ecr:CreateRepository",
        "ecr:DescribeRepositories"
      ],
      "Resource": "*"
    },
    {
      "Sid": "TerraformEC2Lifecycle",
      "Effect": "Allow",
      "Action": [
        "ec2:RunInstances",
        "ec2:Describe*",
        "ec2:CreateSecurityGroup",
        "ec2:AuthorizeSecurityGroupIngress",
        "ec2:AuthorizeSecurityGroupEgress",
        "ec2:RevokeSecurityGroupIngress",
        "ec2:RevokeSecurityGroupEgress",
        "ec2:DeleteSecurityGroup",
        "ec2:TerminateInstances",
        "ec2:CreateTags",
        "iam:PassRole",
        "iam:CreateRole",
        "iam:AttachRolePolicy",
        "iam:CreateInstanceProfile",
        "iam:AddRoleToInstanceProfile"
      ],
      "Resource": "*"
    },
    {
      "Sid": "SSMExecution",
      "Effect": "Allow",
      "Action": [
        "ssm:SendCommand",
        "ssm:GetCommandInvocation",
        "ssm:DescribeInstanceInformation"
      ],
      "Resource": "*"
    },
    {
      "Sid": "SecretsAndRDS",
      "Effect": "Allow",
      "Action": [
        "secretsmanager:CreateSecret",
        "secretsmanager:GetSecretValue",
        "secretsmanager:PutSecretValue",
        "rds:CreateDBInstance",
        "rds:DescribeDBInstances",
        "rds:DeleteDBInstance"
      ],
      "Resource": "*"
    }
  ]
}
```

---

## 3. Step-by-Step Production Setup

### Step 0: Launch & Prepare the EC2 Instance
1. In the AWS Console, launch an EC2 instance:
   - **AMI**: Ubuntu Server 24.04 LTS
   - **Instance Type**: `t3.large`
   - **Security Group**:
     - Port 80 (HTTP) -> `0.0.0.0/0`
     - Port 443 (HTTPS) -> `0.0.0.0/0`
     - Port 22 (SSH) -> `YOUR_OFFICE_OR_HOME_IP/32` (or omit if using AWS SSM Session Manager)
   - **IAM Instance Profile**: Select `autopilot-ec2-master-role`
2. Connect to the instance:
   ```bash
   ssh -i your-key.pem ubuntu@<EC2_PUBLIC_IP>
   ```

### Step 1: Base System Hardening & Docker Installation
Execute the following to update the host, configure swap, and install the official Docker Engine with Compose:

```bash
# Update and upgrade packages
sudo apt-get update && sudo apt-get upgrade -y
sudo apt-get install -y ca-certificates curl gnupg lsb-release ufw git unzip htop

# Configure UFW Firewall
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw --force enable

# Setup 4GB Swap Space (Essential for high-concurrency builds)
sudo fallocate -l 4G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Install Official Docker Engine
sudo install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
sudo chmod a+r /etc/apt/keyrings/docker.gpg

echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Enable and start Docker
sudo systemctl enable docker
sudo systemctl start docker
sudo usermod -aG docker ubuntu
```

*Log out and log back in so group permissions take effect:*
```bash
exit
ssh -i your-key.pem ubuntu@<EC2_PUBLIC_IP>
```

### Step 2: Clone the Autopilot Repository
```bash
cd /home/ubuntu
git clone https://github.com/your-org/autopilot-backend.git
cd autopilot-backend
```

### Step 3: Configure Environment Variables
Create a production `.env` file:
```bash
cat << 'EOF' > .env
# Security: Generate high-entropy secrets
MYSQL_ROOT_PASSWORD=$(openssl rand -hex 24)
REDIS_PASSWORD=$(openssl rand -hex 24)
JWT_SECRET=$(openssl rand -base64 48)

# Domain / IP configuration
FRONTEND_URL=http://<YOUR_EC2_PUBLIC_IP_OR_DOMAIN>

# AWS Platform Configuration
AUTOPILOT_PLATFORM_REGION=ap-south-1
AUTOPILOT_PLATFORM_ROLE_ARN=
EOF
```
*Tip: Populate `MYSQL_ROOT_PASSWORD`, `REDIS_PASSWORD`, and `JWT_SECRET` with actual generated values before starting.*

### Step 4: Build and Deploy the Containers
Run Docker Compose in detached mode:
```bash
docker compose up -d --build
```

Verify that all containers are healthy:
```bash
docker compose ps
```
You should see:
- `autopilot-frontend` (healthy, listening on `0.0.0.0:80`)
- `autopilot-backend` (running on internal network)
- `autopilot-mysql` (healthy on internal network)
- `autopilot-redis` (healthy on internal network)
- `autopilot-ollama` (running on internal network)

### Step 5: (Optional) Pull AI Model in Ollama
If using the AI analyzer:
```bash
docker exec -it autopilot-ollama ollama pull llama3.2
```

---

## 4. SSL / HTTPS Setup via Certbot (Production Standard)

If you point a domain name (e.g. `autopilot.yourdomain.com`) to your EC2 Public IP:

1. Install Certbot on the host:
   ```bash
   sudo apt-get install -y certbot python3-certbot-nginx
   ```
2. Temporary stop port 80:
   ```bash
   docker compose stop frontend
   sudo certbot certonly --standalone -d autopilot.yourdomain.com
   ```
3. Mount certificates into `Autopilot-frontend/nginx.conf` and restart the frontend with SSL enabled.

---

## 5. Maintenance & Monitoring Best Practices

1. **Viewing Logs:**
   ```bash
   # Stream backend application logs
   docker compose logs -f backend

   # Stream frontend proxy logs
   docker compose logs -f frontend
   ```

2. **Automated Backups for MySQL:**
   Create a cron job on the host:
   ```bash
   0 2 * * * docker exec autopilot-mysql mysqldump -u root -p$(grep MYSQL_ROOT_PASSWORD .env | cut -d '=' -f2) autopilot | gzip > /home/ubuntu/backups/autopilot_$(date +\%F).sql.gz
   ```

3. **Pruning Docker Storage:**
   Autopilot builds and pulls container layers dynamically. Schedule weekly pruning:
   ```bash
   0 3 * * 0 docker image prune -af --filter "until=168h"
   ```
