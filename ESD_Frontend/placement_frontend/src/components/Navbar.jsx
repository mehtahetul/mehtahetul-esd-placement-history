import { NavLink, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const { pathname } = useLocation();

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <NavLink to="/placements" className="brand">
          <span className="brand-mark">P</span>
          <span>
            <span className="brand-title">Placement History</span>
            <span className="brand-sub">Academic ERP · Outreach</span>
          </span>
        </NavLink>

        <nav className="nav-links">
          <NavLink
            to="/placements"
            className={({ isActive }) => (isActive || pathname.startsWith('/organisations') ? 'active' : '')}
          >
            Placement History
          </NavLink>
          {/* Only admins see this link (the page and the API are also protected) */}
          {isAdmin && (
            <NavLink to="/admin/employees" className={({ isActive }) => (isActive ? 'active' : '')}>
              Manage Employees
            </NavLink>
          )}
        </nav>

        <div className="user-box">
          <div className="user-info">
            <span className="user-name">{user?.name}</span>
            <span className="user-email">{user?.email}</span>
          </div>
          <span className={`badge ${isAdmin ? 'badge-admin' : 'badge-user'}`}>{user?.role}</span>
          <button type="button" className="btn btn-ghost" onClick={handleLogout}>Logout</button>
        </div>
      </div>
    </header>
  );
}
