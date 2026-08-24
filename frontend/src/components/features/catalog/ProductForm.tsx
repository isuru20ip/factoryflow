import { useState, useEffect } from 'react';
import { api } from '../../../lib/api';
import { useToast } from '../../../context/ToastContext';
import { ProductResponse, SUPPORTED_CURRENCIES } from '../../../lib/types';
import { getErrorMessage, isValidUrl } from '../../../lib/errorUtils';
import { XCircle } from 'lucide-react';

interface Props {
  product: ProductResponse | null;
  onClose: () => void;
  onSaved: () => void;
}

export function ProductForm({ product, onClose, onSaved }: Props) {
  const { showToast } = useToast();

  const editingId = product?.id || null;
  
  const [formData, setFormData] = useState({
    sku: '',
    name: '',
    description: '',
    imageUrl: '',
    active: true,
  });

  const [prices, setPrices] = useState<Record<string, number>>({});
  const [uploadingImage, setUploadingImage] = useState(false);

  useEffect(() => {
    if (product) {
      setFormData({
        sku: product.sku,
        name: product.name,
        description: product.description,
        imageUrl: product.imageUrl || '',
        active: product.active,
      });
      const initialPrices: Record<string, number> = {};
      product.prices.forEach((p: any) => initialPrices[p.currency] = p.unitPriceMinor);
      setPrices(initialPrices);
    } else {
      setFormData({ sku: '', name: '', description: '', imageUrl: '', active: true });
      setPrices({});
    }
  }, [product]);

  const handleImageUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    
    setUploadingImage(true);
    try {
      const { url } = await api.uploadFile(file);
      setFormData(prev => ({ ...prev, imageUrl: url }));
      showToast('Image uploaded successfully', 'success');
    } catch {
      showToast('Failed to upload image', 'error');
    } finally {
      setUploadingImage(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (formData.imageUrl && !isValidUrl(formData.imageUrl)) {
      showToast('Image URL must be a valid http/https URL.', 'error');
      return;
    }
    try {
      let savedProduct: ProductResponse;
      if (editingId) {
        savedProduct = await api.updateProduct(editingId, {
          name: formData.name,
          description: formData.description,
          active: formData.active,
          imageUrl: formData.imageUrl
        });
      } else {
        savedProduct = await api.createProduct({
          sku: formData.sku,
          name: formData.name,
          description: formData.description,
          imageUrl: formData.imageUrl
        });
      }

      for (const currency of SUPPORTED_CURRENCIES) {
        if (prices[currency] !== undefined && prices[currency] >= 0) {
          await api.setProductPrice(savedProduct.id, {
            currency,
            unitPriceMinor: prices[currency]
          });
        }
      }

      showToast(editingId ? 'Product updated' : 'Product created', 'success');
      onSaved();
    } catch (err: unknown) {
      showToast(getErrorMessage(err, 'Failed to save product'), 'error');
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={e => e.stopPropagation()} style={{ maxWidth: '600px' }}>
        <div className="modal-header">
          <h3>{editingId ? 'Edit Product' : 'New Product'}</h3>
          <button className="btn btn-icon" onClick={onClose}><XCircle size={18} /></button>
        </div>
        <div className="modal-body">
          <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <div className="field">
              <label className="label">SKU</label>
              <input className="input" required disabled={!!editingId} value={formData.sku} onChange={e => setFormData({...formData, sku: e.target.value})} />
            </div>
            
            <div className="field">
              <label className="label">Name</label>
              <input className="input" required value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} />
            </div>
            
            <div className="field">
              <label className="label">Description</label>
              <textarea className="input" value={formData.description} onChange={e => setFormData({...formData, description: e.target.value})} />
            </div>

            <div className="field">
              <label className="label">Image</label>
              <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                {formData.imageUrl && <img src={formData.imageUrl} alt="Preview" style={{ width: 60, height: 60, objectFit: 'cover', borderRadius: 4 }} />}
                <input type="file" accept="image/*" onChange={handleImageUpload} disabled={uploadingImage} />
                {uploadingImage && <span className="btn-spinner" />}
              </div>
            </div>

            {editingId && (
              <div className="field" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <input type="checkbox" checked={formData.active} onChange={e => setFormData({...formData, active: e.target.checked})} id="active-check" />
                <label htmlFor="active-check">Active (Available for purchase)</label>
              </div>
            )}

            <h4 style={{ marginTop: '1rem', marginBottom: '0.5rem' }}>Pricing</h4>
            <div className="grid-3" style={{ gap: '1rem' }}>
              {SUPPORTED_CURRENCIES.map((currency: string) => (
                <div className="field" key={currency}>
                  <label className="label">{currency} (Minor Units e.g. Cents)</label>
                  <input 
                    className="input" 
                    type="number" 
                    min="0"
                    value={prices[currency] ?? ''} 
                    onChange={e => setPrices({...prices, [currency]: parseInt(e.target.value)})} 
                  />
                </div>
              ))}
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '1rem', marginTop: '1rem' }}>
              <button type="button" className="btn" onClick={onClose}>Cancel</button>
              <button type="submit" className="btn btn-primary" disabled={uploadingImage}>Save</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}
