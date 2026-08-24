import { useState } from 'react';
import { api } from '../../../lib/api';
import type { FulfillmentQueueItem } from '../../../lib/types';
import { StatusBadge } from '../../shared/StatusBadge';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { Package, Truck } from 'lucide-react';

interface Props {
  items: FulfillmentQueueItem[];
  loading: boolean;
  onAct: (action: () => Promise<unknown>, successMsg: string) => Promise<void>;
}

export function WarehouseQueueTable({ items, loading, onAct }: Props) {
  const [actingId, setActingId] = useState<string | null>(null);
  const [dispatchForm, setDispatchForm] = useState({ courier: '', tracking: '' });
  const [dispatchingId, setDispatchingId] = useState<string | null>(null);

  const handleAct = (id: string, action: () => Promise<unknown>, successMsg: string) => {
    setActingId(id);
    onAct(action, successMsg).finally(() => {
      setActingId(null);
      setDispatchingId(null);
    });
  };

  return (
    <div className="card">
      <p className="card-title"><Package size={11} style={{ display: 'inline', marginRight: 4 }} />Warehouse — Ready for Picking & Dispatch</p>
      <div className="table-wrapper">
        <table>
          <thead><tr><th>Order #</th><th>Status</th><th>Placed</th><th>Action</th></tr></thead>
          <tbody>
            {loading ? <LoadingRow cols={4} /> :
             items.length === 0 ? <tr><td colSpan={4}><div className="empty-state">Nothing to action.</div></td></tr> :
             items.map((item) => (
              <tr key={item.orderId}>
                <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                <td><StatusBadge status={item.orderStatus} /></td>
                <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                <td>
                  {item.orderStatus === 'READY_FOR_PICKING' ? (
                    <button className="btn btn-primary" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                      disabled={actingId === item.orderId}
                      onClick={() => handleAct(item.orderId, () => api.packOrder(item.orderId), 'Packed!')}>
                      {actingId === item.orderId ? <span className="btn-spinner" /> : <><Package size={12} /> Pack</>}
                    </button>
                  ) : dispatchingId === item.orderId ? (
                    <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
                      <input className="input" placeholder="Courier" style={{ maxWidth: 90 }} value={dispatchForm.courier} onChange={(e) => setDispatchForm((f) => ({ ...f, courier: e.target.value }))} />
                      <input className="input" placeholder="Tracking" style={{ maxWidth: 110 }} value={dispatchForm.tracking} onChange={(e) => setDispatchForm((f) => ({ ...f, tracking: e.target.value }))} />
                      <button className="btn btn-success" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                        disabled={actingId === item.orderId}
                        onClick={() => handleAct(item.orderId, () => api.dispatchOrder(item.orderId, { courier: dispatchForm.courier, trackingNumber: dispatchForm.tracking }), 'Dispatched!')}>
                        Send
                      </button>
                      <button className="btn btn-ghost" style={{ padding: '0.3rem 0.5rem' }} onClick={() => setDispatchingId(null)}>✕</button>
                    </div>
                  ) : (
                    <button className="btn btn-success" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                      onClick={() => { setDispatchingId(item.orderId); setDispatchForm({ courier: '', tracking: '' }); }}>
                      <Truck size={12} /> Dispatch
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
