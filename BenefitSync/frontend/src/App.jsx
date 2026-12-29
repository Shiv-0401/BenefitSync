import { Navigate, Route, Routes } from 'react-router-dom';
import NavigationBar from './components/NavigationBar.jsx';
import RequireRole from './auth/RequireRole.jsx';
import Dashboard from './pages/Dashboard.jsx';
import Enrollment from './pages/Enrollment.jsx';
import Confirmation from './pages/Confirmation.jsx';
import AdminDashboard from './pages/AdminDashboard.jsx';
import Login from './pages/Login.jsx';

function App() {
  return (
    <div className="app-shell">
      <NavigationBar />
      <main className="container py-4 py-lg-5">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={<RequireRole role="EMPLOYEE"><Dashboard /></RequireRole>} />
          <Route path="/enroll" element={<RequireRole role="EMPLOYEE"><Enrollment /></RequireRole>} />
          <Route path="/confirmation" element={<RequireRole role="EMPLOYEE"><Confirmation /></RequireRole>} />
          <Route path="/admin" element={<RequireRole role="ADMIN"><AdminDashboard /></RequireRole>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}

export default App;
