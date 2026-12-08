import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { placementApi } from '../api/placementApi';
import { getErrorMessage } from '../api/client';
import Alert from '../components/Alert';

const OUTCOME_BADGE = { Accepted: 'badge-success', Rejected: 'badge-danger', Pending: 'badge-warning' };

function formatDate(isoDate) {
  if (!isoDate) return '-';
  return new Date(`${isoDate}T00:00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}

/** "On selection of a certain organisation show all placement history along with Alumni presently working there." */
export default function OrganisationDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [org, setOrg] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [outcomeFilter, setOutcomeFilter] = useState('ALL');

  useEffect(() => {
    setLoading(true);
    setError('');
    setOrg(null);
    placementApi.getOrganisationDetails(id)
      .then(setOrg)
      .catch((err) => setError(getErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [id]);

  const history = useMemo(() => {
    if (!org) return [];
    return outcomeFilter === 'ALL'
      ? org.placementHistory
      : org.placementHistory.filter((h) => h.acceptance === outcomeFilter);
  }, [org, outcomeFilter]);

  const goBack = () => (window.history.length > 1 ? navigate(-1) : navigate('/placements'));

  if (loading) {
    return <div className="page-loader">Loading organisation…</div>;
  }

  if (error) {
    return (
      <div>
        <button type="button" className="btn btn-ghost back-link" onClick={goBack}>← Back</button>
        <Alert type="error">{error}</Alert>
        <Link to="/placements" className="btn btn-primary">Go to Placement History</Link>
      </div>
    );
  }

  return (
    <div>
      <button type="button" className="btn btn-ghost back-link" onClick={goBack}>← Back to placement history</button>

      <div className="page-header">
        <div>
          <h1>{org.name}</h1>
          <p className="muted">{org.address || 'Address not available'}</p>
        </div>
        <Link to={`/placements?organisationId=${org.id}`} className="btn btn-outline">
          Show in student table
        </Link>
      </div>

      <section className="stat-grid">
        <div className="stat"><span className="stat-label">Placement drives</span><span className="stat-value">{org.placements.length}</span></div>
        <div className="stat"><span className="stat-label">Applications</span><span className="stat-value">{org.placementHistory.length}</span></div>
        <div className="stat"><span className="stat-label">Students placed</span><span className="stat-value text-success">{org.totalSelected}</span></div>
        <div className="stat"><span className="stat-label">Alumni working here now</span><span className="stat-value">{org.currentAlumni.length}</span></div>
      </section>

      {/* ---------------- Placement drives ---------------- */}
      <section className="card table-card">
        <div className="card-header"><h2>Placement drives</h2></div>
        {org.placements.length === 0 ? (
          <div className="table-message">{org.name} has not recruited on campus yet.</div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Profile</th>
                  <th>Description</th>
                  <th className="num">Intake</th>
                  <th className="num">Min. CGPA</th>
                  <th className="num">CTC (LPA)</th>
                  <th className="num">Applicants</th>
                  <th className="num">Selected</th>
                </tr>
              </thead>
              <tbody>
                {org.placements.map((p) => (
                  <tr key={p.placementId}>
                    <td className="cell-strong">{p.profile}</td>
                    <td>{p.description ?? '-'}</td>
                    <td className="num">{p.intake ?? '-'}</td>
                    <td className="num">{p.minimumGrade != null ? p.minimumGrade.toFixed(2) : '-'}</td>
                    <td className="num">{p.ctc != null ? p.ctc.toFixed(2) : '-'}</td>
                    <td className="num">{p.applicants}</td>
                    <td className="num">{p.selected}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* ---------------- Placement history ---------------- */}
      <section className="card table-card">
        <div className="card-header">
          <h2>Placement history</h2>
          <select value={outcomeFilter} onChange={(e) => setOutcomeFilter(e.target.value)} aria-label="Filter by outcome">
            <option value="ALL">All outcomes</option>
            <option value="Accepted">Accepted</option>
            <option value="Rejected">Rejected</option>
            <option value="Pending">Pending</option>
          </select>
        </div>
        {history.length === 0 ? (
          <div className="table-message">No placement history for this selection.</div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Roll no.</th>
                  <th>Student</th>
                  <th>Domain</th>
                  <th>Year</th>
                  <th>Profile</th>
                  <th className="num">CTC (LPA)</th>
                  <th>Outcome</th>
                  <th>Comments</th>
                </tr>
              </thead>
              <tbody>
                {history.map((h) => (
                  <tr key={h.applicationId}>
                    <td>{formatDate(h.date)}</td>
                    <td className="mono">{h.rollNumber}</td>
                    <td className="cell-strong">{h.studentName}</td>
                    <td>{h.domain ?? '-'}</td>
                    <td>{h.graduationYear ?? '-'}</td>
                    <td>{h.profile}</td>
                    <td className="num">{h.ctc != null ? h.ctc.toFixed(2) : '-'}</td>
                    <td><span className={`badge ${OUTCOME_BADGE[h.acceptance] || 'badge-neutral'}`}>{h.acceptance}</span></td>
                    <td className="cell-sub">{h.comments ?? '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* ---------------- Current alumni ---------------- */}
      <section className="card table-card">
        <div className="card-header"><h2>Alumni presently working at {org.name}</h2></div>
        {org.currentAlumni.length === 0 ? (
          <div className="table-message">No alumni are presently working at {org.name}.</div>
        ) : (
          <div className="alumni-grid">
            {org.currentAlumni.map((a) => (
              <div className="alumni-card" key={a.alumniId}>
                <div className="alumni-avatar">{a.name.split(' ').map((n) => n[0]).join('').slice(0, 2)}</div>
                <div className="alumni-body">
                  <div className="cell-strong">{a.name}</div>
                  <div>{a.position ?? '-'}</div>
                  <div className="cell-sub">
                    {a.domain ?? '-'} · Batch of {a.graduationYear ?? '-'} · {a.rollNumber}
                  </div>
                  <div className="cell-sub">Working here since {formatDate(a.joiningDate)}</div>
                  <div className="alumni-contact">
                    <a className="link" href={`mailto:${a.email}`}>{a.email}</a>
                    {a.contactNumber && <span className="cell-sub">{a.contactNumber}</span>}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
