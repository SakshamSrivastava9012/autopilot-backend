import { useState, useEffect, useRef } from 'react';
import {
  Terminal, Search, Download, Copy, Trash2, Check,
  GitBranch, Cpu, Server, Globe, Database, Clock
} from 'lucide-react';
import { useToast } from './Toast';
import './LogTerminal.css';

const STAGE_ICONS = {
  CLONING: <GitBranch size={13} />,
  ANALYZING: <Cpu size={13} />,
  BUILDING_IMAGE: <Server size={13} />,
  PUSHING_IMAGE: <Server size={13} />,
  PROVISIONING_INFRA: <Globe size={13} />,
  DEPLOYING: <Server size={13} />,
  DEPENDENCY_PROVISION: <Database size={13} />,
};

export default function LogTerminal({ logs, complete, onClear }) {
  const { addToast } = useToast();
  const [filterLevel, setFilterLevel] = useState('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  const [autoScroll, setAutoScroll] = useState(true);
  const [copied, setCopied] = useState(false);
  const terminalEndRef = useRef(null);

  useEffect(() => {
    if (autoScroll && terminalEndRef.current) {
      terminalEndRef.current.scrollIntoView({ behavior: 'smooth' });
    }
  }, [logs, autoScroll]);

  const filteredLogs = logs.filter(log => {
    if (filterLevel !== 'ALL' && log.level !== filterLevel) return false;
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      return (
        log.message?.toLowerCase().includes(q) ||
        log.stage?.toLowerCase().includes(q)
      );
    }
    return true;
  });

  const handleCopyLogs = () => {
    const text = logs.map(l => `[${new Date(l.timestamp).toLocaleTimeString()}] [${l.level}] [${l.stage}] ${l.message}`).join('\n');
    navigator.clipboard.writeText(text);
    setCopied(true);
    addToast('Logs copied to clipboard', 'success');
    setTimeout(() => setCopied(false), 2000);
  };

  const handleDownloadLogs = () => {
    const text = logs.map(l => `[${new Date(l.timestamp).toISOString()}] [${l.level}] [${l.stage}] ${l.message}`).join('\n');
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `autopilot-deployment-logs-${Date.now()}.log`;
    a.click();
    URL.revokeObjectURL(url);
    addToast('Logs downloaded', 'info');
  };

  return (
    <div className="terminal-wrapper">
      {/* Terminal Toolbar */}
      <div className="terminal-bar">
        <div className="terminal-dots hide-mobile">
          <span className="dot dot-red" />
          <span className="dot dot-yellow" />
          <span className="dot dot-green" />
          <span className="terminal-title">
            <Terminal size={14} /> build-stdout.stream
          </span>
        </div>

        <div className="terminal-controls">
          {/* Level Filter */}
          <div className="terminal-level-tabs">
            {['ALL', 'INFO', 'WARN', 'ERROR'].map(lvl => (
              <button
                key={lvl}
                className={`level-tab ${filterLevel === lvl ? 'active' : ''} ${lvl.toLowerCase()}`}
                onClick={() => setFilterLevel(lvl)}
              >
                {lvl}
              </button>
            ))}
          </div>

          {/* Search Box */}
          <div className="terminal-search-box">
            <Search size={13} className="search-icon" />
            <input
              type="text"
              placeholder="Search logs..."
              value={searchQuery}
              onChange={e => setSearchQuery(e.target.value)}
            />
          </div>

          {/* Action Buttons */}
          <div className="terminal-actions">
            <label className="autoscroll-toggle hide-mobile">
              <input
                type="checkbox"
                checked={autoScroll}
                onChange={e => setAutoScroll(e.target.checked)}
              />
              <span>Auto-scroll</span>
            </label>
            <button className="terminal-btn" onClick={handleCopyLogs} title="Copy logs">
              {copied ? <Check size={14} color="var(--status-success)" /> : <Copy size={14} />}
            </button>
            <button className="terminal-btn" onClick={handleDownloadLogs} title="Download logs">
              <Download size={14} />
            </button>
            {onClear && (
              <button className="terminal-btn" onClick={onClear} title="Clear view">
                <Trash2 size={14} />
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Terminal Window */}
      <div className="terminal-body">
        {logs.length === 0 && !complete && (
          <div className="terminal-waiting">
            <span className="spinner" />
            <span>Establishing SSE stream connection... Waiting for stdout output.</span>
          </div>
        )}

        {filteredLogs.map((log, index) => {
          const levelClass = log.level ? `log-level-${log.level.toLowerCase()}` : '';
          return (
            <div key={index} className={`terminal-line ${levelClass}`}>
              <span className="log-time">
                {log.timestamp ? new Date(log.timestamp).toLocaleTimeString() : ''}
              </span>
              {log.stage && (
                <span className="log-stage">
                  {STAGE_ICONS[log.stage] || <Clock size={12} />}
                  <span>{log.stage}</span>
                </span>
              )}
              <span className="log-msg">{log.message}</span>
            </div>
          );
        })}

        {complete && (
          <div className="terminal-complete-banner">
            ━━━━ Pipeline completed successfully ━━━━
          </div>
        )}
        <div ref={terminalEndRef} />
      </div>
    </div>
  );
}
