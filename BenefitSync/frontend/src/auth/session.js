// The login session (token + who is logged in) lives in sessionStorage:
// it survives a page reload but is gone when the tab is closed.
const STORAGE_KEY = 'benefitsync.session';
export const UNAUTHORIZED_EVENT = 'benefitsync:unauthorized';

export function loadSession() {
  try {
    const session = JSON.parse(window.sessionStorage.getItem(STORAGE_KEY));
    if (!session?.token || new Date(session.expiresAt) <= new Date()) {
      clearSession();
      return null;
    }
    return session;
  } catch {
    clearSession();
    return null;
  }
}

export function saveSession(session) {
  window.sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
}

export function clearSession() {
  window.sessionStorage.removeItem(STORAGE_KEY);
}

export function homePathFor(role) {
  return role === 'ADMIN' ? '/admin' : '/';
}
