import { useState } from 'react';
import { Plus, Minus, FileText, Upload, Check, X } from 'lucide-react';
import './EnvVarEditor.css';

export default function EnvVarEditor({ envVars, onChange }) {
  const [modalOpen, setModalOpen] = useState(false);
  const [rawEnvText, setRawEnvText] = useState('');

  const addRow = () => {
    onChange([...envVars, { key: '', value: '' }]);
  };

  const removeRow = (index) => {
    onChange(envVars.filter((_, i) => i !== index));
  };

  const updateRow = (index, field, val) => {
    const next = [...envVars];
    next[index][field] = val;
    onChange(next);
  };

  const handleRawParse = () => {
    if (!rawEnvText.trim()) return;
    const lines = rawEnvText.split('\n');
    const parsed = [];

    lines.forEach(line => {
      const trimmed = line.trim();
      if (!trimmed || trimmed.startsWith('#')) return;
      const eqIdx = trimmed.indexOf('=');
      if (eqIdx > 0) {
        const k = trimmed.substring(0, eqIdx).trim();
        let v = trimmed.substring(eqIdx + 1).trim();
        // Remove outer quotes if present
        if ((v.startsWith('"') && v.endsWith('"')) || (v.startsWith("'") && v.endsWith("'"))) {
          v = v.slice(1, -1);
        }
        parsed.push({ key: k, value: v });
      }
    });

    if (parsed.length > 0) {
      // Merge with non-empty existing, or replace
      const existingClean = envVars.filter(e => e.key.trim() !== '');
      onChange([...existingClean, ...parsed]);
    }
    setRawEnvText('');
    setModalOpen(false);
  };

  return (
    <div className="env-editor-container">
      <div className="env-editor-header">
        <div>
          <h4 className="env-editor-title">Environment Variables</h4>
          <p className="env-editor-sub">App runtime configuration & secrets</p>
        </div>
        <div className="env-editor-actions">
          <button
            type="button"
            className="btn btn-secondary btn-sm"
            onClick={() => setModalOpen(true)}
          >
            <FileText size={14} /> Import .env Raw Text
          </button>
          <button
            type="button"
            className="btn btn-ghost btn-sm"
            onClick={addRow}
          >
            <Plus size={14} /> Add Row
          </button>
        </div>
      </div>

      {envVars.length === 0 ? (
        <div className="env-editor-empty" onClick={addRow}>
          <p className="text-muted text-sm">No environment variables defined yet. Click to add your first variable.</p>
        </div>
      ) : (
        <div className="env-editor-rows">
          {envVars.map((env, i) => (
            <div key={i} className="env-editor-row animate-fade-in">
              <input
                type="text"
                className="input input-mono"
                placeholder="KEY (e.g. PORT)"
                value={env.key}
                onChange={(e) => updateRow(i, 'key', e.target.value)}
              />
              <input
                type="text"
                className="input input-mono"
                placeholder="VALUE (e.g. 8080)"
                value={env.value}
                onChange={(e) => updateRow(i, 'value', e.target.value)}
              />
              <button
                type="button"
                className="btn btn-danger btn-icon btn-sm"
                onClick={() => removeRow(i)}
                title="Remove variable"
              >
                <Minus size={14} />
              </button>
            </div>
          ))}
        </div>
      )}

      {/* Raw .env Paste Modal */}
      {modalOpen && (
        <div className="modal-backdrop animate-fade-in">
          <div className="modal-card animate-fade-in-up" style={{ maxWidth: 580 }}>
            <div className="modal-header">
              <div className="modal-title-row">
                <div className="modal-icon-brand">
                  <Upload size={20} />
                </div>
                <div>
                  <h3 className="modal-title">Paste Raw .env Content</h3>
                  <span className="modal-subtitle">Paste your environment file variables directly</span>
                </div>
              </div>
              <button className="modal-close-btn" onClick={() => setModalOpen(false)}>
                <X size={18} />
              </button>
            </div>

            <div className="modal-body">
              <textarea
                className="input input-mono"
                style={{ minHeight: 180, width: '100%' }}
                placeholder={`DATABASE_URL=postgres://user:pass@localhost:5432/db\nPORT=8080\nAPI_KEY=sk_test_12345`}
                value={rawEnvText}
                onChange={(e) => setRawEnvText(e.target.value)}
              />
            </div>

            <div className="modal-footer">
              <button className="btn btn-secondary" onClick={() => setModalOpen(false)}>
                Cancel
              </button>
              <button className="btn btn-primary" onClick={handleRawParse}>
                <Check size={16} /> Import & Parse Variables
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
