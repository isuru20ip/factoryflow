import { useState, useEffect, useCallback } from 'react';
import { api } from '../lib/api';
import { useToast } from '../context/ToastContext';
import { ProductResponse } from '../lib/types';
import { Plus } from 'lucide-react';
import { ProductTable } from '../components/features/catalog/ProductTable';
import { ProductForm } from '../components/features/catalog/ProductForm';

export default function CatalogManagement() {
  const { showToast } = useToast();
  
  const [products, setProducts] = useState<ProductResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState<ProductResponse | null>(null);

  const loadProducts = useCallback(async (p: number) => {
    setLoading(true);
    try {
      const data = await api.getAllProducts(p, 10);
      setProducts(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch {
      showToast('Failed to load products.', 'error');
    } finally {
      setLoading(false);
    }
  }, [showToast]);

  useEffect(() => {
    loadProducts(page);
  }, [page, loadProducts]);

  const handleOpenModal = (product?: ProductResponse) => {
    setSelectedProduct(product || null);
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedProduct(null);
  };

  const handleSaved = () => {
    handleCloseModal();
    loadProducts(page);
  };

  return (
    <div>
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h2>Catalog Management</h2>
          <p>Manage your product catalog and pricing.</p>
        </div>
        <button className="btn btn-primary" onClick={() => handleOpenModal()}>
          <Plus size={16} /> New Product
        </button>
      </div>

      <ProductTable
        products={products}
        loading={loading}
        page={page}
        totalPages={totalPages}
        totalElements={totalElements}
        setPage={setPage}
        onEdit={handleOpenModal}
      />

      {isModalOpen && (
        <ProductForm 
          product={selectedProduct}
          onClose={handleCloseModal}
          onSaved={handleSaved}
        />
      )}
    </div>
  );
}
