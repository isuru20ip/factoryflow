import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { api } from '../lib/api';
import { Factory, UserPlus } from 'lucide-react';
import type { RegisterRole, RoleName } from '../lib/types';

function getDefaultRoute(roles: RoleName[]): string {
  if (roles.includes('BUYER_LOCAL') || roles.includes('BUYER_OVERSEAS')) return '/buyer';
  return '/login';
}

export default function Register() {
  const [username, setUsername] = useState('');
  const [email, setEmail]       = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole]         = useState<RegisterRole>('BUYER_LOCAL');
  const [error, setError]       = useState('');
  const [loading, setLoading]   = useState(false);

  const navigate = useNavigate();
  const { signIn, isAuthenticated, user } = useAuth();

  useEffect(() => {
    if (isAuthenticated && user) navigate(getDefaultRoute(user.roles), { replace: true });
  }, [isAuthenticated, user, navigate]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const tokens = await api.register({ username, email, password, role });
      localStorage.setItem('accessToken', tokens.accessToken);
      const userData = await api.me();
      signIn(tokens.accessToken, tokens.refreshToken, userData);
      navigate(getDefaultRoute(userData.roles), { replace: true });
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'detail' in err
          ? (err as { detail: string }).detail
          : 'Registration failed. Please try again.';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card glass">
        <div className="auth-logo">
          <Factory size={40} color="var(--accent)" />
          <h1 className="auth-title">Create Account</h1>
          <p className="auth-subtitle">Join FactoryFlow as a buyer</p>
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="reg-username" className="label">Username</label>
            <input id="reg-username" className="input" type="text" value={username}
              onChange={(e) => setUsername(e.target.value)} placeholder="3–50 characters" required minLength={3} maxLength={50} />
          </div>
          <div className="field">
            <label htmlFor="reg-email" className="label">Email</label>
            <input id="reg-email" className="input" type="email" value={email}
              onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" required />
          </div>
          <div className="field">
            <label htmlFor="reg-password" className="label">Password</label>
            <input id="reg-password" className="input" type="password" value={password}
              onChange={(e) => setPassword(e.target.value)} placeholder="8–20 characters" required minLength={8} maxLength={20} />
          </div>
          <div className="field">
            <label htmlFor="reg-role" className="label">Account Type</label>
            <select id="reg-role" className="select" value={role} onChange={(e) => setRole(e.target.value as RegisterRole)}>
              <option value="BUYER_LOCAL">Buyer — Local (Domestic)</option>
              <option value="BUYER_OVERSEAS">Buyer — Overseas (International)</option>
            </select>
          </div>

          <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
            {loading ? <span className="btn-spinner" /> : <><UserPlus size={16} /> Create Account</>}
          </button>
        </form>

        <p className="auth-footer">
          Already have an account?{' '}
          <Link to="/login" className="link">Sign in</Link>
        </p>
      </div>
    </div>
  );
}
