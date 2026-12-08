import api from './client';

/** Admin-only endpoints (the backend returns 403 for normal users). */
export const adminApi = {
  getEmployees: () => api.get('/api/v1/admin/employees').then((res) => res.data),
  getDepartments: () => api.get('/api/v1/admin/departments').then((res) => res.data),
  createEmployee: (employee) => api.post('/api/v1/admin/employees', employee).then((res) => res.data),
  updateEmployee: (id, employee) => api.put(`/api/v1/admin/employees/${id}`, employee).then((res) => res.data),
  deleteEmployee: (id) => api.delete(`/api/v1/admin/employees/${id}`),
};
