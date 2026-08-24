import type { ApiProblem } from '../../lib/types';
import { AlertCircle } from 'lucide-react';

interface Props {
  error: ApiProblem | Error | string | null;
}

function getDetail(error: ApiProblem | Error | string | null): string {
  if (!error) return '';
  if (typeof error === 'string') return error;
  if ('detail' in error) return error.detail;
  return error.message || 'An unexpected error occurred.';
}

export function ErrorMessage({ error }: Props) {
  if (!error) return null;
  return (
    <div className="error-box" role="alert">
      <AlertCircle size={16} />
      <span>{getDetail(error)}</span>
    </div>
  );
}
