import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';
import LoginPage from './pages/LoginPage';
import OAuthCallbackPage from './pages/OAuthCallbackPage';
import PlacementHistoryPage from './pages/PlacementHistoryPage';
import OrganisationDetailsPage from './pages/OrganisationDetailsPage';
import ManageEmployeesPage from './pages/ManageEmployeesPage';
import NotFoundPage from './pages/NotFoundPage';

/**
 * Routes
 *   /login                 public  - Google / email login
 *   /oauth2/callback       public  - backend redirects here with ?token= after Google login
 *   /placements            ADMIN + USER - placement history with filters
 *   /organisations/:id     ADMIN + USER - placement history + current alumni of one organisation
 *   /admin/employees       ADMIN only   - manage who can log in
 */
export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/oauth2/callback" element={<OAuthCallbackPage />} />

          <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
            <Route path="/" element={<Navigate to="/placements" replace />} />
            <Route path="/placements" element={<PlacementHistoryPage />} />
            <Route path="/organisations/:id" element={<OrganisationDetailsPage />} />
            <Route
              path="/admin/employees"
              element={<ProtectedRoute adminOnly><ManageEmployeesPage /></ProtectedRoute>}
            />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}
