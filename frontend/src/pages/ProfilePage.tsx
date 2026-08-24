import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../lib/api';
import { getErrorMessage } from '../lib/errorUtils';
import { useToast } from '../context/ToastContext';
import { User, Mail, Shield, Calendar, Lock, Edit2, Save, X } from 'lucide-react';
import { LoadingSpinner } from '../components/shared/LoadingSpinner';
import type { UserResponse } from '../lib/types';

export default function ProfilePage() {
  const { user: ctxUser, updateUser } = useAuth();
  const { showToast } = useToast();
  const [user, setUser]       = useState<UserResponse | null>(ctxUser);
  const [loading, setLoading] = useState(false);
  const [error, setError]     = useState('');

  // Edit mode
  const [editing, setEditing] = useState(false);
  const [saving, setSaving]   = useState(false);
  const [form, setForm] = useState({
    email: '',
    newPassword: '',
    confirmPassword: '',
    currentPassword: '',
  });
  const [formError, setFormError] = useState('');

  useEffect(() => {
    setLoading(true);
    api.me()
      .then((u) => { setUser(u); updateUser(u); })
      .catch(() => setError('Failed to load profile.'))
      .finally(() => setLoading(false));
  }, [updateUser]);

  const openEdit = () => {
    setForm({ email: user?.email ?? '', newPassword: '', confirmPassword: '', currentPassword: '' });
    setFormError('');
    setEditing(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setFormError('');

    // Validate
    if (form.newPassword && form.newPassword !== form.confirmPassword) {
      setFormError('New passwords do not match.');
      return;
    }
    if (form.newPassword && form.newPassword.length < 8) {
      setFormError('New password must be at least 8 characters.');
      return;
    }

    const payload: { email?: string; newPassword?: string; currentPassword: string } = {
      currentPassword: form.currentPassword,
    };
    if (form.email && form.email !== user?.email) payload.email = form.email;
    if (form.newPassword) payload.newPassword = form.newPassword;

    if (!payload.email && !payload.newPassword) {
      setFormError('No changes to save.');
      return;
    }

    setSaving(true);
    try {
      const updated = await api.updateMe(payload);
      setUser(updated);
      updateUser(updated);
      setEditing(false);
      showToast('Profile updated successfully.', 'success');
    } catch (err) {
      setFormError(getErrorMessage(err, 'Failed to update profile.'));
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading profile…" />;

  return (
    <div>
      <div className="page-header">
        <h2><User size={20} /> My Profile</h2>
        <p>Your account details and role permissions.</p>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {user && (
        <div className="grid-2" style={{ maxWidth: 700 }}>
          <div className="card">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <p className="card-title" style={{ marginBottom: 0 }}>Account Info</p>
              {!editing && (
                <button className="btn" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }} onClick={openEdit}>
                  <Edit2 size={13} /> Edit
                </button>
              )}
            </div>

            {!editing ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
                <div className="info-item">
                  <span className="info-label"><User size={11} style={{ display: 'inline', marginRight: 4 }} />Username</span>
                  <span className="info-value">{user.username}</span>
                </div>
                <div className="info-item">
                  <span className="info-label"><Mail size={11} style={{ display: 'inline', marginRight: 4 }} />Email</span>
                  <span className="info-value">{user.email}</span>
                </div>
                <div className="info-item">
                  <span className="info-label"><Calendar size={11} style={{ display: 'inline', marginRight: 4 }} />Member Since</span>
                  <span className="info-value">{new Date(user.createdAt).toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' })}</span>
                </div>
                <div className="info-item">
                  <span className="info-label">Status</span>
                  <span className="badge" style={{ color: user.active ? 'var(--green)' : 'var(--red)', background: user.active ? 'rgba(74,222,128,0.1)' : 'rgba(248,113,113,0.1)', border: `1px solid ${user.active ? 'rgba(74,222,128,0.25)' : 'rgba(248,113,113,0.25)'}` }}>
                    {user.active ? 'Active' : 'Inactive'}
                  </span>
                </div>
              </div>
            ) : (
              <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                <div className="field">
                  <label className="label"><Mail size={11} style={{ display: 'inline', marginRight: 4 }} />New Email</label>
                  <input
                    className="input"
                    type="email"
                    value={form.email}
                    onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))}
                    placeholder={user.email}
                  />
                </div>
                <div className="field">
                  <label className="label"><Lock size={11} style={{ display: 'inline', marginRight: 4 }} />New Password</label>
                  <input
                    className="input"
                    type="password"
                    value={form.newPassword}
                    onChange={(e) => setForm((f) => ({ ...f, newPassword: e.target.value }))}
                    placeholder="Leave blank to keep current"
                    autoComplete="new-password"
                  />
                </div>
                {form.newPassword && (
                  <div className="field">
                    <label className="label">Confirm New Password</label>
                    <input
                      className="input"
                      type="password"
                      value={form.confirmPassword}
                      onChange={(e) => setForm((f) => ({ ...f, confirmPassword: e.target.value }))}
                      autoComplete="new-password"
                    />
                  </div>
                )}
                <div className="field">
                  <label className="label"><Lock size={11} style={{ display: 'inline', marginRight: 4 }} />Current Password <span style={{ color: 'var(--red)' }}>*</span></label>
                  <input
                    className="input"
                    type="password"
                    required
                    value={form.currentPassword}
                    onChange={(e) => setForm((f) => ({ ...f, currentPassword: e.target.value }))}
                    autoComplete="current-password"
                    placeholder="Required to confirm changes"
                  />
                </div>

                {formError && <div className="alert alert-error" style={{ fontSize: '0.85rem' }}>{formError}</div>}

                <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end' }}>
                  <button type="button" className="btn" onClick={() => setEditing(false)} disabled={saving}>
                    <X size={13} /> Cancel
                  </button>
                  <button type="submit" className="btn btn-primary" disabled={saving}>
                    {saving ? <span className="btn-spinner" /> : <><Save size={13} /> Save Changes</>}
                  </button>
                </div>
              </form>
            )}
          </div>

          <div className="card">
            <p className="card-title"><Shield size={11} style={{ display: 'inline', marginRight: 4 }} />Assigned Roles</p>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', marginTop: '0.5rem' }}>
              {user.roles.map((r) => (
                <div key={r} className="badge" style={{ color: 'var(--accent-2)', background: 'rgba(124,109,250,0.1)', border: '1px solid rgba(124,109,250,0.25)', display: 'inline-flex', width: 'fit-content' }}>
                  {r.replace('_', ' ')}
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
