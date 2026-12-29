import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from './AuthContext.jsx';
import { homePathFor } from './session.js';

// Sends logged-out users to /login and users with the wrong role to their own home page.
// This only shapes the UI; the API enforces the same rules on every request.
function RequireRole({ role, children }) {
  const { session } = useAuth();
  const location = useLocation();

  if (!session) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (role && session.role !== role) return <Navigate to={homePathFor(session.role)} replace />;
  return children;
}

export default RequireRole;
