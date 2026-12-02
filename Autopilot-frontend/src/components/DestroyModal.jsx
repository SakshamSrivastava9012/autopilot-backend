import { useState } from 'react';
import { AlertTriangle, Trash2, X, ShieldAlert } from 'lucide-react';
import './DestroyModal.css';

export default function DestroyModal({ isOpen, onClose, onConfirm, projectName, loading }) {
  const [confirmText, setConfirmText] = useState('');

  if (!isOpen) return null;

  const isConfirmed = confirmText.trim().toLowerCase() === (projectName || 'destroy').trim().toLowerCase();

  const handleSubmit = (e) => {
    e.preventDefault();
    if (isConfirmed) {
      onConfirm();
    }
  };

  return (
    <div className="modal-backdrop animate-fade-in">
      <div className="modal-card animate-fade-in-up">
        <div className="modal-header">
          <div className="modal-title-row">
            <div className="modal-icon-danger">
              <ShieldAlert size={22} />
            </div>
            <div>
              <h3 className="modal-title">Destroy AWS Infrastructure</h3>
              <span className="modal-subtitle">Permanent teardown of live cloud resources</span>
            </div>
          </div>
          <button className="modal-close-btn" onClick={onClose} disabled={loading}>
            <X size={18} />
          </button>
        </div>

        <div className="modal-body">
          <div className="modal-warning-box">
            <AlertTriangle size={18} className="modal-warning-icon" />
            <div>
              <strong>This action is irreversible.</strong>
              <p>
                Autopilot will run Terraform destroy auto-approve to dismantle EC2 instances, RDS databases, AWS Secrets Manager entries, security groups, and containers for <code>{projectName}</code>.
              </p>
            </div>
          </div>

          <form onSubmit={handleSubmit} className="input-group" style={{ marginTop: 16 }}>
            <label htmlFor="confirm-project-input">
              Type <strong>{projectName || 'destroy'}</strong> to confirm:
            </label>
            <input
              id="confirm-project-input"
              type="text"
              className="input input-mono"
              placeholder={projectName || 'destroy'}
              value={confirmText}
              onChange={(e) => setConfirmText(e.target.value)}
              autoFocus
            />
          </form>
        </div>

        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose} disabled={loading}>
            Cancel
          </button>
          <button
            className="btn btn-danger"
            onClick={onConfirm}
            disabled={!isConfirmed || loading}
            id="modal-confirm-destroy-btn"
          >
            {loading ? <><span className="spinner" /> Destroying...</> : <><Trash2 size={16} /> Confirm Infrastructure Teardown</>}
          </button>
        </div>
      </div>
    </div>
  );
}
