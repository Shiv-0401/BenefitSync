import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import ErrorState from '../components/ErrorState.jsx';
import LoadingState from '../components/LoadingState.jsx';
import MetricCard from '../components/MetricCard.jsx';
import { getCurrentEnrollment } from '../services/api.js';

function Dashboard() {
  const [enrollment, setEnrollment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notEnrolled, setNotEnrolled] = useState(false);

  const loadEnrollment = async () => {
    setLoading(true);
    setError('');
    setNotEnrolled(false);
    try {
      setEnrollment(await getCurrentEnrollment());
    } catch (err) {
      if (err.status === 404) setNotEnrolled(true);
      else setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadEnrollment();
  }, []);

  if (loading) return <LoadingState />;
  if (error) return <ErrorState message={error} onRetry={loadEnrollment} />;
  if (notEnrolled) {
    return (
      <section className="content-panel">
        <p className="eyebrow">Employee benefits portal</p>
        <h1 className="h3">You have not enrolled yet.</h1>
        <p className="text-muted">Choose your health, dental and vision plans to get started.</p>
        <Link className="btn btn-primary" to="/enroll">Start enrollment</Link>
      </section>
    );
  }

  const plans = [enrollment.healthPlan, enrollment.dentalPlan, enrollment.visionPlan];

  return (
    <div className="page-stack">
      <section className="hero-band">
        <div>
          <p className="eyebrow">Employee benefits portal</p>
          <h1>Welcome back, {enrollment.employee.firstName}.</h1>
          <p>Your current elections are active for the next plan year beginning {enrollment.effectiveDate}.</p>
        </div>
        <div className="cost-panel">
          <span>Monthly employee cost</span>
          <strong>${Number(enrollment.monthlyCost).toFixed(2)}</strong>
        </div>
      </section>

      <section className="row g-3">
        <div className="col-md-4">
          <MetricCard label="Health Coverage" value={enrollment.healthPlan.name} detail={enrollment.healthPlan.coverageLevel} accent="green" />
        </div>
        <div className="col-md-4">
          <MetricCard label="Dental Coverage" value={enrollment.dentalPlan.name} detail={enrollment.dentalPlan.coverageLevel} accent="blue" />
        </div>
        <div className="col-md-4">
          <MetricCard label="Vision Coverage" value={enrollment.visionPlan.name} detail={enrollment.visionPlan.coverageLevel} accent="gold" />
        </div>
      </section>

      <section className="content-panel">
        <div className="section-heading">
          <div>
            <p className="eyebrow">Current enrolled plans</p>
            <h2>Coverage Summary</h2>
          </div>
        </div>
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Plan</th>
                <th>Coverage</th>
                <th>Description</th>
                <th className="text-end">Monthly Cost</th>
              </tr>
            </thead>
            <tbody>
              {plans.map((plan) => (
                <tr key={plan.id}>
                  <td className="fw-semibold">{plan.name}</td>
                  <td>{plan.coverageLevel}</td>
                  <td>{plan.description}</td>
                  <td className="text-end">${Number(plan.monthlyCost).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}

export default Dashboard;
