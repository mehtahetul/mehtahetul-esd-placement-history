import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="empty-page">
      <div className="empty-code">404</div>
      <h1>Page not found</h1>
      <p>The page you are looking for does not exist.</p>
      <Link to="/placements" className="btn btn-primary">Back to Placement History</Link>
    </div>
  );
}
