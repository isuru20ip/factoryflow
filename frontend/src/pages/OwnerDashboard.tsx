import { useState, useEffect, useCallback } from 'react';
import { getErrorMessage } from '../lib/errorUtils';
import { useToast } from '../context/ToastContext';
import { api } from '../lib/api';
import type { FulfillmentQueueItem } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { LoadingRow } from '../components/shared/LoadingSpinner';
import { BarChart3 } from 'lucide-react';

import { ProductionQueueTable } from '../components/features/owner/ProductionQueueTable';
import { WarehouseQueueTable } from '../components/features/owner/WarehouseQueueTable';
import { DeliveryQueueTable } from '../components/features/owner/DeliveryQueueTable';

export default function OwnerDashboard() {
  const { showToast } = useToast();
  const [data, setData] = useState<Record<string, FulfillmentQueueItem[]>>({});
  const [loading, setLoading] = useState(true);

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const [queued, ready, packed, dispatched, transit, delivered] = await Promise.all([
        api.getFulfillmentQueue('QUEUED_IN_PRODUCTION'),
        api.getFulfillmentQueue('READY_FOR_PICKING'),
        api.getFulfillmentQueue('PACKED'),
        api.getFulfillmentQueue('DISPATCHED_TO_COURIER'),
        api.getFulfillmentQueue('IN_TRANSIT'),
        api.getFulfillmentQueue('DELIVERED'),
      ]);
      setData({ queued, ready, packed, dispatched, transit, delivered });
    } catch {
      showToast('Failed to load dashboard data.', 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => { load(); }, [load]);

  const act = async (action: () => Promise<unknown>, successMsg: string) => {
    try {
      await action();
      showToast(successMsg, 'success');
      load();
    } catch (err) {
      showToast(getErrorMessage(err, 'Action failed.'), 'error');
    }
  };

  const stats = [
    { label: 'In Production', value: (data.queued?.length ?? 0), color: 'var(--accent-2)' },
    { label: 'Ready for Picking', value: (data.ready?.length ?? 0), color: 'var(--yellow)' },
    { label: 'Packed', value: (data.packed?.length ?? 0), color: 'var(--cyan)' },
    { label: 'In Transit', value: (data.transit?.length ?? 0) + (data.dispatched?.length ?? 0), color: 'var(--green)' },
  ];

  return (
    <div>
      <div className="page-header">
        <h2><BarChart3 size={20} /> Owner Dashboard</h2>
        <p>Full visibility and control over all production and fulfillment operations.</p>
      </div>

      <div className="grid-4" style={{ marginBottom: '2rem' }}>
        {stats.map((s) => (
          <div key={s.label} className="stat-card">
            <span className="stat-label">{s.label}</span>
            <span className="stat-value" style={{ color: s.color }}>{loading ? '—' : s.value}</span>
          </div>
        ))}
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
        <ProductionQueueTable 
          items={data.queued ?? []} 
          loading={loading} 
          onAct={act} 
        />

        <WarehouseQueueTable 
          items={[...(data.ready ?? []), ...(data.packed ?? [])]} 
          loading={loading} 
          onAct={act} 
        />

        <DeliveryQueueTable 
          items={[...(data.dispatched ?? []), ...(data.transit ?? [])]} 
          loading={loading} 
          onAct={act} 
        />

        <div className="card">
          <p className="card-title">Recent Deliveries</p>
          <div className="table-wrapper">
            <table>
              <thead><tr><th>Order #</th><th>Status</th><th>Placed</th></tr></thead>
              <tbody>
                {loading ? <LoadingRow cols={3} /> :
                 (data.delivered ?? []).length === 0 ? <tr><td colSpan={3}><div className="empty-state">No deliveries yet.</div></td></tr> :
                 (data.delivered ?? []).slice(0, 10).map((item) => (
                  <tr key={item.orderId}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                    <td><StatusBadge status={item.orderStatus} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
