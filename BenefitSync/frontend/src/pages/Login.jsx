import { useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { homePathFor } from '../auth/session.js';

function Login() {
  const { session, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (session) return <Navigate to={homePathFor(session.role)} replace />;

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      const next = await login(username.trim(), password);
      const wanted = location.state?.from;
      const allowed = next.role === 'ADMIN' ? wanted === '/admin' : wanted && wanted !== '/admin';
      navigate(allowed ? wanted : homePathFor(next.role), { replace: true });
    } catch (err) {
      setError(err.message);
      setPassword('');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="row justify-content-center">
      <div className="col-md-6 col-lg-5">
        <form className="content-panel" onSubmit={handleSubmit}>
          <p className="eyebrow">Employee benefits portal</p>
          <h1 className="h3 mb-4">Sign in</h1>
          {error && <div className="alert alert-danger py-2" role="alert">{error}</div>}
          <div className="mb-3">
            <label className="form-label" htmlFor="username">Username</label>
            <input id="username" className="form-control" autoComplete="username" required
                   value={username} onChange={(event) => setUsername(event.target.value)} />
          </div>
          <div className="mb-4">
            <label className="form-label" htmlFor="password">Password</label>
            <input id="password" className="form-control" type="password" autoComplete="current-password" required
                   value={password} onChange={(event) => setPassword(event.target.value)} />
          </div>
          <button className="btn btn-primary w-100" type="submit" disabled={submitting}>
            {submitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>
      </div>
    </div>
  );
}

export default Login;
