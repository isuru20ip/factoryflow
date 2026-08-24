import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { ShieldOff, ArrowLeft } from 'lucide-react';
import type { RoleName } from '../lib/types';

function getHome(roles: RoleName[]): string {
  if (roles.includes('OWNER'))           return '/owner';
  if (roles.includes('MANAGER'))         return '/manager';
  if (roles.includes('WAREHOUSE'))       return '/warehouse';
  if (roles.includes('DELIVERY'))        return '/delivery';
  if (roles.some(r => ['BUYER_LOCAL','BUYER_OVERSEAS'].includes(r))) return '/buyer';
  return '/login';
}

export default function UnauthorizedPage() {
  const { user } = useAuth();
  const navigate = useNavigate();

  return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', minHeight: '100vh', background: 'var(--bg)' }}>
      <div style={{ textAlign: 'center', maxWidth: 400 }}>
        <ShieldOff size={52} color="var(--red)" style={{ marginBottom: '1rem' }} />
        <h2 style={{ marginBottom: '0.5rem' }}>Access Denied</h2>
        <p style={{ marginBottom: '2rem' }}>You don't have permission to view this page.</p>
        <button
          className="btn btn-primary"
          onClick={() => navigate(user ? getHome(user.roles) : '/login')}
        >
          <ArrowLeft size={16} /> Go to my Dashboard
        </button>
      </div>
    </div>
  );
}
