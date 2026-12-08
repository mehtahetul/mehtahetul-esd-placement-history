import { Link } from 'react-router-dom';

export default function ForbiddenPage() {
  return (
    <div className="empty-page">
      <div className="empty-code">403</div>
      <h1>Access denied</h1>
      <p>This page is available to <strong>Admin</strong> users only.</p>
      <Link to="/placements" className="btn btn-primary">Back to Placement History</Link>
    </div>
  );
}
