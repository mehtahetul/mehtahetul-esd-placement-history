import axios from 'axios';

/** Backend base URL. Override with VITE_API_URL in a .env file if needed. */
export const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:9191';

const TOKEN_KEY = 'placement_token';

/** The JWT is kept in localStorage so the user stays logged in across page refreshes. */
export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// Attach "Authorization: Bearer <token>" to every request.
api.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If the server says our token is no longer valid (expired / user deleted), log out and go to the login page.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && tokenStorage.get()) {
      tokenStorage.clear();
      const message = error.response.data?.message || 'Your session has expired. Please log in again.';
      window.location.assign(`/login?error=${encodeURIComponent(message)}`);
    }
    return Promise.reject(error);
  },
);

/** Turns any axios error into a message that can be shown to the user. */
export function getErrorMessage(error) {
  if (!error?.response) {
    if (error?.code === 'ECONNABORTED') {
      return 'The server took too long to respond. Please try again.';
    }
    return `Cannot reach the server. Make sure the backend is running at ${API_BASE_URL}.`;
  }
  return error.response.data?.message || `Request failed with status ${error.response.status}`;
}

/** Per-field validation messages returned by the backend (HTTP 400). */
export function getFieldErrors(error) {
  return error?.response?.data?.fieldErrors || {};
}

export default api;
