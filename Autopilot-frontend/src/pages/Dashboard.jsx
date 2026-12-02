import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useToast } from '../components/Toast';
import API from '../config/api';
import DestroyModal from '../components/DestroyModal';
import {
  Plus, Rocket, ExternalLink, Trash2, GitBranch, Clock, Server,
  RefreshCw, Search, Globe, Activity, LayoutGrid, List, CheckCircle2, ShieldCheck
} from 'lucide-react';
import './Dashboard.css';

const STATUS_MAP = {
  PENDING: { badge: 'badge-warning', dot: 'status-dot-warning status-dot-pulse', label: 'Pending Queue' },
  CLONING: { badge: 'badge-info', dot: 'status-dot-info status-dot-pulse', label: 'Cloning Repository' },
  ANALYZING: { badge: 'badge-info', dot: 'status-dot-info status-dot-pulse', label: 'AI Code Analysis' },
  BUILDING_IMAGE: { badge: 'badge-info', dot: 'status-dot-info status-dot-pulse', label: 'Building Docker Image' },
  IMAGE_BUILT: { badge: 'badge-info', dot: 'status-dot-info', label: 'Image Ready' },
  PUSHING_IMAGE: { badge: 'badge-info', dot: 'status-dot-info status-dot-pulse', label: 'Pushing to ECR' },
  IMAGE_PUSHED: { badge: 'badge-info', dot: 'status-dot-info', label: 'ECR Push Done' },
  PROVISIONING_INFRA: { badge: 'badge-warning', dot: 'status-dot-warning status-dot-pulse', label: 'Terraform Infra Provisioning' },
  INFRA_CREATED: { badge: 'badge-info', dot: 'status-dot-info', label: 'AWS Instance Provisioned' },
  DEPLOYING: { badge: 'badge-warning', dot: 'status-dot-warning status-dot-pulse', label: 'SSM Launching Service' },
  RUNNING: { badge: 'badge-success', dot: 'status-dot-success', label: 'Active & Live' },
  SUCCESS: { badge: 'badge-success', dot: 'status-dot-success', label: 'Live' },
  FAILED: { badge: 'badge-error', dot: 'status-dot-error', label: 'Pipeline Failed' },
  DESTROYING: { badge: 'badge-error', dot: 'status-dot-error status-dot-pulse', label: 'Terraform Destroying...' },
  DESTROYED: { badge: 'badge-default', dot: '', label: 'Destroyed' },
};

