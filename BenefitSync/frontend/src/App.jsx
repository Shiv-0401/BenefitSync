import { Navigate, Route, Routes } from 'react-router-dom';
import NavigationBar from './components/NavigationBar.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Enrollment from './pages/Enrollment.jsx';
import Confirmation from './pages/Confirmation.jsx';
import AdminDashboard from './pages/AdminDashboard.jsx';

function App() {
  return (
    <div className="app-shell">
      <NavigationBar />
      <main className="container py-4 py-lg-5">
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/enroll" element={<Enrollment />} />
          <Route path="/confirmation" element={<Confirmation />} />
          <Route path="/admin" element={<AdminDashboard />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
