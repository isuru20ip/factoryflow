import { useState, useEffect } from 'react';
import { useNavigate, Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { api } from '../lib/api';
import { Factory, LogIn } from 'lucide-react';
import type { RoleName } from '../lib/types';

function getDefaultRoute(roles: RoleName[]): string {
  if (roles.includes('OWNER'))           return '/owner';
  if (roles.includes('MANAGER'))         return '/manager';
  if (roles.includes('WAREHOUSE'))       return '/warehouse';
  if (roles.includes('DELIVERY'))        return '/delivery';
  if (roles.includes('BUYER_LOCAL'))     return '/buyer';
  if (roles.includes('BUYER_OVERSEAS'))  return '/buyer';
  return '/login';
}

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { signIn, isAuthenticated, user } = useAuth();

  // Already logged in — redirect
  useEffect(() => {
    if (isAuthenticated && user) {
      navigate(getDefaultRoute(user.roles), { replace: true });
    }
  }, [isAuthenticated, user, navigate]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      // Step 1 — get tokens
      const tokens = await api.login({ username, password });
      // Step 2 — get user profile (this is where roles live)
      // Temporarily store access token so api.me() can use it
      localStorage.setItem('accessToken', tokens.accessToken);
      const userData = await api.me();
      // Step 3 — commit to context
      signIn(tokens.accessToken, tokens.refreshToken, userData);
      navigate(getDefaultRoute(userData.roles), { replace: true });
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'detail' in err
          ? (err as { detail: string }).detail
          : 'Invalid username or password.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const expired = searchParams.get('expired');

  return (
    <div className="auth-page">
      <div className="auth-card glass">
        <div className="auth-logo">
          <Factory size={40} color="var(--accent)" />
          <h1 className="auth-title">FactoryFlow</h1>
          <p className="auth-subtitle">Sign in to your account</p>
        </div>

        {expired && (
          <div className="alert alert-warning">Your session expired. Please sign in again.</div>
        )}
        {error && <div className="alert alert-error">{error}</div>}

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="login-username" className="label">Username</label>
            <input
              id="login-username"
              className="input"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="your_username"
              autoComplete="username"
              required
            />
          </div>
          <div className="field">
            <label htmlFor="login-password" className="label">Password</label>
            <input
              id="login-password"
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              autoComplete="current-password"
              required
            />
          </div>

          <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
            {loading ? (
              <span className="btn-spinner" />
            ) : (
              <>
                <LogIn size={16} /> Sign In
              </>
            )}
          </button>
        </form>

        <p className="auth-footer">
          Don't have an account?{' '}
          <Link to="/register" className="link">Create account</Link>
        </p>

        <div className="demo-accounts">
          <p className="demo-title">Demo Accounts</p>
          <div className="demo-grid">
            {[
              ['buyer1', 'BUYER_LOCAL'],
              ['manager', 'MANAGER'],
              ['warehouse1', 'WAREHOUSE'],
              ['delivery1', 'DELIVERY'],
              ['owner', 'OWNER'],
            ].map(([u, role]) => (
              <button
                key={u}
                type="button"
                className="demo-btn"
                onClick={() => { setUsername(u); setPassword('FactoryFlow123!'); }}
              >
                <span className="demo-user">{u}</span>
                <span className="demo-role">{role}</span>
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
