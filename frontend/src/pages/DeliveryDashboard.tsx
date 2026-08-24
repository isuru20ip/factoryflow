import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useToast } from '../context/ToastContext';
import { api } from '../lib/api';
import type { FulfillmentQueueItem, ApiProblem } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { LoadingRow } from '../components/shared/LoadingSpinner';
import { Truck, MapPin } from 'lucide-react';
import { getErrorMessage, isValidUrl } from '../lib/errorUtils';

type Tab = 'dispatched' | 'transit';

export default function DeliveryDashboard() {
  const { showToast } = useToast();
  const navigate      = useNavigate();
  const [tab, setTab] = useState<Tab>('dispatched');

  const [dispatched, setDispatched] = useState<FulfillmentQueueItem[]>([]);
  const [transit, setTransit]       = useState<FulfillmentQueueItem[]>([]);
  const [loading, setLoading]       = useState(true);
  const [actingId, setActingId]     = useState<string | null>(null);
  const [proofUrl, setProofUrl]     = useState('');
  const [deliveringId, setDeliveringId] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [d, t] = await Promise.all([
        api.getFulfillmentQueue('DISPATCHED_TO_COURIER'),
        api.getFulfillmentQueue('IN_TRANSIT'),
      ]);
      setDispatched(d);
      setTransit(t);
    } catch {
      showToast('Failed to load delivery queue.', 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => { load(); }, [load]);

  const handleInTransit = async (orderId: string) => {
    setActingId(orderId);
    try {
      await api.markInTransit(orderId);
      showToast('Marked as In Transit!', 'success');
      load();
    } catch (err) {
      showToast(getErrorMessage(err, 'Action failed.'), 'error');
    } finally {
      setActingId(null);
    }
  };

  const handleDeliver = async (orderId: string) => {
    setActingId(orderId);
    if (proofUrl && !isValidUrl(proofUrl)) {
      showToast('Proof of delivery URL must be a valid http/https URL.', 'error');
      setActingId(null);
      return;
    }
    try {
      await api.deliverOrder(orderId, proofUrl ? { proofOfDeliveryUrl: proofUrl } : {});
      showToast('Delivery confirmed!', 'success');
      setDeliveringId(null);
      setProofUrl('');
      load();
    } catch (err) {
      showToast((err as ApiProblem).detail || 'Action failed.', 'error');
    } finally {
      setActingId(null);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2><Truck size={20} /> Delivery Dashboard</h2>
        <p>Manage shipments from dispatch to delivery.</p>
      </div>

      <div className="tabs">
        <button className={`tab ${tab === 'dispatched' ? 'active' : ''}`} onClick={() => setTab('dispatched')}>
          Dispatched ({dispatched.length})
        </button>
        <button className={`tab ${tab === 'transit' ? 'active' : ''}`} onClick={() => setTab('transit')}>
          In Transit ({transit.length})
        </button>
      </div>

      {tab === 'dispatched' && (
        <div className="card">
          <div className="table-wrapper">
            <table>
              <thead>
                <tr><th>Order #</th><th>Status</th><th>Placed</th><th>Action</th></tr>
              </thead>
              <tbody>
                {loading ? <LoadingRow cols={4} /> :
                 dispatched.length === 0 ? (
                  <tr><td colSpan={4}><div className="empty-state">No dispatched orders.</div></td></tr>
                ) : dispatched.map((item) => (
                  <tr key={item.orderId}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem', cursor: 'pointer', color: 'var(--accent-2)' }}
                        onClick={() => navigate(`/delivery/orders/${item.orderId}`)}>
                      {item.orderNumber}
                    </td>
                    <td><StatusBadge status={item.orderStatus} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                    <td>
                      <button className="btn btn-primary" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                        disabled={actingId === item.orderId} onClick={() => handleInTransit(item.orderId)}>
                        {actingId === item.orderId ? <span className="btn-spinner" /> : <><Truck size={13} /> Mark In Transit</>}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'transit' && (
        <div className="card">
          <div className="table-wrapper">
            <table>
              <thead>
                <tr><th>Order #</th><th>Status</th><th>Placed</th><th style={{ minWidth: 260 }}>Confirm Delivery</th></tr>
              </thead>
              <tbody>
                {loading ? <LoadingRow cols={4} /> :
                 transit.length === 0 ? (
                  <tr><td colSpan={4}><div className="empty-state">No shipments in transit.</div></td></tr>
                ) : transit.map((item) => (
                  <tr key={item.orderId}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem', cursor: 'pointer', color: 'var(--accent-2)' }}
                        onClick={() => navigate(`/delivery/orders/${item.orderId}`)}>
                      {item.orderNumber}
                    </td>
                    <td><StatusBadge status={item.orderStatus} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                    <td>
                      {deliveringId === item.orderId ? (
                        <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
                          <input className="input" placeholder="Proof of delivery URL (optional)" style={{ maxWidth: 200 }}
                            value={proofUrl} onChange={(e) => setProofUrl(e.target.value)} />
                          <button className="btn btn-success" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                            disabled={actingId === item.orderId} onClick={() => handleDeliver(item.orderId)}>
                            {actingId === item.orderId ? <span className="btn-spinner" /> : 'Confirm'}
                          </button>
                          <button className="btn btn-ghost" style={{ padding: '0.35rem 0.5rem' }} onClick={() => setDeliveringId(null)}>✕</button>
                        </div>
                      ) : (
                        <button className="btn btn-success" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                          onClick={() => { setDeliveringId(item.orderId); setProofUrl(''); }}>
                          <MapPin size={13} /> Delivered
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
