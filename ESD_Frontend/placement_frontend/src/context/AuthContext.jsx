import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authApi } from '../api/authApi';
import { tokenStorage } from '../api/client';

const AuthContext = createContext(null);

/**
 * Holds the logged-in employee for the whole app.
 * On page load, if a token is stored, it asks the backend "who am I?" (GET /api/v1/auth/me).
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!tokenStorage.get()) {
      setLoading(false);
      return;
    }
    authApi.me()
      .then(setUser)
      .catch(() => tokenStorage.clear())
      .finally(() => setLoading(false));
  }, []);

  /** Email + password login. Throws the axios error on failure (shown by the login page). */
  const loginWithPassword = useCallback(async (email, password) => {
    const { token, user: loggedInUser } = await authApi.login(email, password);
    tokenStorage.set(token);
    setUser(loggedInUser);
    return loggedInUser;
  }, []);

  /** Used after Google login: the backend redirected us here with ?token=... */
  const loginWithToken = useCallback(async (token) => {
    tokenStorage.set(token);
    try {
      const loggedInUser = await authApi.me();
      setUser(loggedInUser);
      return loggedInUser;
    } catch (error) {
      tokenStorage.clear();
      throw error;
    }
  }, []);

  const logout = useCallback(() => {
    tokenStorage.clear();
    setUser(null);
  }, []);

  const value = useMemo(() => ({
    user,
    loading,
    isAdmin: user?.role === 'ADMIN',
    loginWithPassword,
    loginWithToken,
    logout,
  }), [user, loading, loginWithPassword, loginWithToken, logout]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside <AuthProvider>');
  }
  return context;
}
