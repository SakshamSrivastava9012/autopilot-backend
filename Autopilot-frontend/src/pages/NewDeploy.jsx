import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../components/Toast';
import API from '../config/api';
import EnvVarEditor from '../components/EnvVarEditor';
import {
  Rocket, GitBranch, Cloud, Globe, ArrowRight, ArrowLeft,
  Server, Zap, ShieldCheck, CheckCircle2
} from 'lucide-react';
import './NewDeploy.css';

const REGIONS = [
  { value: 'ap-south-1', label: 'Asia Pacific (Mumbai)', code: 'ap-south-1' },
  { value: 'us-east-1', label: 'US East (N. Virginia)', code: 'us-east-1' },
  { value: 'us-west-2', label: 'US West (Oregon)', code: 'us-west-2' },
  { value: 'eu-west-1', label: 'EU (Ireland)', code: 'eu-west-1' },
  { value: 'eu-central-1', label: 'EU (Frankfurt)', code: 'eu-central-1' },
  { value: 'ap-southeast-1', label: 'Asia Pacific (Singapore)', code: 'ap-southeast-1' },
  { value: 'ap-northeast-1', label: 'Asia Pacific (Tokyo)', code: 'ap-northeast-1' },
  { value: 'sa-east-1', label: 'South America (São Paulo)', code: 'sa-east-1' },
];

