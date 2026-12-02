import { useState, useEffect } from 'react';
import { Cpu, Database, Lock, Server, Key, Terminal, RefreshCw, CheckCircle2, ShieldCheck, Zap } from 'lucide-react';
import { useAuth } from '../hooks/useAuth';
import API from '../config/api';
import './ConfigIntelligenceView.css';

export default function ConfigIntelligenceView({ deploymentId }) {
  const { authFetch } = useAuth();
  const [config, setConfig] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const fetchConfig = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await authFetch(API.CONFIG_INTELLIGENCE(deploymentId));
      if (!res.ok) {
        throw new Error('Failed to load configuration intelligence');
      }
      const data = await res.json();
      setConfig(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (deploymentId) fetchConfig();
  }, [deploymentId]);

  if (loading) {
    return (
      <div className="config-intel-card card">
        <div className="config-intel-header">
          <div className="flex items-center gap-3">
            <Cpu className="spinning" size={20} color="var(--brand-accent)" />
            <span>Analyzing Repository Intelligence...</span>
          </div>
        </div>
        <div className="skeleton" style={{ height: 120, marginTop: 16 }} />
      </div>
    );
  }

  if (error || !config) {
    return (
      <div className="config-intel-card card">
        <div className="config-intel-header justify-between">
          <div className="flex items-center gap-2">
            <Cpu size={20} color="var(--text-muted)" />
            <span className="text-secondary">Config Intelligence Status</span>
          </div>
          <button className="btn btn-ghost btn-sm" onClick={fetchConfig}>
            <RefreshCw size={14} /> Retry
          </button>
        </div>
        <p className="text-muted text-sm" style={{ marginTop: 12 }}>
          Intelligence metrics will populate automatically as deployment pipeline completes.
        </p>
      </div>
    );
  }

  return (
    <div className="config-intel-container animate-fade-in-up">
      {/* Overview Banner */}
      <div className="config-intel-banner">
        <div className="intel-banner-badge">
          <ShieldCheck size={16} />
          <span>AI Intelligence Engine Active</span>
        </div>
        <div className="intel-banner-grid">
          <div className="intel-banner-stat">
            <span className="intel-stat-label">Strategy Detected</span>
            <span className="intel-stat-val text-gradient">{config.strategyUsed || 'Auto-Detect'}</span>
          </div>
          <div className="intel-banner-stat">
            <span className="intel-stat-label">Runtime Spec</span>
            <span className="intel-stat-val font-mono">{config.runtimeVersion || 'Standard container'}</span>
          </div>
          <div className="intel-banner-stat">
            <span className="intel-stat-label">Secrets Secured</span>
            <span className="intel-stat-val">{config.secretCount || 0} keys</span>
          </div>
          <div className="intel-banner-stat">
            <span className="intel-stat-label">Env Variables</span>
            <span className="intel-stat-val">{config.envVarCount || 0} variables</span>
          </div>
        </div>
      </div>

      {/* Grid Specs */}
      <div className="config-intel-grid">
        {/* Commands Card */}
        <div className="intel-card card">
          <div className="intel-card-header">
            <Terminal size={18} className="intel-icon" />
            <h4 className="intel-card-title">Build & Execution Commands</h4>
          </div>
          <div className="intel-card-body">
            <div className="intel-row">
              <span className="intel-label">Build Command</span>
              <code className="intel-code">{config.buildCommand || 'N/A (Dockerfile inferred)'}</code>
            </div>
            <div className="intel-row">
              <span className="intel-label">Start Command</span>
              <code className="intel-code">{config.startCommand || 'N/A (ENTRYPOINT inferred)'}</code>
            </div>
          </div>
        </div>

        {/* Database & Provisioning Card */}
        <div className="intel-card card">
          <div className="intel-card-header">
            <Database size={18} className="intel-icon success" />
            <h4 className="intel-card-title">Provisioned Database Infra</h4>
          </div>
          <div className="intel-card-body">
            <div className="intel-row">
              <span className="intel-label">Detected Engine</span>
              <span className="intel-value font-mono">
                {config.detectedDatabases ? (
                  <span className="badge badge-success"><CheckCircle2 size={12} /> {config.detectedDatabases}</span>
                ) : (
                  <span className="text-muted text-xs">No DB dependency detected</span>
                )}
              </span>
            </div>
            {config.rdsEndpoint && (
              <div className="intel-row">
                <span className="intel-label">RDS Endpoint</span>
                <code className="intel-code">{config.rdsEndpoint}</code>
              </div>
            )}
            {config.detectedCaches && (
              <div className="intel-row">
                <span className="intel-label">Cache Engine</span>
                <span className="intel-value font-mono">{config.detectedCaches}</span>
              </div>
            )}
          </div>
        </div>

        {/* Security & Cloud Secrets */}
        <div className="intel-card card intel-card-wide">
          <div className="intel-card-header">
            <Lock size={18} className="intel-icon cyan" />
            <h4 className="intel-card-title">AWS Secrets Manager Vault</h4>
          </div>
          <div className="intel-card-body">
            {config.secretsArn ? (
              <div className="intel-row">
                <span className="intel-label">Secrets Manager ARN</span>
                <code className="intel-code" style={{ fontSize: '0.78rem' }}>{config.secretsArn}</code>
              </div>
            ) : (
              <p className="text-muted text-sm">
                No external AWS Secrets Manager ARN bound. Local environment variables injected securely into container runtime.
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
