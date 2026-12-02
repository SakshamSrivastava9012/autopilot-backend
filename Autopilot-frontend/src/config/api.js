// ─── API Configuration ─────────────────────────────────────────────────────
// Central API configuration for the Autopilot frontend.

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080';

export const API = {
  BASE: API_BASE,

  // Auth
  LOGIN: `${API_BASE}/api/auth/login`,
  REGISTER: `${API_BASE}/api/auth/register`,

  // Deployments
  DEPLOYMENTS: `${API_BASE}/deploy`,
  DEPLOYMENT: (id) => `${API_BASE}/deploy/${id}`,
  DELETE_DEPLOYMENT: (id) => `${API_BASE}/deploy/${id}`,
  DEPLOYMENT_LOGS: (id) => `${API_BASE}/deploy/${id}/logs`,
  DEPLOYMENT_LOGS_STREAM: (id, token) =>
    `${API_BASE}/deploy/${id}/logs/stream?token=${encodeURIComponent(token)}`,

  // Config Intelligence
  CONFIG_INTELLIGENCE: (id) => `${API_BASE}/api/deployments/${id}/config`,
};

export default API;
