import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import ForbiddenPage from '../pages/ForbiddenPage';

/**
 * Frontend half of RBAC (the backend enforces the same rules on every API call):
 *   - not logged in          -> redirect to /login
 *   - adminOnly and not ADMIN -> "403 - Access denied" page
 */
export default function ProtectedRoute({ children, adminOnly = false }) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return <div className="page-loader">Loading…</div>;
  }
  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname + location.search }} />;
  }
  if (adminOnly && user.role !== 'ADMIN') {
    return <ForbiddenPage />;
  }
  return children;
}
