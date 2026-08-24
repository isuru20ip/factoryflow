import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../lib/api';
import type { OrderResponse } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { AmountDisplay } from '../components/shared/AmountDisplay';
import { LoadingSpinner } from '../components/shared/LoadingSpinner';
import { ArrowLeft, Package, Calendar, CreditCard } from 'lucide-react';

export default function OrderDetailPage() {
  const { orderId } = useParams<{ orderId: string }>();
  const navigate    = useNavigate();
  const [order, setOrder]   = useState<OrderResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError]   = useState('');

  useEffect(() => {
    if (!orderId) return;
    api.getOrder(orderId)
      .then(setOrder)
      .catch(() => setError('Order not found or access denied.'))
      .finally(() => setLoading(false));
  }, [orderId]);

  if (loading) return <LoadingSpinner label="Loading order…" />;
  if (error || !order) return (
    <div>
      <button className="btn btn-ghost" onClick={() => navigate(-1)}><ArrowLeft size={16} /> Back</button>
      <div className="alert alert-error" style={{ marginTop: '1rem' }}>{error || 'Order not found.'}</div>
    </div>
  );

  return (
    <div>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.5rem' }}>
        <button className="btn btn-ghost" onClick={() => navigate(-1)}><ArrowLeft size={16} /> Back</button>
        <div>
          <h2 style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.25rem' }}>
            <Package size={20} /> {order.orderNumber}
          </h2>
          <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
            <StatusBadge status={order.status} />
            <span className="badge" style={{ color: 'var(--text-2)', background: 'var(--surface-2)' }}>
              {order.orderType === 'FAST_TRACK' ? '⚡ Fast Track' : 'Standard'}
            </span>
          </div>
        </div>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem', maxWidth: 800 }}>

        {/* Order Info */}
        <div className="card">
          <p className="card-title">Order Details</p>
          <div className="info-grid">
            <div className="info-item">
              <span className="info-label"><Calendar size={11} style={{ display: 'inline', marginRight: 4 }} />Placed At</span>
              <span className="info-value">{new Date(order.placedAt).toLocaleString()}</span>
            </div>
            <div className="info-item">
              <span className="info-label"><CreditCard size={11} style={{ display: 'inline', marginRight: 4 }} />Payment Method</span>
              <span className="info-value">{order.paymentMethod.replace('_', ' ')}</span>
            </div>
            <div className="info-item">
              <span className="info-label">Currency</span>
              <span className="info-value">{order.currency}</span>
            </div>
            <div className="info-item">
              <span className="info-label">Base Currency</span>
              <span className="info-value">{order.baseCurrency}</span>
            </div>
          </div>
        </div>

        {/* Items */}
        <div className="card">
          <p className="card-title">Items</p>
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Product</th>
                  <th style={{ textAlign: 'right' }}>Qty</th>
                  <th style={{ textAlign: 'right' }}>Unit Price</th>
                  <th style={{ textAlign: 'right' }}>Line Total</th>
                </tr>
              </thead>
              <tbody>
                {order.items.map((item, i) => (
                  <tr key={i}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem', color: 'var(--text-3)' }}>{item.productSku}</td>
                    <td>{item.productName}</td>
                    <td style={{ textAlign: 'right' }}>{item.quantity.toLocaleString()}</td>
                    <td style={{ textAlign: 'right' }}>
                      <AmountDisplay amountMinor={item.unitPriceMinor} currency={item.currency} />
                    </td>
                    <td style={{ textAlign: 'right', fontWeight: 600 }}>
                      <AmountDisplay amountMinor={item.lineTotalMinor} currency={item.currency} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Pricing Breakdown */}
        <div className="card">
          <p className="card-title">Pricing Breakdown</p>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
            {[
              { label: 'Subtotal', value: order.subtotalAmountMinor },
              { label: 'Fee (Fast Track)', value: order.feeAmountMinor },
              { label: 'Discount', value: -order.discountAmountMinor },
              { label: 'Tax', value: order.taxAmountMinor },
            ].map(({ label, value }) => (
              value !== 0 && (
                <div key={label} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.875rem', color: 'var(--text-2)' }}>
                  <span>{label}</span>
                  <AmountDisplay amountMinor={Math.abs(value)} currency={order.currency} />
                </div>
              )
            ))}
            <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 700, fontSize: '1rem', borderTop: '1px solid var(--border)', paddingTop: '0.6rem', marginTop: '0.25rem' }}>
              <span>Total</span>
              <AmountDisplay amountMinor={order.totalAmountMinor} currency={order.currency} />
            </div>
            {order.baseCurrency !== order.currency && (
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-3)' }}>
                <span>Base Total ({order.baseCurrency})</span>
                <AmountDisplay amountMinor={order.baseTotalAmountMinor} currency={order.baseCurrency} />
              </div>
            )}
          </div>
        </div>

        {/* Lead Time Estimate */}
        {order.leadTimeEstimate && (
          <div className="estimate-card">
            <p className="card-title"><Calendar size={11} style={{ display: 'inline', marginRight: 4 }} />Lead Time Estimate</p>
            <div className="info-grid">
              <div className="info-item"><span className="info-label">Lead Days</span><span className="info-value" style={{ fontWeight: 700, color: 'var(--accent-2)' }}>{order.leadTimeEstimate.leadTimeDays} days</span></div>
              <div className="info-item"><span className="info-label">Est. Start</span><span className="info-value">{order.leadTimeEstimate.estimatedStartDate}</span></div>
              <div className="info-item"><span className="info-label">Est. Completion</span><span className="info-value">{order.leadTimeEstimate.estimatedCompletionDate}</span></div>
              <div className="info-item"><span className="info-label">Total Units</span><span className="info-value">{order.leadTimeEstimate.totalUnits.toLocaleString()}</span></div>
              <div className="info-item"><span className="info-label">Backlog Units</span><span className="info-value">{order.leadTimeEstimate.backlogUnits.toLocaleString()}</span></div>
              <div className="info-item"><span className="info-label">Daily Capacity</span><span className="info-value">{order.leadTimeEstimate.dailyCapacityUnits.toLocaleString()} / day</span></div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
