import type { ApiProblem } from './types';

/**
 * Extracts a human-readable error message from an unknown thrown value.
 * Handles RFC 9457 ApiProblem objects, standard Error instances, and unknown values.
 *
 * @param err      - The caught error (type unknown)
 * @param fallback - Fallback message when no structured detail is available
 */
export function getErrorMessage(
  err: unknown,
  fallback = 'An unexpected error occurred.',
): string {
  if (err && typeof err === 'object' && 'detail' in err) {
    return (err as ApiProblem).detail;
  }
  if (err instanceof Error) {
    return err.message;
  }
  return fallback;
}

/**
 * Returns true if the given string is a valid absolute URL.
 */
export function isValidUrl(value: string): boolean {
  try {
    const url = new URL(value);
    return url.protocol === 'http:' || url.protocol === 'https:';
  } catch {
    return false;
  }
}