export default function Dashboard() {
  const { authFetch } = useAuth();
  const { addToast } = useToast();
  const [deployments, setDeployments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [viewMode, setViewMode] = useState('grid');

  // Teardown modal state
  const [destroyTarget, setDestroyTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const fetchDeployments = useCallback(async () => {
    try {
      const res = await authFetch(API.DEPLOYMENTS);
      if (res.ok) {
        setDeployments(await res.json());
      }
    } catch (err) {
      console.error('Failed to fetch deployments:', err);
    } finally {
      setLoading(false);
    }
  }, [authFetch]);

  useEffect(() => {
    fetchDeployments();
  }, [fetchDeployments]);

  // Auto-polling when active pipelines are processing
  useEffect(() => {
    const hasActive = deployments.some(d => !['SUCCESS', 'RUNNING', 'FAILED', 'DESTROYED'].includes(d.status));
    if (!hasActive) return;
    const interval = setInterval(fetchDeployments, 4000);
    return () => clearInterval(interval);
  }, [deployments, fetchDeployments]);

  const handleConfirmDestroy = async () => {
    if (!destroyTarget) return;
    setDeleting(true);
    try {
      const res = await authFetch(API.DELETE_DEPLOYMENT(destroyTarget.id), { method: 'DELETE' });
      if (res.ok) {
        addToast(`Infrastructure teardown initiated for ${destroyTarget.projectName}`, 'info');
        fetchDeployments();
      } else {
        throw new Error('Failed to destroy deployment');
      }
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setDeleting(false);
      setDestroyTarget(null);
    }
  };

  const filtered = deployments.filter(d => {
    const matchesSearch =
      d.projectName?.toLowerCase().includes(search.toLowerCase()) ||
      d.repoUrl?.toLowerCase().includes(search.toLowerCase()) ||
      d.awsRegion?.toLowerCase().includes(search.toLowerCase());

    if (!matchesSearch) return false;

    if (statusFilter === 'LIVE') return d.status === 'SUCCESS' || d.status === 'RUNNING';
    if (statusFilter === 'BUILDING') return !['SUCCESS', 'RUNNING', 'FAILED', 'DESTROYED'].includes(d.status);
    if (statusFilter === 'FAILED') return d.status === 'FAILED';
    if (statusFilter === 'DESTROYED') return d.status === 'DESTROYED' || d.status === 'DESTROYING';

    return true;
  });

  const totalCount = deployments.length;
  const liveCount = deployments.filter(d => d.status === 'SUCCESS' || d.status === 'RUNNING').length;
  const buildingCount = deployments.filter(d => !['SUCCESS', 'RUNNING', 'FAILED', 'DESTROYED'].includes(d.status)).length;
  const healthyRate = totalCount > 0 ? Math.round((liveCount / totalCount) * 100) : 100;

  return (
    <div className="dashboard-page">
      <div className="container">
        {/* Ops Header */}
        <div className="dash-header animate-fade-in-up">
          <div>
            <div className="flex items-center gap-2" style={{ marginBottom: 4 }}>
              <span className="badge badge-info"><ShieldCheck size={13} /> Production Environment</span>
            </div>
            <h1 className="heading-lg">
              Cloud Operations Center
            </h1>
            <p className="text-muted">
              Monitoring automated deployments, BYOC infrastructure, and container lifecycle.
            </p>
          </div>
          <Link to="/deploy/new" className="btn btn-primary btn-lg" id="new-deploy-btn">
            <Plus size={18} /> New Deployment
          </Link>
        </div>

        {/* Platform Stat Metrics Bar */}
        <div className="dash-stats-grid animate-fade-in-up stagger-1">
          <div className="dash-stat-card">
            <div className="stat-card-icon brand"><Rocket size={20} /></div>
            <div>
              <div className="stat-card-val">{totalCount}</div>
              <div className="stat-card-lbl">Total Services</div>
            </div>
          </div>

          <div className="dash-stat-card">
            <div className="stat-card-icon success"><Activity size={20} /></div>
            <div>
              <div className="stat-card-val text-gradient">{liveCount}</div>
              <div className="stat-card-lbl">Live EC2 Instances</div>
            </div>
          </div>

          <div className="dash-stat-card">
            <div className="stat-card-icon warning"><Clock size={20} /></div>
            <div>
              <div className="stat-card-val">{buildingCount}</div>
              <div className="stat-card-lbl">Pipeline Tasks</div>
            </div>
          </div>

          <div className="dash-stat-card">
            <div className="stat-card-icon cyan"><CheckCircle2 size={20} /></div>
            <div>
              <div className="stat-card-val">{healthyRate}%</div>
              <div className="stat-card-lbl">Service Health Rate</div>
            </div>
          </div>
        </div>

        {/* Toolbar & Filters */}
        <div className="dash-toolbar animate-fade-in-up stagger-2">
          {/* Status Filter Tabs */}
          <div className="dash-filter-tabs">
            {[
              { id: 'ALL', label: 'All Services' },
              { id: 'LIVE', label: 'Live' },
              { id: 'BUILDING', label: 'In Progress' },
              { id: 'FAILED', label: 'Failed' },
              { id: 'DESTROYED', label: 'Destroyed' },
            ].map(tab => (
              <button
                key={tab.id}
                className={`filter-tab ${statusFilter === tab.id ? 'active' : ''}`}
                onClick={() => setStatusFilter(tab.id)}
              >
                {tab.label}
              </button>
            ))}
          </div>

          <div className="dash-toolbar-right">
            {/* Search Input */}
            <div className="dash-search-box">
              <Search size={15} className="search-icon" />
              <input
                type="text"
                placeholder="Filter services by name, repo..."
                value={search}
                onChange={e => setSearch(e.target.value)}
                id="search-deployments"
              />
            </div>

            {/* View Mode Toggle */}
            <div className="view-toggle-group">
              <button
                className={`view-btn ${viewMode === 'grid' ? 'active' : ''}`}
                onClick={() => setViewMode('grid')}
                title="Grid View"
              >
                <LayoutGrid size={16} />
              </button>
              <button
                className={`view-btn ${viewMode === 'table' ? 'active' : ''}`}
                onClick={() => setViewMode('table')}
                title="List View"
              >
                <List size={16} />
              </button>
            </div>

            <button className="btn btn-secondary btn-icon" onClick={fetchDeployments} title="Refresh">
              <RefreshCw size={16} />
            </button>
          </div>
        </div>

        {/* Deployments List */}
        {loading ? (
          <div className="dash-loading-grid">
            {[...Array(4)].map((_, i) => (
              <div key={i} className="skeleton" style={{ height: 160, borderRadius: 'var(--radius-lg)' }} />
            ))}
          </div>
        ) : filtered.length === 0 ? (
          <div className="dash-empty animate-fade-in-up card">
            <div className="empty-icon-wrap"><Rocket size={40} /></div>
            <h3>No deployments match filter</h3>
            <p className="text-muted">Deploy a new app from GitHub to provision automated infrastructure.</p>
            <Link to="/deploy/new" className="btn btn-primary" style={{ marginTop: 16 }}>
              <Plus size={16} /> Create New Deployment
            </Link>
          </div>
        ) : viewMode === 'grid' ? (
          <div className="dash-grid animate-fade-in-up stagger-3">
            {filtered.map(d => {
              const s = STATUS_MAP[d.status] || STATUS_MAP.PENDING;
              return (
                <div key={d.id} className="deploy-card card card-interactive" id={`deploy-${d.id}`}>
                  <div className="deploy-card-top">
                    <div>
                      <Link to={`/deploy/${d.id}`} className="deploy-card-title">
                        {d.projectName || 'Untitled Service'}
                      </Link>
                      <div className="deploy-card-repo">
                        <GitBranch size={13} />
                        <span>{d.branch || 'main'}</span>
                        <span className="dot-sep">•</span>
                        <span className="mono-text">{d.repoUrl?.replace('https://github.com/', '') || 'git'}</span>
                      </div>
                    </div>

                    <span className={`badge ${s.badge}`}>
                      {s.dot && <span className={`status-dot ${s.dot}`} />}
                      {s.label}
                    </span>
                  </div>

                  <div className="deploy-card-badges">
                    {d.deploymentMode && (
                      <span className="deploy-meta-tag"><Server size={12} /> {d.deploymentMode}</span>
                    )}
                    {d.awsRegion && (
                      <span className="deploy-meta-tag"><Globe size={12} /> {d.awsRegion}</span>
                    )}
                    {d.publicIp && (
                      <span className="deploy-meta-tag font-mono">{d.publicIp}</span>
                    )}
                  </div>

                  <div className="deploy-card-actions">
                    {d.accessUrl ? (
                      <a
                        href={d.accessUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="btn btn-primary btn-sm"
                      >
                        <ExternalLink size={14} /> Visit Site
                      </a>
                    ) : (
                      <div />
                    )}

                    <div className="flex items-center gap-2">
                      <Link to={`/deploy/${d.id}`} className="btn btn-secondary btn-sm">
                        Logs & Intelligence
                      </Link>
                      <button
                        className="btn btn-danger btn-icon btn-sm"
                        onClick={() => setDestroyTarget(d)}
                        disabled={d.status === 'DESTROYING' || d.status === 'DESTROYED'}
                        title="Teardown infrastructure"
                      >
                        <Trash2 size={14} />
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          /* Table View */
          <div className="dash-table-wrap card animate-fade-in-up">
            <table className="dash-table">
              <thead>
                <tr>
                  <th>Service</th>
                  <th>Status</th>
                  <th>Mode</th>
                  <th>Region</th>
                  <th>IP Address</th>
                  <th style={{ textAlign: 'right' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map(d => {
                  const s = STATUS_MAP[d.status] || STATUS_MAP.PENDING;
                  return (
                    <tr key={d.id}>
                      <td>
                        <Link to={`/deploy/${d.id}`} className="table-service-name">
                          {d.projectName}
                        </Link>
                        <div className="table-service-sub">{d.repoUrl}</div>
                      </td>
                      <td>
                        <span className={`badge ${s.badge}`}>
                          {s.dot && <span className={`status-dot ${s.dot}`} />}
                          {s.label}
                        </span>
                      </td>
                      <td><span className="badge badge-default">{d.deploymentMode || 'MANAGED'}</span></td>
                      <td><span className="text-sm font-mono">{d.awsRegion}</span></td>
                      <td><span className="text-sm font-mono">{d.publicIp || '—'}</span></td>
                      <td style={{ textAlign: 'right' }}>
                        <div className="flex items-center justify-center gap-2" style={{ justifyContent: 'flex-end' }}>
                          {d.accessUrl && (
                            <a href={d.accessUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary btn-sm">
                              <ExternalLink size={13} />
                            </a>
                          )}
                          <Link to={`/deploy/${d.id}`} className="btn btn-secondary btn-sm">
                            Details
                          </Link>
                          <button
                            className="btn btn-danger btn-icon btn-sm"
                            onClick={() => setDestroyTarget(d)}
                            disabled={d.status === 'DESTROYING' || d.status === 'DESTROYED'}
                          >
                            <Trash2 size={13} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Safety Confirmation Modal */}
      <DestroyModal
        isOpen={Boolean(destroyTarget)}
        onClose={() => setDestroyTarget(null)}
        onConfirm={handleConfirmDestroy}
        projectName={destroyTarget?.projectName}
        loading={deleting}
      />
    </div>
  );
}
