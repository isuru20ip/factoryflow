import { useState, useEffect, useCallback } from 'react';
import { useToast } from '../context/ToastContext';
import { api } from '../lib/api';
import type { FulfillmentQueueItem, CreditRequestResponse } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { LoadingRow } from '../components/shared/LoadingSpinner';
import { ConfirmModal } from '../components/shared/ConfirmModal';
import { AmountDisplay } from '../components/shared/AmountDisplay';
import { getErrorMessage } from '../lib/errorUtils';
import { Settings, Play, CheckCheck, Check, X } from 'lucide-react';

type Tab = 'production' | 'credit';

export default function ManagerDashboard() {
  const { showToast } = useToast();
  const [tab, setTab] = useState<Tab>('production');

  // ── Production tab ──────────────────────────────────────
  const [queued, setQueued]         = useState<FulfillmentQueueItem[]>([]);
  const [inProgress, setInProgress] = useState<FulfillmentQueueItem[]>([]);
  const [loadingProd, setLoadingProd] = useState(true);
  const [actingId, setActingId]     = useState<string | null>(null);

  const loadProduction = useCallback(async () => {
    setLoadingProd(true);
    try {
      const [q, ip] = await Promise.all([
        api.getFulfillmentQueue('QUEUED_IN_PRODUCTION'),
        api.getFulfillmentQueue('READY_FOR_PICKING'),
      ]);
      setQueued(q);
      setInProgress(ip);
    } catch {
      showToast('Failed to load production queue.', 'error');
    } finally {
      setLoadingProd(false);
    }
  }, [showToast]);

  useEffect(() => { if (tab === 'production') loadProduction(); }, [tab, loadProduction]);

  const handleStart = async (orderId: string) => {
    setActingId(orderId);
    try {
      await api.startProductionJob(orderId);
      showToast('Production job started!', 'success');
      loadProduction();
    } catch (err) {
      showToast(getErrorMessage(err, 'Action failed.'), 'error');
    } finally {
      setActingId(null);
    }
  };

  const handleComplete = async (orderId: string) => {
    setActingId(orderId);
    try {
      await api.completeProductionJob(orderId);
      showToast('Production job completed! Order is now ready for picking.', 'success');
      loadProduction();
    } catch (err) {
      showToast(getErrorMessage(err, 'Action failed.'), 'error');
    } finally {
      setActingId(null);
    }
  };

  // ── Credit tab ──────────────────────────────────────────
  const [creditRequests, setCreditRequests] = useState<CreditRequestResponse[]>([]);
  const [loadingCredit, setLoadingCredit]   = useState(false);
  const [confirmAction, setConfirmAction] = useState<{
    type: 'approve' | 'reject';
    id: string;
    amount: number;
    currency: string;
  } | null>(null);

  const loadCreditRequests = useCallback(async () => {
    setLoadingCredit(true);
    try {
      const data = await api.getCreditRequests('PENDING');
      setCreditRequests(data);
    } catch (err) {
      showToast(getErrorMessage(err, 'Failed to load credit requests.'), 'error');
    } finally {
      setLoadingCredit(false);
    }
  }, [showToast]);

  useEffect(() => { if (tab === 'credit') loadCreditRequests(); }, [tab, loadCreditRequests]);

  const handleCreditAction = async () => {
    if (!confirmAction) return;
    const { type, id } = confirmAction;
    setConfirmAction(null);
    try {
      if (type === 'approve') {
        await api.approveCreditRequest(id);
        showToast('Credit request approved. Production scheduled.', 'success');
      } else {
        await api.rejectCreditRequest(id);
        showToast('Credit request rejected. Order cancelled.', 'success');
      }
      loadCreditRequests();
    } catch (err) {
      showToast(getErrorMessage(err, 'Action failed.'), 'error');
    }
  };

  return (
    <div>
      <div className="page-header">
        <h2><Settings size={20} /> Manager Dashboard</h2>
        <p>Manage production jobs and credit approvals.</p>
      </div>

      <div className="tabs">
        <button className={`tab ${tab === 'production' ? 'active' : ''}`} onClick={() => setTab('production')}>
          Production Queue
        </button>
        <button className={`tab ${tab === 'credit' ? 'active' : ''}`} onClick={() => setTab('credit')}>
          Credit Approvals
          {creditRequests.length > 0 && (
            <span className="badge" style={{ marginLeft: 6, background: 'var(--red)', color: '#fff', fontSize: '0.7rem', padding: '1px 6px' }}>
              {creditRequests.length}
            </span>
          )}
        </button>
      </div>

      {/* ── Production Tab ── */}
      {tab === 'production' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>

          <div className="card">
            <p className="card-title">Queued in Production ({queued.length})</p>
            <div className="table-wrapper">
              <table>
                <thead><tr><th>Order #</th><th>Status</th><th>Units</th><th>Placed</th><th>Action</th></tr></thead>
                <tbody>
                  {loadingProd ? <LoadingRow cols={5} /> :
                   queued.length === 0 ? (
                    <tr><td colSpan={5}><div className="empty-state">No orders queued in production.</div></td></tr>
                  ) : queued.map((item) => (
                    <tr key={item.orderId}>
                      <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                      <td><StatusBadge status={item.orderStatus} /></td>
                      <td>{item.totalUnits?.toLocaleString() ?? '—'}</td>
                      <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                      <td>
                        <button
                          className="btn btn-success"
                          style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                          disabled={actingId === item.orderId}
                          onClick={() => handleStart(item.orderId)}
                        >
                          {actingId === item.orderId ? <span className="btn-spinner" /> : <><Play size={13} /> Start</>}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          <div className="card">
            <p className="card-title">Recently Completed → Ready for Picking ({inProgress.length})</p>
            <div className="table-wrapper">
              <table>
                <thead><tr><th>Order #</th><th>Status</th><th>Units</th><th>Placed</th><th>Action</th></tr></thead>
                <tbody>
                  {loadingProd ? <LoadingRow cols={5} /> :
                   inProgress.length === 0 ? (
                    <tr><td colSpan={5}><div className="empty-state">No orders ready for picking.</div></td></tr>
                  ) : inProgress.map((item) => (
                    <tr key={item.orderId}>
                      <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{item.orderNumber}</td>
                      <td><StatusBadge status={item.orderStatus} /></td>
                      <td>{item.totalUnits?.toLocaleString() ?? '—'}</td>
                      <td style={{ fontSize: '0.78rem', color: 'var(--text-3)' }}>{new Date(item.placedAt).toLocaleDateString()}</td>
                      <td>
                        <button
                          className="btn btn-primary"
                          style={{ fontSize: '0.8rem', padding: '0.35rem 0.75rem' }}
                          disabled={actingId === item.orderId}
                          onClick={() => handleComplete(item.orderId)}
                        >
                          {actingId === item.orderId ? <span className="btn-spinner" /> : <><CheckCheck size={13} /> Complete</>}
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* ── Credit Tab ── */}
      {tab === 'credit' && (
        <div className="card">
          <p className="card-title">Pending Credit Requests</p>
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Requested</th>
                  <th>Buyer ID</th>
                  <th>Linked Order</th>
                  <th>Amount</th>
                  <th>Reason</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {loadingCredit ? <LoadingRow cols={6} /> :
                 creditRequests.length === 0 ? (
                  <tr><td colSpan={6}><div className="empty-state">No pending credit requests.</div></td></tr>
                ) : creditRequests.map((cr) => (
                  <tr key={cr.id}>
                    <td style={{ fontSize: '0.78rem', color: 'var(--text-3)', whiteSpace: 'nowrap' }}>
                      {new Date(cr.requestedAt).toLocaleString()}
                    </td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.78rem' }}>
                      {cr.buyerId.slice(0, 8)}…
                    </td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.78rem' }}>
                      {cr.orderId ? cr.orderId.slice(0, 8) + '…' : '— (standalone)'}
                    </td>
                    <td>
                      <AmountDisplay amountMinor={cr.requestedAmountMinor} currency={cr.currency} />
                    </td>
                    <td style={{ maxWidth: 200, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                      {cr.reason}
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: '0.5rem' }}>
                        <button
                          className="btn btn-success"
                          style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                          onClick={() => setConfirmAction({ type: 'approve', id: cr.id, amount: cr.requestedAmountMinor, currency: cr.currency })}
                        >
                          <Check size={12} /> Approve
                        </button>
                        <button
                          className="btn btn-danger"
                          style={{ fontSize: '0.78rem', padding: '0.3rem 0.6rem' }}
                          onClick={() => setConfirmAction({ type: 'reject', id: cr.id, amount: cr.requestedAmountMinor, currency: cr.currency })}
                        >
                          <X size={12} /> Reject
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* ── Confirm Modal ── */}
      <ConfirmModal
        isOpen={!!confirmAction}
        title={confirmAction?.type === 'approve' ? 'Approve Credit Request' : 'Reject Credit Request'}
        message={
          confirmAction?.type === 'approve'
            ? `Approve credit of ${(confirmAction.amount / 100).toFixed(2)} ${confirmAction.currency}? The linked order will be queued for production.`
            : `Reject this credit request? The linked order will be cancelled and inventory released.`
        }
        confirmLabel={confirmAction?.type === 'approve' ? 'Approve' : 'Reject'}
        danger={confirmAction?.type === 'reject'}
        onConfirm={handleCreditAction}
        onCancel={() => setConfirmAction(null)}
      />
    </div>
  );
}
