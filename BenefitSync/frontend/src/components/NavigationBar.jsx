import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { homePathFor } from '../auth/session.js';

function NavigationBar() {
  const { session, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-white border-bottom sticky-top">
      <div className="container">
        <NavLink className="navbar-brand fw-bold brand-mark" to={session ? homePathFor(session.role) : '/login'}>
          BenefitSync
        </NavLink>
        {session && (
          <>
            <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#primaryNav" aria-controls="primaryNav" aria-expanded="false" aria-label="Toggle navigation">
              <span className="navbar-toggler-icon" />
            </button>
            <div className="collapse navbar-collapse" id="primaryNav">
              <div className="navbar-nav ms-auto gap-lg-2 align-items-lg-center">
                {session.role === 'EMPLOYEE' && (
                  <>
                    <NavLink className="nav-link" to="/" end>Dashboard</NavLink>
                    <NavLink className="nav-link" to="/enroll">Enroll</NavLink>
                  </>
                )}
                {session.role === 'ADMIN' && <NavLink className="nav-link" to="/admin">Admin</NavLink>}
                <span className="navbar-text small text-muted ms-lg-3">{session.displayName}</span>
                <button className="btn btn-outline-secondary btn-sm ms-lg-2" type="button" onClick={handleLogout}>
                  Log out
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </nav>
  );
}

export default NavigationBar;
