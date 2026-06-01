import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import ErrorState from '../components/ErrorState.jsx';
import LoadingState from '../components/LoadingState.jsx';
import PlanOption from '../components/PlanOption.jsx';
import { activeEmployeeId } from '../data/employee.js';
import { getPlans, submitEnrollment } from '../services/api.js';

function Enrollment() {
  const navigate = useNavigate();
  const [catalog, setCatalog] = useState(null);
  const [selections, setSelections] = useState({});
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const loadPlans = async () => {
    setLoading(true);
    setError('');
    try {
      const plans = await getPlans();
      setCatalog(plans);
      setSelections({
        healthPlanId: plans.healthPlans[0]?.id,
        dentalPlanId: plans.dentalPlans[0]?.id,
        visionPlanId: plans.visionPlans[0]?.id
      });
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPlans();
  }, []);

  const selectedPlans = useMemo(() => {
    if (!catalog) return [];
    return [
      catalog.healthPlans.find((plan) => plan.id === selections.healthPlanId),
      catalog.dentalPlans.find((plan) => plan.id === selections.dentalPlanId),
      catalog.visionPlans.find((plan) => plan.id === selections.visionPlanId)
    ].filter(Boolean);
  }, [catalog, selections]);

  const total = selectedPlans.reduce((sum, plan) => sum + Number(plan.monthlyCost), 0);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    try {
      const confirmation = await submitEnrollment({
        employeeId: activeEmployeeId,
        ...selections
      });
      navigate('/confirmation', { state: { confirmation } });
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingState label="Loading available plans..." />;
  if (error && !catalog) return <ErrorState message={error} onRetry={loadPlans} />;

  return (
    <form className="page-stack" onSubmit={handleSubmit}>
      <section className="section-heading">
        <div>
          <p className="eyebrow">Open enrollment</p>
          <h1>Choose your benefits</h1>
          <p className="text-muted mb-0">Your monthly cost updates as you compare plan combinations.</p>
        </div>
      </section>

      {error && <ErrorState message={error} />}

      <div className="row g-4 align-items-start">
        <div className="col-lg-8 page-stack">
          <PlanGroup title="Health Plan" plans={catalog.healthPlans} selectedId={selections.healthPlanId} onSelect={(id) => setSelections((current) => ({ ...current, healthPlanId: id }))} />
          <PlanGroup title="Dental Plan" plans={catalog.dentalPlans} selectedId={selections.dentalPlanId} onSelect={(id) => setSelections((current) => ({ ...current, dentalPlanId: id }))} />
          <PlanGroup title="Vision Plan" plans={catalog.visionPlans} selectedId={selections.visionPlanId} onSelect={(id) => setSelections((current) => ({ ...current, visionPlanId: id }))} />
        </div>

        <aside className="col-lg-4">
          <div className="summary-panel sticky-lg-top">
            <p className="eyebrow">Live calculator</p>
            <h2>${total.toFixed(2)}</h2>
            <span className="text-muted">Estimated monthly employee cost</span>
            <hr />
            {selectedPlans.map((plan) => (
              <div className="summary-line" key={plan.id}>
                <span>{plan.name}</span>
                <strong>${Number(plan.monthlyCost).toFixed(2)}</strong>
              </div>
            ))}
            <button className="btn btn-primary w-100 mt-4" disabled={saving} type="submit">
              {saving ? 'Submitting...' : 'Submit Enrollment'}
            </button>
          </div>
        </aside>
      </div>
    </form>
  );
}

function PlanGroup({ title, plans, selectedId, onSelect }) {
  return (
    <section className="content-panel">
      <h2>{title}</h2>
      <div className="plan-grid">
        {plans.map((plan) => (
          <PlanOption key={plan.id} plan={plan} selected={selectedId === plan.id} onSelect={onSelect} />
        ))}
      </div>
    </section>
  );
}

export default Enrollment;