export default function NewDeploy() {
  const { authFetch } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const [form, setForm] = useState({
    repoUrl: '',
    branch: 'main',
    projectName: '',
    deploymentMode: 'MANAGED',
    awsRoleArn: '',
    awsRegion: 'ap-south-1',
    buildCommand: '',
    startCommand: '',
    port: '',
    environment: 'production',
    expectedUsers: '',
    envVars: [],
  });

  const set = (key, val) => setForm(prev => ({ ...prev, [key]: val }));

  // Helper to extract project name from GitHub URL automatically
  const handleRepoUrlChange = (val) => {
    set('repoUrl', val);
    if (val && !form.projectName) {
      const parts = val.replace(/\.git$/, '').split('/');
      const last = parts[parts.length - 1];
      if (last) {
        set('projectName', last.toLowerCase().replace(/[^a-z0-9-]/g, '-'));
      }
    }
  };

  const handleNextStep1 = () => {
    setError('');
    if (!form.repoUrl) { setError('GitHub Repository URL is required'); return; }
    if (!form.projectName) { setError('Project name is required'); return; }
    if (form.deploymentMode === 'BYOC' && !form.awsRoleArn) {
      setError('AWS IAM Role ARN is required when choosing Bring Your Own Cloud (BYOC) mode');
      return;
    }
    setStep(2);
  };

  const handleSubmit = async () => {
    setError('');
    setLoading(true);
    try {
      const envVarsMap = {};
      form.envVars.forEach(({ key, value }) => {
        if (key && key.trim()) {
          envVarsMap[key.trim()] = value;
        }
      });

      const body = {
        repoUrl: form.repoUrl,
        branch: form.branch || 'main',
        projectName: form.projectName,
        deploymentMode: form.deploymentMode,
        awsRoleArn: form.deploymentMode === 'BYOC' ? form.awsRoleArn : undefined,
        awsRegion: form.awsRegion,
        buildCommand: form.buildCommand || undefined,
        startCommand: form.startCommand || undefined,
        port: form.port ? parseInt(form.port) : undefined,
        environment: form.environment,
        expectedUsers: form.expectedUsers ? parseInt(form.expectedUsers) : undefined,
        envVars: Object.keys(envVarsMap).length > 0 ? envVarsMap : undefined,
      };

      const res = await authFetch(API.DEPLOYMENTS, {
        method: 'POST',
        body: JSON.stringify(body),
      });

      if (!res.ok) {
        const err = await res.text();
        throw new Error(err || 'Deployment failed to initialize');
      }

      const deployment = await res.json();
      addToast(`Deployment pipeline launched for ${deployment.projectName}!`, 'success');
      navigate(`/deploy/${deployment.id}`);
    } catch (err) {
      setError(err.message);
      addToast(err.message, 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="newdeploy-page">
      <div className="container container-narrow">
        <div className="newdeploy-header animate-fade-in-up">
          <div className="badge badge-info" style={{ marginBottom: 8 }}>
            <Zap size={13} /> Zero-Config Deployment Pipeline
          </div>
          <h1 className="heading-lg">
            Deploy New <span className="text-gradient">Service</span>
          </h1>
          <p className="text-muted">
            Connect your repository. Autopilot auto-detects framework specifications, provisions AWS infrastructure, and deploys containers live.
          </p>
        </div>

        {/* Wizard Progress Stepper */}
        <div className="newdeploy-progress animate-fade-in-up stagger-1">
          {[
            { stepNum: 1, title: 'Repository & Cloud Mode' },
            { stepNum: 2, title: 'Build & Environment' },
            { stepNum: 3, title: 'Review & Launch' },
          ].map((s) => (
            <div
              key={s.stepNum}
              className={`progress-step ${step > s.stepNum ? 'done' : ''} ${step === s.stepNum ? 'active' : ''}`}
            >
              <div className="progress-dot">{step > s.stepNum ? '✓' : s.stepNum}</div>
              <span>{s.title}</span>
            </div>
          ))}
          <div className="progress-bar">
            <div className="progress-fill" style={{ width: `${((step - 1) / 2) * 100}%` }} />
          </div>
        </div>

        {error && (
          <div className="badge badge-error" style={{ width: '100%', padding: '12px 16px', marginBottom: 20, fontSize: '0.85rem' }}>
            {error}
          </div>
        )}

        {/* STEP 1: Repository & Mode */}
        {step === 1 && (
          <div className="newdeploy-step animate-fade-in-up">
            <div className="step-section card">
              <h3 className="step-section-title">
                <GitBranch size={18} color="var(--brand-accent-light)" /> Git Repository Details
              </h3>

              <div className="input-group">
                <label htmlFor="repo-url">GitHub Repository URL *</label>
                <input
                  id="repo-url"
                  type="url"
                  className="input input-mono"
                  placeholder="https://github.com/org/repo-name"
                  value={form.repoUrl}
                  onChange={e => handleRepoUrlChange(e.target.value)}
                  autoFocus
                />
              </div>

              <div className="form-row">
                <div className="input-group">
                  <label htmlFor="project-name">Project Identifier *</label>
                  <input
                    id="project-name"
                    type="text"
                    className="input"
                    placeholder="my-awesome-service"
                    value={form.projectName}
                    onChange={e => set('projectName', e.target.value)}
                  />
                </div>

                <div className="input-group">
                  <label htmlFor="branch">Git Branch</label>
                  <input
                    id="branch"
                    type="text"
                    className="input input-mono"
                    placeholder="main"
                    value={form.branch}
                    onChange={e => set('branch', e.target.value)}
                  />
                </div>
              </div>
            </div>

            <div className="step-section card">
              <h3 className="step-section-title">
                <Cloud size={18} color="var(--brand-primary-light)" /> Cloud Deployment Routing Mode
              </h3>

              <div className="mode-selector">
                <button
                  type="button"
                  className={`mode-option ${form.deploymentMode === 'MANAGED' ? 'active' : ''}`}
                  onClick={() => set('deploymentMode', 'MANAGED')}
                  id="mode-managed"
                >
                  <div className="mode-icon"><Rocket size={22} /></div>
                  <div className="mode-option-text">
                    <strong>Managed Platform Role</strong>
                    <span>Standard platform AWS infrastructure managed by Autopilot engine</span>
                  </div>
                </button>

                <button
                  type="button"
                  className={`mode-option ${form.deploymentMode === 'BYOC' ? 'active' : ''}`}
                  onClick={() => set('deploymentMode', 'BYOC')}
                  id="mode-byoc"
                >
                  <div className="mode-icon cyan"><Globe size={22} /></div>
                  <div className="mode-option-text">
                    <strong>Bring Your Own Cloud (BYOC)</strong>
                    <span>Provision resources inside your customer AWS account via IAM Role Assumption</span>
                  </div>
                </button>
              </div>

              {form.deploymentMode === 'BYOC' && (
                <div className="byoc-fields animate-fade-in">
                  <div className="input-group">
                    <label htmlFor="aws-arn">AWS IAM Role ARN *</label>
                    <input
                      id="aws-arn"
                      type="text"
                      className="input input-mono"
                      placeholder="arn:aws:iam::123456789012:role/AutopilotDeploymentRole"
                      value={form.awsRoleArn}
                      onChange={e => set('awsRoleArn', e.target.value)}
                    />
                    <span className="text-muted text-xs">Must accept STS AssumeRole trust relationship</span>
                  </div>
                </div>
              )}

              <div className="input-group" style={{ marginTop: 16 }}>
                <label htmlFor="aws-region">Target AWS Region</label>
                <select
                  id="aws-region"
                  className="input"
                  value={form.awsRegion}
                  onChange={e => set('awsRegion', e.target.value)}
                >
                  {REGIONS.map(r => (
                    <option key={r.value} value={r.value}>{r.label} — {r.code}</option>
                  ))}
                </select>
              </div>
            </div>

            <div className="step-actions">
              <div />
              <button className="btn btn-primary btn-lg" onClick={handleNextStep1}>
                Next: Build Config <ArrowRight size={16} />
              </button>
            </div>
          </div>
        )}

        {/* STEP 2: Build & Environment */}
        {step === 2 && (
          <div className="newdeploy-step animate-fade-in-up">
            <div className="step-section card">
              <h3 className="step-section-title">
                <Server size={18} color="var(--brand-accent-light)" /> Build & Execution Overrides
                <span className="text-muted text-xs" style={{ fontWeight: 400, marginLeft: 8 }}>
                  (Optional — AI intelligence auto-detects from package.json / pom.xml)
                </span>
              </h3>

              <div className="form-row">
                <div className="input-group">
                  <label>Custom Build Command</label>
                  <input
                    className="input input-mono"
                    placeholder="e.g. npm run build || mvn clean package"
                    value={form.buildCommand}
                    onChange={e => set('buildCommand', e.target.value)}
                  />
                </div>
                <div className="input-group">
                  <label>Custom Start Command</label>
                  <input
                    className="input input-mono"
                    placeholder="e.g. npm start || java -jar target/app.jar"
                    value={form.startCommand}
                    onChange={e => set('startCommand', e.target.value)}
                  />
                </div>
              </div>

              <div className="form-row">
                <div className="input-group">
                  <label>Container Target Port</label>
                  <input
                    className="input input-mono"
                    type="number"
                    placeholder="3000 or 8080"
                    value={form.port}
                    onChange={e => set('port', e.target.value)}
                  />
                </div>
                <div className="input-group">
                  <label htmlFor="expected-users">Expected Traffic Concurrency</label>
                  <input
                    id="expected-users"
                    className="input"
                    type="number"
                    placeholder="1000"
                    value={form.expectedUsers}
                    onChange={e => set('expectedUsers', e.target.value)}
                  />
                </div>
              </div>
            </div>

            <div className="step-section card">
              <EnvVarEditor
                envVars={form.envVars}
                onChange={envs => set('envVars', envs)}
              />
            </div>

            <div className="step-actions">
              <button className="btn btn-secondary" onClick={() => setStep(1)}>
                <ArrowLeft size={16} /> Back
              </button>
              <button className="btn btn-primary btn-lg" onClick={() => setStep(3)}>
                Review Pre-Flight <ArrowRight size={16} />
              </button>
            </div>
          </div>
        )}

        {/* STEP 3: Pre-Flight Review */}
        {step === 3 && (
          <div className="newdeploy-step animate-fade-in-up">
            <div className="review-card card">
              <div className="flex items-center justify-between" style={{ marginBottom: 20 }}>
                <h3 className="step-section-title" style={{ margin: 0 }}>
                  <ShieldCheck size={20} color="var(--status-success)" /> Pre-Flight Launch Verification
                </h3>
                <span className="badge badge-success"><CheckCircle2 size={13} /> Ready</span>
              </div>

              <div className="review-grid">
                <div className="review-item">
                  <span className="review-label">Service Identifier</span>
                  <span className="review-value font-mono">{form.projectName}</span>
                </div>
                <div className="review-item">
                  <span className="review-label">GitHub Repository</span>
                  <span className="review-value font-mono" style={{ fontSize: '0.8rem' }}>{form.repoUrl}</span>
                </div>
                <div className="review-item">
                  <span className="review-label">Target Branch</span>
                  <span className="review-value font-mono">{form.branch || 'main'}</span>
                </div>
                <div className="review-item">
                  <span className="review-label">Deployment Mode</span>
                  <span className="review-value">
                    <span className={`badge ${form.deploymentMode === 'MANAGED' ? 'badge-info' : 'badge-warning'}`}>
                      {form.deploymentMode}
                    </span>
                  </span>
                </div>
                <div className="review-item">
                  <span className="review-label">AWS Region</span>
                  <span className="review-value font-mono">{form.awsRegion}</span>
                </div>
                <div className="review-item">
                  <span className="review-label">Environment Variables</span>
                  <span className="review-value">
                    {form.envVars.filter(e => e.key).length} keys specified
                  </span>
                </div>
              </div>
            </div>

            <div className="step-actions">
              <button className="btn btn-secondary" onClick={() => setStep(2)}>
                <ArrowLeft size={16} /> Back
              </button>
              <button
                className="btn btn-primary btn-lg"
                onClick={handleSubmit}
                disabled={loading}
                id="deploy-submit"
              >
                {loading ? (
                  <><span className="spinner" /> Provisioning Infrastructure...</>
                ) : (
                  <><Rocket size={18} /> Launch Automated Pipeline</>
                )}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
