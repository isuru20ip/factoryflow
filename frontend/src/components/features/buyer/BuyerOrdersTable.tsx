import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../../../lib/api';
import { useToast } from '../../../context/ToastContext';
import { getErrorMessage } from '../../../lib/errorUtils';
import type { OrderResponse } from '../../../lib/types';
import { StatusBadge } from '../../shared/StatusBadge';
import { AmountDisplay } from '../../shared/AmountDisplay';
import { Pagination } from '../../shared/Pagination';
import { ConfirmModal } from '../../shared/ConfirmModal';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { RefreshCw } from 'lucide-react';

interface Props {
  orders: OrderResponse[];
  ordersLoading: boolean;
  page: number;
  totalPages: number;
  totalElements: number;
  setPage: (p: number) => void;
  loadOrders: (p: number) => void;
}

export function BuyerOrdersTable({
  orders,
  ordersLoading,
  page,
  totalPages,
  totalElements,
  setPage,
  loadOrders
}: Props) {
  const navigate = useNavigate();
  const { showToast } = useToast();
  
  const [cancellingId, setCancellingId] = useState<string | null>(null);
  const [cancelConfirmOrder, setCancelConfirmOrder] = useState<OrderResponse | null>(null);

  const handleCancel = async () => {
    if (!cancelConfirmOrder) return;
    const orderId = cancelConfirmOrder.id;
    setCancelConfirmOrder(null);
    setCancellingId(orderId);
    try {
      await api.cancelOrder(orderId);
      showToast('Order cancelled successfully.', 'success');
      loadOrders(page);
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to cancel order.'), 'error');
    } finally {
      setCancellingId(null);
    }
  };

  return (
    <>
      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <p className="card-title" style={{ marginBottom: 0 }}>My Orders</p>
          <button className="btn btn-icon" onClick={() => loadOrders(page)} title="Refresh">
            <RefreshCw size={14} />
          </button>
        </div>

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Order #</th>
                <th>Status</th>
                <th>Type</th>
                <th>Total</th>
                <th>Placed</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {ordersLoading ? (
                <LoadingRow cols={6} />
              ) : orders.length === 0 ? (
                <tr><td colSpan={6}><div className="empty-state">No orders yet.</div></td></tr>
              ) : (
                orders.map((o) => (
                  <tr key={o.id} className="clickable" onClick={() => navigate(`/buyer/orders/${o.id}`)}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{o.orderNumber}</td>
                    <td><StatusBadge status={o.status} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-2)' }}>{o.orderType === 'FAST_TRACK' ? '⚡ Fast Track' : 'Standard'}</td>
                    <td><AmountDisplay amountMinor={o.totalAmountMinor} currency={o.currency} /></td>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(o.placedAt).toLocaleDateString()}</td>
                    <td onClick={(e) => e.stopPropagation()}>
                      {(o.status === 'ORDER_PLACED' || o.status === 'CREDIT_PENDING') && (
                        <button
                          className="btn btn-danger"
                          style={{ fontSize: '0.75rem', padding: '0.25rem 0.5rem' }}
                          disabled={cancellingId === o.id}
                          onClick={() => setCancelConfirmOrder(o)}
                        >
                          {cancellingId === o.id ? <span className="btn-spinner" /> : 'Cancel'}
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        <Pagination page={page} totalPages={totalPages} totalElements={totalElements} size={8} onPageChange={setPage} />
      </div>

      {cancelConfirmOrder && (
        <ConfirmModal
          isOpen={!!cancelConfirmOrder}
          title="Cancel Order"
          message={`Are you sure you want to cancel order ${cancelConfirmOrder.orderNumber}? This action cannot be undone.`}
          confirmLabel="Cancel Order"
          danger={true}
          onConfirm={handleCancel}
          onCancel={() => setCancelConfirmOrder(null)}
        />
      )}
    </>
  );
}
