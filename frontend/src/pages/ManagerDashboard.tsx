import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { ShieldCheck, Check, X } from 'lucide-react';

export default function ManagerDashboard() {
  const [requests, setRequests] = useState<any[]>([]);
  const { token } = useAuth();

  const fetchRequests = async () => {
    const res = await fetch('/api/v1/credit-requests?status=PENDING', {
      headers: { Authorization: `Bearer ${token}` }
    });
    const data = await res.json();
    setRequests(data);
  };

  useEffect(() => {
    fetchRequests();
  }, [token]);

  const handleAction = async (id: string, action: 'approve' | 'reject') => {
    await fetch(`/api/v1/credit-requests/${id}/${action}`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${token}` }
    });
    fetchRequests();
  };

  return (
    <div>
      <h2 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '2rem' }}>
        <ShieldCheck /> Manager Dashboard
      </h2>
      
      <div className="card">
        <h3>Pending Credit Requests</h3>
        <table style={{ marginTop: '1rem' }}>
          <thead>
            <tr>
              <th>Date</th>
              <th>Amount</th>
              <th>Reason</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {requests.map(r => (
              <tr key={r.id}>
                <td>{new Date(r.requestedAt).toLocaleDateString()}</td>
                <td>{(r.requestedAmountMinor / 100).toFixed(2)} {r.currency}</td>
                <td>{r.reason}</td>
                <td>
                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    <button 
                      onClick={() => handleAction(r.id, 'approve')}
                      className="btn" 
                      style={{ background: '#166534', padding: '0.4rem', display: 'flex', alignItems: 'center' }}
                    >
                      <Check size={16} />
                    </button>
                    <button 
                      onClick={() => handleAction(r.id, 'reject')}
                      className="btn" 
                      style={{ background: '#991b1b', padding: '0.4rem', display: 'flex', alignItems: 'center' }}
                    >
                      <X size={16} />
                    </button>
                  </div>
                </td>
              </tr>
            ))}
            {requests.length === 0 && (
              <tr><td colSpan={4} style={{ textAlign: 'center', color: '#888' }}>No pending requests</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
