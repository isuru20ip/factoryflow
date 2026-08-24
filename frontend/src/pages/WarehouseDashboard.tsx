import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useToast } from '../context/ToastContext';
import { api } from '../lib/api';
import type { FulfillmentQueueItem, ApiProblem } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { LoadingRow } from '../components/shared/LoadingSpinner';
import { Package, Truck } from 'lucide-react';

type Tab = 'picking' | 'dispatch';

export default function WarehouseDashboard() {
  const { showToast } = useToast();
  const navigate      = useNavigate();
  const [tab, setTab] = useState<Tab>('picking');

  const [picking, setPicking]   = useState<FulfillmentQueueItem[]>([]);
  const [packed, setPacked]     = useState<FulfillmentQueueItem[]>([]);
  const [loading, setLoading]   = useState(true);
  const [actingId, setActingId] = useState<string | null>(null);

  // Dispatch form inline
  const [dispatchForm, setDispatchForm] = useState<{ courier: string; tracking: string }>({ courier: '', tracking: '' });
  const [dispatchingId, setDispatchingId] = useState<string | null>(null);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [p, pk] = await Promise.all([
        api.getFulfillmentQueue('READY_FOR_PICKING'),
        api.getFulfillmentQueue('PACKED'),
      ]);
      setPicking(p);
      setPacked(pk);
    } catch {
      showToast('Failed to load warehouse queue.', 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => { load(); }, [load]);

  const handlePack = async (orderId: string) => {
    setActingId(orderId);
    try {
      await api.packOrder(orderId);
      showToast('Order packed successfully!', 'success');
      load();
    } catch (err) {
      showToast((err as ApiProblem).detail || 'Failed to pack order.', 'error');
    } finally {
      setActingId(null);
    }
  };

  const handleDispatch = async (orderId: string) => {
    if (!dispatchForm.courier || !dispatchForm.tracking) {
      showToast('Please fill in courier and tracking number.', 'error');
      return;
    }
    setActingId(orderId);
    try {
      await api.dispatchOrder(orderId, { courier: dispatchForm.courier, trackingNumber: dispatchForm.tracking });
      showToast('Order dispatched to courier!', 'success');
      setDispatchingId(null);
      setDispatchForm({ courier: '', tracking: '' });
      load();
    } catch (err) {
      showToast((err as ApiProblem).detail || 'Failed to dispatch order.', 'error');
    } finally {
      setActingId(null);
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2><Package size={20} /> Warehouse Dashboard</h2>
        <p>Pack orders and dispatch to couriers.</p>
      </div>

      <div className="tabs">
        <button className={`tab ${tab === 'picking' ? 'active' : ''}`} onClick={() => setTab('picking')}>
          Ready for Picking ({picking.length})
        </button>
        <button className={`tab ${tab === 'dispatch' ? 'active' : ''}`} onClick={() => setTab('dispatch')}>
          Ready to Dispatch ({packed.length})
        </button>
      </div>

      {tab === 'picking' && (
        <div className="card">
          <div className="table-wrapper">
            <table>
              <thead>
                <tr><th>Order #</th><th>Status</th><th>Placed</th><th>Action</th></tr>
              </thead>
              <tbody>
                {loading ? <LoadingRow cols={4} /> :
                 picking.length === 0 ? (
                  <tr><td colSpan={4}><div className="empty-state">No orders ready for picking.</div></td></tr>
                ) : picking.map((item) => (
                  <tr key={item.orderId}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem', cursor: 'pointer', color: 'var(--accent-2)' }}
                        onClick={() => navigate(`/warehouse/orders/${item.orderId}`)}>
                      {item.orderNumber}
                    </td>
                    <td><StatusBadge status={item.orderStatus} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                    <td>
                      <button className="btn btn-primary" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                        disabled={actingId === item.orderId} onClick={() => handlePack(item.orderId)}>
                        {actingId === item.orderId ? <span className="btn-spinner" /> : <><Package size={13} /> Pack</>}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'dispatch' && (
        <div className="card">
          <div className="table-wrapper">
            <table>
              <thead>
                <tr><th>Order #</th><th>Status</th><th>Placed</th><th style={{ minWidth: 280 }}>Dispatch</th></tr>
              </thead>
              <tbody>
                {loading ? <LoadingRow cols={4} /> :
                 packed.length === 0 ? (
                  <tr><td colSpan={4}><div className="empty-state">No orders packed yet.</div></td></tr>
                ) : packed.map((item) => (
                  <tr key={item.orderId}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem', cursor: 'pointer', color: 'var(--accent-2)' }}
                        onClick={() => navigate(`/warehouse/orders/${item.orderId}`)}>
                      {item.orderNumber}
                    </td>
                    <td><StatusBadge status={item.orderStatus} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                    <td>
                      {dispatchingId === item.orderId ? (
                        <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
                          <input className="input" placeholder="Courier" style={{ maxWidth: 100 }}
                            value={dispatchForm.courier} onChange={(e) => setDispatchForm((f) => ({ ...f, courier: e.target.value }))} />
                          <input className="input" placeholder="Tracking #" style={{ maxWidth: 120 }}
                            value={dispatchForm.tracking} onChange={(e) => setDispatchForm((f) => ({ ...f, tracking: e.target.value }))} />
                          <button className="btn btn-primary" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                            disabled={actingId === item.orderId} onClick={() => handleDispatch(item.orderId)}>
                            {actingId === item.orderId ? <span className="btn-spinner" /> : 'Send'}
                          </button>
                          <button className="btn btn-ghost" style={{ padding: '0.35rem 0.5rem' }} onClick={() => setDispatchingId(null)}>✕</button>
                        </div>
                      ) : (
                        <button className="btn btn-success" style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                          onClick={() => { setDispatchingId(item.orderId); setDispatchForm({ courier: '', tracking: '' }); }}>
                          <Truck size={13} /> Dispatch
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
