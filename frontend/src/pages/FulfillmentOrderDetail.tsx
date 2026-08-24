import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../lib/api';
import type { FulfillmentOrderResponse } from '../lib/types';
import { StatusBadge } from '../components/shared/StatusBadge';
import { AmountDisplay } from '../components/shared/AmountDisplay';
import { LoadingSpinner } from '../components/shared/LoadingSpinner';
import { ArrowLeft, Package, Truck } from 'lucide-react';

export default function FulfillmentOrderDetail() {
  const { orderId }   = useParams<{ orderId: string }>();
  const navigate      = useNavigate();
  const [order, setOrder]   = useState<FulfillmentOrderResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError]   = useState('');

  useEffect(() => {
    if (!orderId) return;
    api.getFulfillmentOrder(orderId)
      .then(setOrder)
      .catch(() => setError('Order not found or access denied.'))
      .finally(() => setLoading(false));
  }, [orderId]);

  if (loading) return <LoadingSpinner label="Loading fulfillment order…" />;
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
            <StatusBadge status={order.orderStatus} type="order" />
            {order.shipmentStatus && <StatusBadge status={order.shipmentStatus} type="shipment" />}
          </div>
        </div>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem', maxWidth: 800 }}>

        {/* Order Info */}
        <div className="card">
          <p className="card-title">Order Details</p>
          <div className="info-grid">
            <div className="info-item"><span className="info-label">Placed At</span><span className="info-value">{new Date(order.placedAt).toLocaleString()}</span></div>
            <div className="info-item"><span className="info-label">Currency</span><span className="info-value">{order.currency}</span></div>
            <div className="info-item"><span className="info-label">Total Amount</span><span className="info-value"><AmountDisplay amountMinor={order.totalAmountMinor} currency={order.currency} /></span></div>
            <div className="info-item"><span className="info-label">Buyer ID</span><span className="info-value" style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{order.buyerId}</span></div>
          </div>
        </div>

        {/* Shipment Info */}
        {order.shipmentId && (
          <div className="card">
            <p className="card-title"><Truck size={11} style={{ display: 'inline', marginRight: 4 }} />Shipment Details</p>
            <div className="info-grid">
              {order.courier        && <div className="info-item"><span className="info-label">Courier</span><span className="info-value">{order.courier}</span></div>}
              {order.trackingNumber && <div className="info-item"><span className="info-label">Tracking #</span><span className="info-value" style={{ fontFamily: 'monospace' }}>{order.trackingNumber}</span></div>}
              {order.dispatchedAt   && <div className="info-item"><span className="info-label">Dispatched At</span><span className="info-value">{new Date(order.dispatchedAt).toLocaleString()}</span></div>}
              {order.deliveredAt    && <div className="info-item"><span className="info-label">Delivered At</span><span className="info-value">{new Date(order.deliveredAt).toLocaleString()}</span></div>}
            </div>
          </div>
        )}

        {/* Items */}
        <div className="card">
          <p className="card-title">Items</p>
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>SKU</th><th>Product</th>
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
                    <td style={{ textAlign: 'right' }}><AmountDisplay amountMinor={item.unitPriceMinor} currency={item.currency} /></td>
                    <td style={{ textAlign: 'right', fontWeight: 600 }}><AmountDisplay amountMinor={item.lineTotalMinor} currency={item.currency} /></td>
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
