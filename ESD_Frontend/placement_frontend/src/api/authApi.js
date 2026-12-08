import api, { API_BASE_URL } from './client';

export const authApi = {
  /** Email + password login -> { token, user } */
  login: (email, password) =>
    api.post('/api/v1/auth/login', { email, password }).then((res) => res.data),

  /** The currently logged-in employee -> { id, name, email, title, department, role } */
  me: () => api.get('/api/v1/auth/me').then((res) => res.data),

  /** Google login is a full-page redirect handled by Spring Security on the backend. */
  startGoogleLogin: () => {
    window.location.href = `${API_BASE_URL}/oauth2/authorization/google`;
  },
};
