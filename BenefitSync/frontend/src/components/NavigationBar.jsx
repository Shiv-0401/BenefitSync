import { NavLink } from 'react-router-dom';

function NavigationBar() {
  return (
    <nav className="navbar navbar-expand-lg navbar-light bg-white border-bottom sticky-top">
      <div className="container">
        <NavLink className="navbar-brand fw-bold brand-mark" to="/">
          BenefitSync
        </NavLink>
        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#primaryNav" aria-controls="primaryNav" aria-expanded="false" aria-label="Toggle navigation">
          <span className="navbar-toggler-icon" />
        </button>
        <div className="collapse navbar-collapse" id="primaryNav">
          <div className="navbar-nav ms-auto gap-lg-2">
            <NavLink className="nav-link" to="/">Dashboard</NavLink>
            <NavLink className="nav-link" to="/enroll">Enroll</NavLink>
            <NavLink className="nav-link" to="/admin">Admin</NavLink>
          </div>
        </div>
      </div>
    </nav>
  );
}

export default NavigationBar;
