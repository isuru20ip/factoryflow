import { useState } from 'react';
import { api } from '../../../lib/api';
import type { FulfillmentQueueItem } from '../../../lib/types';
import { StatusBadge } from '../../shared/StatusBadge';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { Truck, MapPin } from 'lucide-react';

interface Props {
  items: FulfillmentQueueItem[];
  loading: boolean;
  onAct: (action: () => Promise<unknown>, successMsg: string) => Promise<void>;
}

export function DeliveryQueueTable({ items, loading, onAct }: Props) {
  const [actingId, setActingId] = useState<string | null>(null);
  const [proofUrl, setProofUrl] = useState('');
  const [deliveringId, setDeliveringId] = useState<string | null>(null);

  const handleAct = (id: string, action: () => Promise<unknown>, successMsg: string) => {
    setActingId(id);
    onAct(action, successMsg).finally(() => {
      setActingId(null);
      setDeliveringId(null);
    });
  };

  return (
    <div className="card">
      <p className="card-title"><Truck size={11} style={{ display: 'inline', marginRight: 4 }} />Delivery — Dispatched & In Transit</p>
      <div className="table-wrapper">
        <table>
          <thead><tr><th>Order #</th><th>Status</th><th>Placed</th><th>Action</th></tr></thead>
          <tbody>
            {loading ? <LoadingRow cols={4} /> :
             items.length === 0 ? <tr><td colSpan={4}><div className="empty-state">Nothing in transit.</div></td></tr> :
             items.map((item) => (
              <tr key={item.orderId}>
                <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                <td><StatusBadge status={item.orderStatus} /></td>
                <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                <td>
                  {item.orderStatus === 'DISPATCHED_TO_COURIER' ? (
                    <button className="btn btn-primary" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                      disabled={actingId === item.orderId}
                      onClick={() => handleAct(item.orderId, () => api.markInTransit(item.orderId), 'Marked in transit!')}>
                      {actingId === item.orderId ? <span className="btn-spinner" /> : <><Truck size={12} /> In Transit</>}
                    </button>
                  ) : deliveringId === item.orderId ? (
                    <div style={{ display: 'flex', gap: '0.4rem', alignItems: 'center' }}>
                      <input className="input" placeholder="Proof URL (optional)" style={{ maxWidth: 180 }} value={proofUrl} onChange={(e) => setProofUrl(e.target.value)} />
                      <button className="btn btn-success" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                        disabled={actingId === item.orderId}
                        onClick={() => handleAct(item.orderId, () => api.deliverOrder(item.orderId, proofUrl ? { proofOfDeliveryUrl: proofUrl } : {}), 'Delivered!')}>
                        Confirm
                      </button>
                      <button className="btn btn-ghost" style={{ padding: '0.3rem 0.5rem' }} onClick={() => setDeliveringId(null)}>✕</button>
                    </div>
                  ) : (
                    <button className="btn btn-success" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                      onClick={() => { setDeliveringId(item.orderId); setProofUrl(''); }}>
                      <MapPin size={12} /> Delivered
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
