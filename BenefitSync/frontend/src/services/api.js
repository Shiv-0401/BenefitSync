const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers
    },
    ...options
  });

  if (!response.ok) {
    const payload = await response.json().catch(() => null);
    throw new Error(payload?.message || `Request failed with status ${response.status}`);
  }

  return response.json();
}

export function getPlans() {
  return request('/plans');
}

export function getCurrentEnrollment() {
  return request('/enrollment/current');
}

export function submitEnrollment(enrollment) {
  return request('/enrollment', {
    method: 'POST',
    body: JSON.stringify(enrollment)
  });
}

export function getAdminStats() {
  return request('/admin/stats');
}
