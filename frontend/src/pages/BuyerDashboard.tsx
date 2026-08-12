import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { ShoppingCart, Package } from 'lucide-react';

export default function BuyerDashboard() {
  const [products, setProducts] = useState<any[]>([]);
  const [orders, setOrders] = useState<any[]>([]);
  const { token } = useAuth();

  useEffect(() => {
    fetch('/api/v1/products', {
      headers: { Authorization: `Bearer ${token}` }
    }).then(r => r.json()).then(setProducts);

    fetch('/api/v1/orders/my', {
      headers: { Authorization: `Bearer ${token}` }
    }).then(r => r.json()).then(data => setOrders(data.content || []));
  }, [token]);

  const placeOrder = async (productId: string) => {
    await fetch('/api/v1/orders', {
      method: 'POST',
      headers: { 
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify({
        orderType: 'STANDARD',
        paymentMethod: 'CREDIT_LINE',
        currency: 'USD',
        items: [{ productId, quantity: 100 }]
      })
    });
    
    // Refresh orders
    const res = await fetch('/api/v1/orders/my', { headers: { Authorization: `Bearer ${token}` } });
    const data = await res.json();
    setOrders(data.content || []);
  };

  return (
    <div>
      <h2 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '2rem' }}>
        <ShoppingCart /> Buyer Dashboard
      </h2>
      
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '2rem' }}>
        <div className="card">
          <h3>Catalog</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '1rem' }}>
            {products.map(p => (
              <div key={p.id} style={{ padding: '1rem', background: '#1f1f1f', borderRadius: '8px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <div>
                  <strong>{p.name}</strong> ({p.sku})
                  <div style={{ fontSize: '0.9rem', color: '#888' }}>{p.description}</div>
                </div>
                <button className="btn" onClick={() => placeOrder(p.id)}>Order 100</button>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <h3>My Orders</h3>
          <table style={{ marginTop: '1rem' }}>
            <thead>
              <tr>
                <th>Order Number</th>
                <th>Status</th>
                <th>Total</th>
              </tr>
            </thead>
            <tbody>
              {orders.map(o => (
                <tr key={o.id}>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <Package size={16} />
                      {o.orderNumber}
                    </div>
                  </td>
                  <td>
                    <span style={{ 
                      padding: '0.25rem 0.5rem', 
                      borderRadius: '4px', 
                      fontSize: '0.8rem',
                      background: o.status === 'CREDIT_PENDING' ? '#854d0e' : '#166534'
                    }}>
                      {o.status}
                    </span>
                  </td>
                  <td>{(o.totalAmountMinor / 100).toFixed(2)} {o.currency}</td>
                </tr>
              ))}
              {orders.length === 0 && (
                <tr><td colSpan={3} style={{ textAlign: 'center', color: '#888' }}>No orders found</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
