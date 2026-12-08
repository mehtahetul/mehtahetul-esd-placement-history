import { useEffect, useMemo, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { placementApi } from '../api/placementApi';
import { getErrorMessage } from '../api/client';
import Alert from '../components/Alert';

const FILTER_KEYS = ['organisationId', 'year', 'domainId', 'specialisationId', 'status', 'search'];

/** Placement history of all placed / unplaced students, with filters. */
export default function PlacementHistoryPage() {
  // Filters live in the URL (?organisationId=1&year=2024...) so Back / refresh keep them.
  const [searchParams, setSearchParams] = useSearchParams();
  const filters = useMemo(() => {
    const f = {};
    FILTER_KEYS.forEach((key) => { f[key] = searchParams.get(key) || ''; });
    if (!f.status) f.status = 'ALL';
    return f;
  }, [searchParams]);

  const [options, setOptions] = useState(null);
  const [rows, setRows] = useState([]);
  const [searchInput, setSearchInput] = useState(filters.search);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // 1. Load drop-down values once
  useEffect(() => {
    placementApi.getFilterOptions()
      .then(setOptions)
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  // 2. Re-load the table whenever a filter changes
  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError('');
    placementApi.getPlacementHistory(filters)
      .then((data) => { if (!cancelled) setRows(data); })
      .catch((err) => {
        if (!cancelled) {
          setRows([]);
          setError(getErrorMessage(err));
        }
      })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [filters]);

  const updateFilter = (key, value) => {
    const next = new URLSearchParams(searchParams);
    if (value === '' || (key === 'status' && value === 'ALL')) next.delete(key);
    else next.set(key, value);
    setSearchParams(next);
  };

  const applySearch = (event) => {
    event.preventDefault();
    updateFilter('search', searchInput.trim());
  };

  const clearFilters = () => {
    setSearchInput('');
    setSearchParams(new URLSearchParams());
  };

  const stats = useMemo(() => {
    const placed = rows.filter((r) => r.status === 'PLACED');
    const ctcs = placed.map((r) => r.ctc).filter((c) => c != null);
    return {
      total: rows.length,
      placed: placed.length,
      unplaced: rows.length - placed.length,
      rate: rows.length ? Math.round((placed.length / rows.length) * 100) : 0,
      avgCtc: ctcs.length ? (ctcs.reduce((a, b) => a + b, 0) / ctcs.length).toFixed(2) : '-',
      highestCtc: ctcs.length ? Math.max(...ctcs).toFixed(2) : '-',
    };
  }, [rows]);

  const selectedOrganisation = options?.organisations.find((o) => String(o.id) === filters.organisationId);
  const hasActiveFilters = FILTER_KEYS.some((key) => key !== 'status' && filters[key]) || filters.status !== 'ALL';

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Placement History</h1>
          <p className="muted">History of all placed and unplaced students. Filter by organisation, year, domain and more.</p>
        </div>
      </div>

      {/* ---------------- Filters ---------------- */}
      <section className="card filters">
        <div className="filter-grid">
          <div className="form-field">
            <label htmlFor="f-org">Organisation</label>
            <select id="f-org" value={filters.organisationId} onChange={(e) => updateFilter('organisationId', e.target.value)}>
              <option value="">All organisations</option>
              {options?.organisations.map((o) => <option key={o.id} value={o.id}>{o.name}</option>)}
            </select>
          </div>
          <div className="form-field">
            <label htmlFor="f-year">Graduation year</label>
            <select id="f-year" value={filters.year} onChange={(e) => updateFilter('year', e.target.value)}>
              <option value="">All years</option>
              {options?.years.map((y) => <option key={y} value={y}>{y}</option>)}
            </select>
          </div>
          <div className="form-field">
            <label htmlFor="f-domain">Domain</label>
            <select id="f-domain" value={filters.domainId} onChange={(e) => updateFilter('domainId', e.target.value)}>
              <option value="">All domains</option>
              {options?.domains.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </div>
          <div className="form-field">
            <label htmlFor="f-spec">Specialisation</label>
            <select id="f-spec" value={filters.specialisationId} onChange={(e) => updateFilter('specialisationId', e.target.value)}>
              <option value="">All specialisations</option>
              {options?.specialisations.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
            </select>
          </div>
          <div className="form-field">
            <label htmlFor="f-status">Status</label>
            <select id="f-status" value={filters.status} onChange={(e) => updateFilter('status', e.target.value)}>
              <option value="ALL">Placed & unplaced</option>
              <option value="PLACED">Placed only</option>
              <option value="UNPLACED">Unplaced only</option>
            </select>
          </div>
        </div>

        <form className="search-row" onSubmit={applySearch}>
          <input
            type="search"
            placeholder="Search by student name or roll number…"
            value={searchInput}
            maxLength={100}
            onChange={(e) => setSearchInput(e.target.value)}
          />
          <button type="submit" className="btn btn-primary">Search</button>
          <button type="button" className="btn btn-outline" onClick={clearFilters} disabled={!hasActiveFilters && !searchInput}>
            Clear filters
          </button>
        </form>
      </section>

      {/* Selecting an organisation offers its full placement history + current alumni */}
      {selectedOrganisation && (
        <div className="org-banner">
          <div>
            <strong>{selectedOrganisation.name}</strong> selected — the table shows students placed there.
          </div>
          <Link to={`/organisations/${selectedOrganisation.id}`} className="btn btn-primary">
            View full placement history &amp; current alumni →
          </Link>
        </div>
      )}

      <Alert type="error" onClose={() => setError('')}>{error}</Alert>

      {/* ---------------- Summary ---------------- */}
      <section className="stat-grid">
        <div className="stat"><span className="stat-label">Students</span><span className="stat-value">{stats.total}</span></div>
        <div className="stat"><span className="stat-label">Placed</span><span className="stat-value text-success">{stats.placed}</span></div>
        <div className="stat"><span className="stat-label">Unplaced</span><span className="stat-value text-muted">{stats.unplaced}</span></div>
        <div className="stat"><span className="stat-label">Placement rate</span><span className="stat-value">{stats.rate}%</span></div>
        <div className="stat"><span className="stat-label">Average CTC (LPA)</span><span className="stat-value">{stats.avgCtc}</span></div>
        <div className="stat"><span className="stat-label">Highest CTC (LPA)</span><span className="stat-value">{stats.highestCtc}</span></div>
      </section>

      {/* ---------------- Table ---------------- */}
      <section className="card table-card">
        {loading ? (
          <div className="table-message">Loading placement history…</div>
        ) : rows.length === 0 ? (
          <div className="table-message">
            <strong>No students match the selected filters.</strong>
            <span className="muted">Try removing a filter or changing the search text.</span>
          </div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Roll no.</th>
                  <th>Student</th>
                  <th>Domain</th>
                  <th>Specialisation</th>
                  <th>Year</th>
                  <th>Status</th>
                  <th>Organisation</th>
                  <th>Profile</th>
                  <th className="num">CTC (LPA)</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((r) => (
                  <tr key={r.studentId}>
                    <td className="mono">{r.rollNumber}</td>
                    <td>
                      <div className="cell-strong">{r.studentName}</div>
                      <div className="cell-sub">CGPA {r.cgpa != null ? r.cgpa.toFixed(2) : '-'}</div>
                    </td>
                    <td>{r.domain ?? '-'}</td>
                    <td>{r.specialisation ?? '-'}</td>
                    <td>{r.graduationYear ?? '-'}</td>
                    <td>
                      <span className={`badge ${r.status === 'PLACED' ? 'badge-success' : 'badge-neutral'}`}>
                        {r.status === 'PLACED' ? 'Placed' : 'Unplaced'}
                      </span>
                    </td>
                    <td>
                      {r.organisationId
                        ? <Link to={`/organisations/${r.organisationId}`} className="link">{r.organisation}</Link>
                        : '-'}
                    </td>
                    <td>{r.profile ?? '-'}</td>
                    <td className="num">{r.ctc != null ? r.ctc.toFixed(2) : '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
