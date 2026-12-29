import { loadSession, UNAUTHORIZED_EVENT } from '../auth/session.js';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

export class ApiError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}

async function request(path, { auth = true, ...options } = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  const session = auth ? loadSession() : null;
  if (session) headers.Authorization = `Bearer ${session.token}`;

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });

  if (!response.ok) {
    const payload = await response.json().catch(() => null);
    // A rejected token anywhere except the login form means the session is over.
    if (response.status === 401 && auth) window.dispatchEvent(new window.Event(UNAUTHORIZED_EVENT));
    throw new ApiError(payload?.message || `Request failed with status ${response.status}`, response.status);
  }

  return response.json();
}

export function login(username, password) {
  return request('/auth/login', {
    auth: false,
    method: 'POST',
    body: JSON.stringify({ username, password })
  });
}

export function getPlans() {
  return request('/plans');
}

export function getCurrentEnrollment() {
  return request('/enrollment/current');
}

export function submitEnrollment(selections) {
  return request('/enrollment', {
    method: 'POST',
    body: JSON.stringify(selections)
  });
}

export function getAdminStats() {
  return request('/admin/stats');
}
