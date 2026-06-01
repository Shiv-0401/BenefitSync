import { Link, Navigate, useLocation } from 'react-router-dom';

function Confirmation() {
  const { state } = useLocation();
  const confirmation = state?.confirmation;

  if (!confirmation) {
    return <Navigate to="/enroll" replace />;
  }

  const plans = [confirmation.healthPlan, confirmation.dentalPlan, confirmation.visionPlan];

  return (
    <div className="page-stack">
      <section className="success-panel">
        <p className="eyebrow">Enrollment submitted</p>
        <h1>You are all set, {confirmation.employee.firstName}.</h1>
        <p>Your elections have been saved with an effective date of {confirmation.effectiveDate}.</p>
        <strong>${Number(confirmation.monthlyCost).toFixed(2)} / month</strong>
      </section>

      <section className="content-panel">
        <h2>Confirmed Plans</h2>
        <div className="row g-3">
          {plans.map((plan) => (
            <div className="col-md-4" key={plan.id}>
              <div className="confirmation-card">
                <span>{plan.type}</span>
                <strong>{plan.name}</strong>
                <small>{plan.coverageLevel}</small>
                <p>{plan.description}</p>
              </div>
            </div>
          ))}
        </div>
        <div className="d-flex flex-wrap gap-2 mt-4">
          <Link className="btn btn-primary" to="/">Back to Dashboard</Link>
          <Link className="btn btn-outline-secondary" to="/admin">View Admin Stats</Link>
        </div>
      </section>
    </div>
  );
}

export default Confirmation;
