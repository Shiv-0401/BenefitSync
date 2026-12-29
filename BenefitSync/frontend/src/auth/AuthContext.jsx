import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { login as loginRequest } from '../services/api.js';
import { clearSession, loadSession, saveSession, UNAUTHORIZED_EVENT } from './session.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => loadSession());

  const logout = useCallback(() => {
    clearSession();
    setSession(null);
  }, []);

  const login = useCallback(async (username, password) => {
    const result = await loginRequest(username, password);
    const next = {
      token: result.token,
      expiresAt: result.expiresAt,
      username: result.username,
      role: result.role,
      employeeId: result.employeeId,
      displayName: result.displayName
    };
    saveSession(next);
    setSession(next);
    return next;
  }, []);

  // Log out when the API says the token is no longer accepted...
  useEffect(() => {
    window.addEventListener(UNAUTHORIZED_EVENT, logout);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, logout);
  }, [logout]);

  // ...and when the token's 1-hour lifetime runs out.
  useEffect(() => {
    if (!session) return undefined;
    const msLeft = new Date(session.expiresAt).getTime() - Date.now();
    const timer = window.setTimeout(logout, Math.max(msLeft, 0));
    return () => window.clearTimeout(timer);
  }, [session, logout]);

  const value = useMemo(() => ({ session, login, logout }), [session, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}
