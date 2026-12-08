import { useCallback, useEffect, useState } from 'react';
import { adminApi } from '../api/adminApi';
import { getErrorMessage, getFieldErrors } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Alert from '../components/Alert';

const EMPTY_FORM = { firstName: '', lastName: '', email: '', title: '', departmentId: '', role: 'USER', password: '' };
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const NAME_PATTERN = /^[A-Za-z .'-]*$/;

/** ADMIN ONLY: decide which employees can log in (Google or password) and with which role. */
export default function ManageEmployeesPage() {
  const { user } = useAuth();
  const [employees, setEmployees] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [saving, setSaving] = useState(false);

  const loadEmployees = useCallback(() => {
    return adminApi.getEmployees()
      .then(setEmployees)
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  useEffect(() => {
    Promise.all([loadEmployees(), adminApi.getDepartments().then(setDepartments)])
      .catch((err) => setError(getErrorMessage(err)))
      .finally(() => setLoading(false));
  }, [loadEmployees]);

  const setField = (name, value) => {
    setForm((prev) => ({ ...prev, [name]: value }));
    setFieldErrors((prev) => ({ ...prev, [name]: undefined }));
  };

  const resetForm = () => {
    setForm(EMPTY_FORM);
    setEditingId(null);
    setFieldErrors({});
  };

  const startEdit = (employee) => {
    setEditingId(employee.id);
    setForm({
      firstName: employee.firstName ?? '',
      lastName: employee.lastName ?? '',
      email: employee.email ?? '',
      title: employee.title ?? '',
      departmentId: employee.departmentId ? String(employee.departmentId) : '',
      role: employee.role,
      password: '',
    });
    setFieldErrors({});
    setError('');
    setSuccess('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  /** Same rules as the backend, so the user gets instant feedback (the backend still re-checks). */
  const validate = () => {
    const errors = {};
    if (!form.firstName.trim()) errors.firstName = 'First name is required';
    else if (!NAME_PATTERN.test(form.firstName)) errors.firstName = "Only letters, spaces, . ' and -";
    if (form.lastName && !NAME_PATTERN.test(form.lastName)) errors.lastName = "Only letters, spaces, . ' and -";
    if (!form.email.trim()) errors.email = 'Email is required';
    else if (!EMAIL_PATTERN.test(form.email.trim())) errors.email = 'Enter a valid email address';
    if (!form.departmentId) errors.departmentId = 'Department is required';
    if (form.password && (form.password.length < 6 || form.password.length > 64)) {
      errors.password = 'Password must be 6 to 64 characters';
    }
    setFieldErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setSuccess('');
    if (!validate()) return;

    const payload = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      email: form.email.trim(),
      title: form.title.trim(),
      departmentId: Number(form.departmentId),
      role: form.role,
      password: form.password ? form.password : null,
    };

    setSaving(true);
    try {
      if (editingId) {
        await adminApi.updateEmployee(editingId, payload);
        setSuccess(`Employee ${payload.email} updated.`);
      } else {
        await adminApi.createEmployee(payload);
        setSuccess(`Employee ${payload.email} added. They can now log in.`);
      }
      resetForm();
      await loadEmployees();
    } catch (err) {
      setError(getErrorMessage(err));
      setFieldErrors(getFieldErrors(err));
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (employee) => {
    if (!window.confirm(`Remove ${employee.email}? They will no longer be able to log in.`)) return;
    setError('');
    setSuccess('');
    try {
      await adminApi.deleteEmployee(employee.id);
      setSuccess(`Employee ${employee.email} removed.`);
      if (editingId === employee.id) resetForm();
      await loadEmployees();
    } catch (err) {
      setError(getErrorMessage(err));
    }
  };

  const isSelf = (employee) => employee.email.toLowerCase() === user?.email?.toLowerCase();

  return (
    <div>
      <div className="page-header">
        <div>
          <h1>Manage Employees</h1>
          <p className="muted">
            Only employees listed here can log in. <strong>USER</strong>s must belong to the Outreach department;
            <strong> ADMIN</strong>s can always log in and manage this list.
          </p>
        </div>
      </div>

      <Alert type="success" onClose={() => setSuccess('')}>{success}</Alert>
      <Alert type="error" onClose={() => setError('')}>{error}</Alert>

      {/* ---------------- Add / edit form ---------------- */}
      <section className="card">
        <div className="card-header">
          <h2>{editingId ? 'Edit employee' : 'Add employee'}</h2>
        </div>
        <form className="employee-form" onSubmit={handleSubmit} noValidate>
          <div className="form-grid">
            <div className="form-field">
              <label htmlFor="e-first">First name *</label>
              <input id="e-first" value={form.firstName} maxLength={50}
                     className={fieldErrors.firstName ? 'invalid' : ''}
                     onChange={(e) => setField('firstName', e.target.value)} />
              {fieldErrors.firstName && <span className="field-error">{fieldErrors.firstName}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="e-last">Last name</label>
              <input id="e-last" value={form.lastName} maxLength={50}
                     className={fieldErrors.lastName ? 'invalid' : ''}
                     onChange={(e) => setField('lastName', e.target.value)} />
              {fieldErrors.lastName && <span className="field-error">{fieldErrors.lastName}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="e-email">Email (Google account) *</label>
              <input id="e-email" type="email" value={form.email} maxLength={100}
                     className={fieldErrors.email ? 'invalid' : ''}
                     onChange={(e) => setField('email', e.target.value)} />
              {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="e-title">Title</label>
              <input id="e-title" value={form.title} maxLength={100}
                     onChange={(e) => setField('title', e.target.value)} />
            </div>
            <div className="form-field">
              <label htmlFor="e-dept">Department *</label>
              <select id="e-dept" value={form.departmentId}
                      className={fieldErrors.departmentId ? 'invalid' : ''}
                      onChange={(e) => setField('departmentId', e.target.value)}>
                <option value="">Select department</option>
                {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
              </select>
              {fieldErrors.departmentId && <span className="field-error">{fieldErrors.departmentId}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="e-role">Role *</label>
              <select id="e-role" value={form.role} onChange={(e) => setField('role', e.target.value)}>
                <option value="USER">USER (Normal user)</option>
                <option value="ADMIN">ADMIN</option>
              </select>
              {fieldErrors.role && <span className="field-error">{fieldErrors.role}</span>}
            </div>
            <div className="form-field">
              <label htmlFor="e-pass">Password {editingId ? '(leave empty to keep)' : '(optional)'}</label>
              <input id="e-pass" type="password" value={form.password} autoComplete="new-password"
                     className={fieldErrors.password ? 'invalid' : ''}
                     onChange={(e) => setField('password', e.target.value)} />
              {fieldErrors.password
                ? <span className="field-error">{fieldErrors.password}</span>
                : <span className="field-hint">Only needed for email login. Google login needs no password.</span>}
            </div>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving…' : editingId ? 'Save changes' : 'Add employee'}
            </button>
            {editingId && <button type="button" className="btn btn-outline" onClick={resetForm}>Cancel</button>}
          </div>
        </form>
      </section>

      {/* ---------------- Employee list ---------------- */}
      <section className="card table-card">
        <div className="card-header"><h2>Employees ({employees.length})</h2></div>
        {loading ? (
          <div className="table-message">Loading employees…</div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Title</th>
                  <th>Department</th>
                  <th>Role</th>
                  <th>Password login</th>
                  <th className="num">Actions</th>
                </tr>
              </thead>
              <tbody>
                {employees.map((e) => (
                  <tr key={e.id} className={editingId === e.id ? 'row-selected' : ''}>
                    <td className="cell-strong">
                      {e.firstName} {e.lastName} {isSelf(e) && <span className="cell-sub">(you)</span>}
                    </td>
                    <td>{e.email}</td>
                    <td>{e.title ?? '-'}</td>
                    <td>{e.department ?? '-'}</td>
                    <td><span className={`badge ${e.role === 'ADMIN' ? 'badge-admin' : 'badge-user'}`}>{e.role}</span></td>
                    <td>{e.passwordSet ? 'Yes' : 'Google only'}</td>
                    <td className="num actions">
                      <button type="button" className="btn btn-small btn-outline" onClick={() => startEdit(e)}>Edit</button>
                      <button type="button" className="btn btn-small btn-danger" onClick={() => handleDelete(e)}
                              disabled={isSelf(e)} title={isSelf(e) ? 'You cannot delete your own account' : ''}>
                        Delete
                      </button>
                    </td>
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
