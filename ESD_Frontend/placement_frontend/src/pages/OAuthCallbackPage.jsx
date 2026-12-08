import { useEffect, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getErrorMessage } from '../api/client';

/**
 * After Google login the backend (OAuth2LoginSuccessHandler) redirects the browser to
 *   http://localhost:3000/oauth2/callback?token=<JWT>
 * This page stores the token, loads the user and opens the Placement History page.
 */
export default function OAuthCallbackPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { loginWithToken } = useAuth();
  const handled = useRef(false);   // React StrictMode runs effects twice in development

  useEffect(() => {
    if (handled.current) return;
    handled.current = true;

    const token = searchParams.get('token');
    if (!token) {
      navigate(`/login?error=${encodeURIComponent('Google login did not return a token. Please try again.')}`, { replace: true });
      return;
    }

    loginWithToken(token)
      .then(() => navigate('/placements', { replace: true }))
      .catch((err) => navigate(`/login?error=${encodeURIComponent(getErrorMessage(err))}`, { replace: true }));
  }, [searchParams, navigate, loginWithToken]);

  return <div className="page-loader">Signing you in with Google…</div>;
}
