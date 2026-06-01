import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis
} from 'recharts';
import ErrorState from '../components/ErrorState.jsx';
import LoadingState from '../components/LoadingState.jsx';
import MetricCard from '../components/MetricCard.jsx';
import { getAdminStats } from '../services/api.js';

function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadStats = async () => {
    setLoading(true);
    setError('');
    try {
      setStats(await getAdminStats());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadStats();
  }, []);

  if (loading) return <LoadingState label="Loading admin analytics..." />;
  if (error) return <ErrorState message={error} onRetry={loadStats} />;

  return (
    <div className="page-stack">
      <section className="section-heading">
        <div>
          <p className="eyebrow">Admin view</p>
          <h1>Enrollment analytics</h1>
          <p className="text-muted mb-0">A quick operating view of adoption, plan popularity, and cost patterns.</p>
        </div>
      </section>

      <section className="row g-3">
        <div className="col-sm-6 col-xl">
          <MetricCard label="Total Employees" value={stats.totalEmployees} accent="blue" />
        </div>
        <div className="col-sm-6 col-xl">
          <MetricCard label="Total Enrollments" value={stats.totalEnrollments} accent="green" />
        </div>
        <div className="col-sm-6 col-xl">
          <MetricCard label="Top Health Plan" value={stats.mostPopularHealthPlan} accent="gold" />
        </div>
        <div className="col-sm-6 col-xl">
          <MetricCard label="Top Dental Plan" value={stats.mostPopularDentalPlan} accent="blue" />
        </div>
        <div className="col-sm-6 col-xl">
          <MetricCard label="Top Vision Plan" value={stats.mostPopularVisionPlan} accent="green" />
        </div>
      </section>

      <section className="row g-4">
        <div className="col-lg-8">
          <ChartPanel title="Plan Enrollment Mix" data={[
            ...tagStats(stats.healthPlanStats, 'Health'),
            ...tagStats(stats.dentalPlanStats, 'Dental'),
            ...tagStats(stats.visionPlanStats, 'Vision')
          ]} xKey="planName" barKey="enrollments" barName="Enrollments" />
        </div>
        <div className="col-lg-4">
          <ChartPanel title="Average Cost by Department" data={stats.monthlyCostByDepartment} xKey="department" barKey="averageMonthlyCost" barName="Avg Monthly Cost" />
        </div>
      </section>
    </div>
  );
}

function tagStats(items, category) {
  return items.map((item) => ({ ...item, planName: `${category}: ${item.planName}` }));
}

function ChartPanel({ title, data, xKey, barKey, barName }) {
  return (
    <div className="content-panel chart-panel">
      <h2>{title}</h2>
      <ResponsiveContainer width="100%" height={320}>
        <BarChart data={data} margin={{ top: 12, right: 12, left: 0, bottom: 70 }}>
          <CartesianGrid strokeDasharray="3 3" vertical={false} />
          <XAxis dataKey={xKey} angle={-35} textAnchor="end" interval={0} height={90} tick={{ fontSize: 11 }} />
          <YAxis allowDecimals={false} />
          <Tooltip />
          <Legend />
          <Bar dataKey={barKey} name={barName} fill="#2563eb" radius={[6, 6, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
}

export default AdminDashboard;
