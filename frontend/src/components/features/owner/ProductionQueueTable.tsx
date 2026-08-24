import { useState } from 'react';
import { api } from '../../../lib/api';
import type { FulfillmentQueueItem } from '../../../lib/types';
import { StatusBadge } from '../../shared/StatusBadge';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { Play, CheckCheck } from 'lucide-react';

interface Props {
  items: FulfillmentQueueItem[];
  loading: boolean;
  onAct: (action: () => Promise<unknown>, successMsg: string) => Promise<void>;
}

export function ProductionQueueTable({ items, loading, onAct }: Props) {
  const [actingId, setActingId] = useState<string | null>(null);

  const handleAct = (id: string, action: () => Promise<unknown>, successMsg: string) => {
    setActingId(id);
    onAct(action, successMsg).finally(() => setActingId(null));
  };

  return (
    <div className="card">
      <p className="card-title"><Play size={11} style={{ display: 'inline', marginRight: 4 }} />Production Queue</p>
      <div className="table-wrapper">
        <table>
          <thead><tr><th>Order #</th><th>Status</th><th>Placed</th><th>Action</th></tr></thead>
          <tbody>
            {loading ? <LoadingRow cols={4} /> :
             items.length === 0 ? <tr><td colSpan={4}><div className="empty-state">Queue is empty.</div></td></tr> :
             items.map((item) => (
              <tr key={item.orderId}>
                <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                <td><StatusBadge status={item.orderStatus} /></td>
                <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                <td style={{ display: 'flex', gap: '0.4rem' }}>
                  <button className="btn btn-success" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                    disabled={actingId === item.orderId}
                    onClick={() => handleAct(item.orderId, () => api.startProductionJob(item.orderId), 'Job started!')}>
                    {actingId === item.orderId ? <span className="btn-spinner" /> : <><Play size={12} /> Start</>}
                  </button>
                  <button className="btn btn-primary" style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                    disabled={actingId === item.orderId}
                    onClick={() => handleAct(item.orderId, () => api.completeProductionJob(item.orderId), 'Job completed!')}>
                    <CheckCheck size={12} /> Complete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
