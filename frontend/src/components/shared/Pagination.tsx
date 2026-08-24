import { ChevronLeft, ChevronRight } from 'lucide-react';

interface Props {
  page: number;          // 0-indexed (Spring Boot convention)
  totalPages: number;
  totalElements: number;
  size: number;
  onPageChange: (page: number) => void;
}

export function Pagination({ page, totalPages, totalElements, size, onPageChange }: Props) {
  if (totalPages <= 1) return null;

  const from = page * size + 1;
  const to = Math.min((page + 1) * size, totalElements);

  return (
    <div className="pagination">
      <span className="pagination-info">
        {from}–{to} of {totalElements}
      </span>
      <div className="pagination-controls">
        <button
          className="btn btn-icon"
          disabled={page === 0}
          onClick={() => onPageChange(page - 1)}
          aria-label="Previous page"
        >
          <ChevronLeft size={16} />
        </button>
        <span className="pagination-page">
          {page + 1} / {totalPages}
        </span>
        <button
          className="btn btn-icon"
          disabled={page >= totalPages - 1}
          onClick={() => onPageChange(page + 1)}
          aria-label="Next page"
        >
          <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
}
