import { useState, useEffect } from 'react';
import { api } from '../../../lib/api';
import { useToast } from '../../../context/ToastContext';
import { getErrorMessage } from '../../../lib/errorUtils';
import { SUPPORTED_CURRENCIES } from '../../../lib/types';
import type { OrderType, PaymentMethod, LeadTimeEstimateResponse, ProductResponse } from '../../../lib/types';
import { Pagination } from '../../shared/Pagination';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { Zap, CreditCard, Calendar, Package, Image as ImageIcon } from 'lucide-react';

interface CartItem { productId: string; quantity: number }
interface FormState {
  currency: string;
  orderType: OrderType;
  paymentMethod: PaymentMethod;
  items: CartItem[];
}

interface Props {
  products: ProductResponse[];
  productsLoading: boolean;
  catalogPage: number;
  catalogTotalPages: number;
  catalogTotalElements: number;
  setCatalogPage: (p: number) => void;
  onOrderPlaced: () => void;
}

export function OrderPlacementForm({
  products,
  productsLoading,
  catalogPage,
  catalogTotalPages,
  catalogTotalElements,
  setCatalogPage,
  onOrderPlaced
}: Props) {
  const { showToast } = useToast();

  const [form, setForm] = useState<FormState>({
    currency: 'USD',
    orderType: 'STANDARD',
    paymentMethod: 'STANDARD_CHECKOUT',
    items: [],
  });
  const [estimate, setEstimate] = useState<LeadTimeEstimateResponse | null>(null);
  const [estimating, setEstimating] = useState(false);
  const [placing, setPlacing] = useState(false);
  const [formError, setFormError] = useState('');

  // Sync products into form items if they don't exist
  useEffect(() => {
    setForm(prev => {
      const newItems = [...prev.items];
      let changed = false;
      products.forEach(prod => {
        if (!newItems.find(i => i.productId === prod.id)) {
          newItems.push({ productId: prod.id, quantity: 0 });
          changed = true;
        }
      });
      return changed ? { ...prev, items: newItems } : prev;
    });
  }, [products]);

  const activeItems = form.items.filter((i) => i.quantity > 0);

  useEffect(() => {
    if (activeItems.length === 0) { setEstimate(null); return; }
    setEstimating(true);
    api.estimateOrder({ orderType: form.orderType, items: activeItems })
      .then(setEstimate)
      .catch(() => setEstimate(null))
      .finally(() => setEstimating(false));
  }, [form.orderType, JSON.stringify(activeItems)]);

  const handlePlace = async (e: React.FormEvent) => {
    e.preventDefault();
    if (activeItems.length === 0) { setFormError('Add at least one product with quantity > 0.'); return; }
    setFormError('');
    setPlacing(true);
    try {
      await api.placeOrder({ currency: form.currency, orderType: form.orderType, paymentMethod: form.paymentMethod, items: activeItems });
      showToast('Order placed successfully!', 'success');
      
      setForm(prev => ({
        ...prev,
        items: prev.items.map(i => ({ ...i, quantity: 0 }))
      }));
      setEstimate(null);
      onOrderPlaced();
    } catch (err) {
      setFormError(getErrorMessage(err, 'Failed to place order.'));
    } finally {
      setPlacing(false);
    }
  };

  const setQty = (productId: string, qty: number) => {
    setForm((f) => ({ ...f, items: f.items.map((i) => i.productId === productId ? { ...i, quantity: Math.max(0, qty) } : i) }));
  };

  return (
    <div className="card">
      <p className="card-title">Place New Order</p>
      <form onSubmit={handlePlace} style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
        {/* Products */}
        {productsLoading ? <LoadingRow cols={1} /> : products.map((product) => {
          const item = form.items.find((i) => i.productId === product.id) || { quantity: 0 };
          const price = product.prices.find((p: any) => p.currency === form.currency);
          return (
            <div key={product.id} style={{ background: 'var(--surface-2)', borderRadius: 'var(--radius-sm)', padding: '0.875rem', border: '1px solid var(--border)' }}>
              <div style={{ display: 'flex', gap: '1rem', alignItems: 'flex-start', marginBottom: '0.5rem' }}>
                
                {product.imageUrl ? (
                  <img src={product.imageUrl} alt={product.name} style={{ width: 48, height: 48, objectFit: 'cover', borderRadius: 4 }} />
                ) : (
                  <div style={{ width: 48, height: 48, backgroundColor: 'var(--background)', display: 'flex', alignItems: 'center', justifyContent: 'center', borderRadius: 4, flexShrink: 0 }}>
                    <ImageIcon size={20} color="var(--text-3)" />
                  </div>
                )}

                <div style={{ flexGrow: 1 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                    <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{product.name}</div>
                    {price ? (
                      <span style={{ fontSize: '0.8rem', color: 'var(--accent-2)', fontWeight: 600 }}>
                        {form.currency} {(price.unitPriceMinor / 100).toFixed(2)} /unit
                      </span>
                    ) : (
                      <span style={{ fontSize: '0.8rem', color: 'var(--text-3)' }}>Not available in {form.currency}</span>
                    )}
                  </div>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-3)' }}>{product.sku} · {product.description}</div>
                </div>
              </div>
              
              {price && (
                <div className="field">
                  <label className="label">Quantity</label>
                  <input className="input" type="number" min={0} value={item.quantity || ''} placeholder="0"
                    onChange={(e) => setQty(product.id, parseInt(e.target.value) || 0)} />
                </div>
              )}
            </div>
          );
        })}
        
        {products.length > 0 && (
          <Pagination page={catalogPage} totalPages={catalogTotalPages} totalElements={catalogTotalElements} size={10} onPageChange={setCatalogPage} />
        )}

        {/* Options row */}
        <div className="grid-3" style={{ gap: '0.75rem' }}>
          <div className="field">
            <label className="label">Currency</label>
            <select className="select" value={form.currency} onChange={(e) => setForm((f) => ({ ...f, currency: e.target.value }))}>
              {SUPPORTED_CURRENCIES.map((c: string) => <option key={c}>{c}</option>)}
            </select>
          </div>
          <div className="field">
            <label className="label">Order Type</label>
            <select className="select" value={form.orderType} onChange={(e) => setForm((f) => ({ ...f, orderType: e.target.value as OrderType }))}>
              <option value="STANDARD">Standard</option>
              <option value="FAST_TRACK">Fast Track (+5% fee)</option>
            </select>
          </div>
          <div className="field">
            <label className="label">Payment</label>
            <select className="select" value={form.paymentMethod} onChange={(e) => setForm((f) => ({ ...f, paymentMethod: e.target.value as PaymentMethod }))}>
              <option value="STANDARD_CHECKOUT">Checkout</option>
              <option value="CREDIT_LINE">Credit Line</option>
            </select>
          </div>
        </div>

        {/* Estimate */}
        {estimating && <div style={{ fontSize: '0.8rem', color: 'var(--text-3)' }}>Calculating lead time…</div>}
        {estimate && !estimating && (
          <div className="estimate-card">
            <p className="card-title"><Calendar size={11} style={{ display: 'inline', marginRight: 4 }} />Lead Time Estimate</p>
            <div className="grid-2" style={{ gap: '0.75rem' }}>
              <div className="info-item">
                <span className="info-label">Lead Time</span>
                <span className="info-value" style={{ fontSize: '1.5rem', fontWeight: 700, color: 'var(--accent-2)' }}>{estimate.leadTimeDays}d</span>
              </div>
              <div className="info-item">
                <span className="info-label">Est. Completion</span>
                <span className="info-value">{estimate.estimatedCompletionDate}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Total Units</span>
                <span className="info-value">{estimate.totalUnits.toLocaleString()}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Daily Capacity</span>
                <span className="info-value">{estimate.dailyCapacityUnits.toLocaleString()} / day</span>
              </div>
            </div>
          </div>
        )}

        {formError && <div className="alert alert-error">{formError}</div>}
        {form.orderType === 'FAST_TRACK' && (
          <div className="alert alert-info" style={{ fontSize: '0.8rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <Zap size={14} /> Fast Track orders have double production priority and a 5% fee.
          </div>
        )}
        {form.paymentMethod === 'CREDIT_LINE' && (
          <div className="alert alert-info" style={{ fontSize: '0.8rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <CreditCard size={14} /> Insufficient credit will put this order in CREDIT_PENDING status for manager approval.
          </div>
        )}

        <button type="submit" className="btn btn-primary btn-full" disabled={placing || activeItems.length === 0}>
          {placing ? <span className="btn-spinner" /> : <><Package size={16} /> Place Order</>}
        </button>
      </form>
    </div>
  );
}
