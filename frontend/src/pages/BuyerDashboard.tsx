import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { api } from '../lib/api';
import type { OrderResponse, ProductResponse } from '../lib/types';
import { ShoppingCart } from 'lucide-react';
import { OrderPlacementForm } from '../components/features/buyer/OrderPlacementForm';
import { BuyerOrdersTable } from '../components/features/buyer/BuyerOrdersTable';

export default function BuyerDashboard() {
  useAuth();
  const { showToast } = useToast();

  // Catalog
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [catalogPage, setCatalogPage] = useState(0);
  const [catalogTotalPages, setCatalogTotalPages] = useState(0);
  const [catalogTotalElements, setCatalogTotalElements] = useState(0);
  const [productsLoading, setProductsLoading] = useState(true);

  // Orders list
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [ordersLoading, setOrdersLoading] = useState(true);

  // ── Load Catalog ──────────────────────────────────────
  const loadProducts = useCallback(async (p: number) => {
    setProductsLoading(true);
    try {
      const data = await api.getProducts(p, 10);
      setProducts(data.content);
      setCatalogTotalPages(data.totalPages);
      setCatalogTotalElements(data.totalElements);
    } catch {
      showToast('Failed to load products.', 'error');
    } finally {
      setProductsLoading(false);
    }
  }, [showToast]);

  useEffect(() => { loadProducts(catalogPage); }, [catalogPage, loadProducts]);

  // ── Load orders ───────────────────────────────────────
  const loadOrders = useCallback(async (p: number) => {
    setOrdersLoading(true);
    try {
      const data = await api.myOrders(p, 8);
      setOrders(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch {
      showToast('Failed to load orders.', 'error');
    } finally {
      setOrdersLoading(false);
    }
  }, [showToast]);

  useEffect(() => { loadOrders(page); }, [page, loadOrders]);

  const handleOrderPlaced = () => {
    loadOrders(0);
    setPage(0);
  };

  return (
    <div>
      <div className="page-header">
        <h2><ShoppingCart size={20} /> Buyer Dashboard</h2>
        <p>Browse products, place orders, and track your history.</p>
      </div>

      <div className="grid-2" style={{ alignItems: 'start' }}>
        <OrderPlacementForm 
          products={products}
          productsLoading={productsLoading}
          catalogPage={catalogPage}
          catalogTotalPages={catalogTotalPages}
          catalogTotalElements={catalogTotalElements}
          setCatalogPage={setCatalogPage}
          onOrderPlaced={handleOrderPlaced}
        />

        <BuyerOrdersTable 
          orders={orders}
          ordersLoading={ordersLoading}
          page={page}
          totalPages={totalPages}
          totalElements={totalElements}
          setPage={setPage}
          loadOrders={loadOrders}
        />
      </div>
    </div>
  );
}
