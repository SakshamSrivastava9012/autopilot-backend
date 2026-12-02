import { useState, useEffect, useCallback } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../components/Toast';
import API from '../config/api';
import LogTerminal from '../components/LogTerminal';
import ConfigIntelligenceView from '../components/ConfigIntelligenceView';
import DestroyModal from '../components/DestroyModal';
import {
  ArrowLeft, ExternalLink, Trash2, Globe, GitBranch, Server, Database,
  Cpu, CheckCircle2, XCircle, Loader, ShieldCheck, Terminal, Layers
} from 'lucide-react';
import './DeployDetail.css';

export default function DeployDetail() {
  const { id } = useParams();
  const { authFetch, token } = useAuth();
  const { addToast } = useToast();

  const [deployment, setDeployment] = useState(null);
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [complete, setComplete] = useState(false);
  const [activeTab, setActiveTab] = useState('logs');

  // Destroy safety modal
  const [destroyModalOpen, setDestroyModalOpen] = useState(false);
  const [deleting, setDeleting] = useState(false);

  // Fetch deployment details
  const fetchDeployment = useCallback(async () => {
    try {
      const res = await authFetch(API.DEPLOYMENT(id));
      if (res.ok) {
        setDeployment(await res.json());
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [id, authFetch]);

  useEffect(() => {
    fetchDeployment();
    const interval = setInterval(fetchDeployment, 4000);
    return () => clearInterval(interval);
  }, [fetchDeployment]);

  // Real-time SSE log stream
  useEffect(() => {
    if (!token) return;
    const url = API.DEPLOYMENT_LOGS_STREAM(id, token);
    const es = new EventSource(url);

    es.addEventListener('log', (e) => {
      try {
        const logData = JSON.parse(e.data);
        setLogs(prev => [...prev, logData]);
      } catch {}
    });

    es.addEventListener('complete', () => {
      setComplete(true);
      es.close();
    });

    es.onerror = () => {
      // Automatic browser reconnect or close on completion
    };

    return () => es.close();
  }, [id, token]);

  const handleConfirmDestroy = async () => {
    setDeleting(true);
    try {
      const res = await authFetch(API.DELETE_DEPLOYMENT(id), { method: 'DELETE' });
      if (res.ok) {
        addToast('Teardown process started! Terraform destroy auto-approve running...', 'info');
        setDestroyModalOpen(false);
        fetchDeployment();
      } else {
        throw new Error('Failed to initiate teardown');
      }
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setDeleting(false);
    }
  };

  if (loading) return (
    <div className="detail-page">
      <div className="container flex justify-center" style={{ paddingTop: 160 }}>
        <div className="spinner spinner-lg" />
      </div>
    </div>
  );

  if (!deployment) return (
    <div className="detail-page">
      <div className="container text-center" style={{ paddingTop: 160 }}>
        <h2>Deployment Not Found</h2>
        <Link to="/dashboard" className="btn btn-secondary" style={{ marginTop: 20 }}>
          <ArrowLeft size={16} /> Return to Dashboard
        </Link>
      </div>
    </div>
  );

  const isSuccess = deployment.status === 'SUCCESS' || deployment.status === 'RUNNING';
  const isFailed = deployment.status === 'FAILED';
  const isDestroying = deployment.status === 'DESTROYING';
  const isDestroyed = deployment.status === 'DESTROYED';

  return (
    <div className="detail-page">
      <div className="container">
        {/* Back Link */}
        <Link to="/dashboard" className="detail-back">
          <ArrowLeft size={15} /> Back to Dashboard
        </Link>

        {/* Command Center Header */}
        <div className="detail-header animate-fade-in-up">
          <div className="detail-header-info">
            <div className="flex items-center gap-3">
              <h1 className="heading-lg">{deployment.projectName || 'Service Pipeline'}</h1>
              <span className={`badge ${isSuccess ? 'badge-success' : isFailed ? 'badge-error' : isDestroyed ? 'badge-default' : 'badge-warning'}`}>
                {deployment.status?.replace(/_/g, ' ')}
              </span>
            </div>

            <div className="detail-meta">
              <span className="deploy-meta-item"><GitBranch size={13} /> {deployment.branch || 'main'}</span>
              {deployment.deploymentMode && (
                <span className="deploy-meta-item"><Server size={13} /> {deployment.deploymentMode}</span>
              )}
              {deployment.awsRegion && (
                <span className="deploy-meta-item"><Globe size={13} /> {deployment.awsRegion}</span>
              )}
              {deployment.repoUrl && (
                <span className="deploy-meta-item font-mono text-xs">{deployment.repoUrl}</span>
              )}
            </div>
          </div>

          <div className="detail-header-actions">
            {deployment.accessUrl && (
              <a
                href={deployment.accessUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="btn btn-primary btn-lg"
              >
                <ExternalLink size={16} /> Visit Live Site
              </a>
            )}
            <button
              className="btn btn-danger"
              onClick={() => setDestroyModalOpen(true)}
              disabled={isDestroying || isDestroyed}
            >
              <Trash2 size={16} /> Teardown Infra
            </button>
          </div>
        </div>

        {/* Status Banner */}
        <div className={`detail-status-banner ${isSuccess ? 'success' : isFailed ? 'error' : 'active'} animate-fade-in-up stagger-1`}>
          <div className="status-banner-icon">
            {isSuccess ? <CheckCircle2 size={24} /> : isFailed ? <XCircle size={24} /> : <Loader size={24} className="spinning" />}
          </div>
          <div style={{ flex: 1 }}>
            <div className="status-banner-title">
              {isSuccess ? 'Deployment Live & Protected' : isFailed ? 'Pipeline Execution Failed' : isDestroying ? 'Terraform Teardown in Progress...' : `Current Stage: ${deployment.status?.replace(/_/g, ' ')}`}
            </div>
            {deployment.accessUrl && isSuccess && (
              <a href={deployment.accessUrl} target="_blank" rel="noopener noreferrer" className="status-banner-url font-mono">
                {deployment.accessUrl}
              </a>
            )}
          </div>
        </div>

        {/* Specs Overview Grid */}
        <div className="detail-info-grid animate-fade-in-up stagger-2">
          {deployment.publicIp && (
            <div className="detail-info-card card">
              <span className="detail-info-label">Public IP</span>
              <span className="detail-info-value font-mono">{deployment.publicIp}</span>
            </div>
          )}
          {deployment.ec2InstanceId && (
            <div className="detail-info-card card">
              <span className="detail-info-label">EC2 Instance ID</span>
              <span className="detail-info-value font-mono">{deployment.ec2InstanceId}</span>
            </div>
          )}
          {deployment.detectedDatabases && (
            <div className="detail-info-card card">
              <span className="detail-info-label flex items-center gap-1"><Database size={13} /> Databases</span>
              <span className="detail-info-value">{deployment.detectedDatabases}</span>
            </div>
          )}
          {deployment.strategyUsed && (
            <div className="detail-info-card card">
              <span className="detail-info-label flex items-center gap-1"><Cpu size={13} /> Strategy</span>
              <span className="detail-info-value">{deployment.strategyUsed}</span>
            </div>
          )}
        </div>

        {/* Operations Workspace Tabs */}
        <div className="detail-workspace animate-fade-in-up stagger-3">
          <div className="workspace-tabs">
            <button
              className={`workspace-tab ${activeTab === 'logs' ? 'active' : ''}`}
              onClick={() => setActiveTab('logs')}
            >
              <Terminal size={15} /> Real-Time Console Stream
            </button>
            <button
              className={`workspace-tab ${activeTab === 'config' ? 'active' : ''}`}
              onClick={() => setActiveTab('config')}
            >
              <Layers size={15} /> AI Config Intelligence
            </button>
            <button
              className={`workspace-tab ${activeTab === 'infra' ? 'active' : ''}`}
              onClick={() => setActiveTab('infra')}
            >
              <ShieldCheck size={15} /> Cloud & Terraform Specs
            </button>
          </div>

          <div className="workspace-content" style={{ marginTop: 20 }}>
            {activeTab === 'logs' && (
              <LogTerminal
                logs={logs}
                isStreaming={!complete}
                complete={complete}
                onClear={() => setLogs([])}
              />
            )}

            {activeTab === 'config' && (
              <ConfigIntelligenceView deploymentId={id} />
            )}

            {activeTab === 'infra' && (
              <div className="card animate-fade-in">
                <h3 className="heading-md" style={{ marginBottom: 16 }}>Infrastructure Architecture Specs</h3>
                <div className="review-grid">
                  <div className="review-item"><span className="review-label">Deployment Mode</span><span className="review-value">{deployment.deploymentMode || 'MANAGED'}</span></div>
                  <div className="review-item"><span className="review-label">AWS Region</span><span className="review-value font-mono">{deployment.awsRegion || 'ap-south-1'}</span></div>
                  {deployment.awsRoleArn && <div className="review-item"><span className="review-label">IAM Role ARN</span><span className="review-value font-mono text-xs">{deployment.awsRoleArn}</span></div>}
                  {deployment.rdsEndpoint && <div className="review-item"><span className="review-label">AWS RDS Endpoint</span><span className="review-value font-mono text-xs">{deployment.rdsEndpoint}</span></div>}
                  {deployment.secretsArn && <div className="review-item"><span className="review-label">Secrets Manager ARN</span><span className="review-value font-mono text-xs">{deployment.secretsArn}</span></div>}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Destroy Confirmation Modal */}
      <DestroyModal
        isOpen={destroyModalOpen}
        onClose={() => setDestroyModalOpen(false)}
        onConfirm={handleConfirmDestroy}
        projectName={deployment.projectName}
        loading={deleting}
      />
    </div>
  );
}
