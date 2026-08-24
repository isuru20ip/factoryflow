import { ProductResponse } from '../../../lib/types';
import { Pagination } from '../../shared/Pagination';
import { LoadingRow } from '../../shared/LoadingSpinner';
import { Edit2, CheckCircle2, XCircle, Image as ImageIcon } from 'lucide-react';

interface Props {
  products: ProductResponse[];
  loading: boolean;
  page: number;
  totalPages: number;
  totalElements: number;
  setPage: (p: number) => void;
  onEdit: (product: ProductResponse) => void;
}

export function ProductTable({
  products,
  loading,
  page,
  totalPages,
  totalElements,
  setPage,
  onEdit
}: Props) {
  return (
    <div className="card">
      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>Image</th>
              <th>SKU</th>
              <th>Name</th>
              <th>Status</th>
              <th>Prices</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <LoadingRow cols={6} />
            ) : products.length === 0 ? (
              <tr><td colSpan={6}><div className="empty-state">No products found.</div></td></tr>
            ) : (
              products.map((p) => (
                <tr key={p.id}>
                  <td>
                    {p.imageUrl ? (
                      <img src={p.imageUrl} alt={p.name} style={{ width: 40, height: 40, objectFit: 'cover', borderRadius: 4 }} />
                    ) : (
                      <div style={{ width: 40, height: 40, backgroundColor: 'var(--surface-2)', display: 'flex', alignItems: 'center', justifyContent: 'center', borderRadius: 4 }}>
                        <ImageIcon size={16} color="var(--text-3)" />
                      </div>
                    )}
                  </td>
                  <td style={{ fontFamily: 'monospace' }}>{p.sku}</td>
                  <td style={{ fontWeight: 600 }}>{p.name}</td>
                  <td>
                    {p.active ? (
                      <span style={{ color: 'var(--success)', display: 'flex', alignItems: 'center', gap: 4 }}><CheckCircle2 size={14} /> Active</span>
                    ) : (
                      <span style={{ color: 'var(--text-3)', display: 'flex', alignItems: 'center', gap: 4 }}><XCircle size={14} /> Inactive</span>
                    )}
                  </td>
                  <td>
                    {p.prices.map((price: any) => (
                      <div key={price.currency} style={{ fontSize: '0.8rem' }}>
                        {price.currency} {(price.unitPriceMinor / 100).toFixed(2)}
                      </div>
                    ))}
                  </td>
                  <td>
                    <button className="btn btn-icon" onClick={() => onEdit(p)}>
                      <Edit2 size={14} />
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
      <Pagination page={page} totalPages={totalPages} totalElements={totalElements} size={10} onPageChange={setPage} />
    </div>
  );
}
