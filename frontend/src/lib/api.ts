// ============================================================
// FactoryFlow — Typed API Client
// - All 16 endpoints as typed functions
// - Auto-attaches Bearer token
// - Silent token refresh on 401, then retries once
// - Redirects to /login on refresh failure
// ============================================================

import type {
  LoginRequest, RegisterRequest, RefreshRequest,
  TokenResponse, UserResponse,
  EstimateOrderRequest, PlaceOrderRequest,
  OrderResponse, LeadTimeEstimateResponse,
  ProductionJobResponse,
  FulfillmentOrderResponse, FulfillmentQueueItem,
  DispatchOrderRequest, DeliverOrderRequest,
  Page, OrderStatus, ApiProblem,
} from './types';

const BASE = '/api/v1';

// ── Token storage helpers ─────────────────────────────────
// Token storage is handled by cookies now.
// We keep a dummy tokenStorage for backwards compatibility, but it does nothing.
export const tokenStorage = {
  getAccess: () => null,
  getRefresh: () => null,
  set: (_access: string, _refresh: string) => {},
  clear: () => {},
};

// Helper to get cookie value by name
function getCookie(name: string): string | null {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop()?.split(';').shift() || null;
  return null;
}

// ── Core fetch wrapper ────────────────────────────────────
let isRefreshing = false;

async function request<T>(
  path: string,
  options: RequestInit = {},
  retry = true,
): Promise<T> {
  const isFormData = options.body instanceof FormData;
  const headers: Record<string, string> = {
    ...(isFormData ? {} : { 'Content-Type': 'application/json' }),
    ...(options.headers as Record<string, string>),
  };
  
  // CSRF handling
  const method = options.method || 'GET';
  if (['POST', 'PUT', 'PATCH', 'DELETE'].includes(method.toUpperCase())) {
    const csrfToken = getCookie('XSRF-TOKEN');
    if (csrfToken) {
      headers['X-XSRF-TOKEN'] = csrfToken;
    }
  }

  const res = await fetch(`${BASE}${path}`, { ...options, headers, credentials: 'include' });

  // ── 401 → try silent refresh then retry once ──────────
  if (res.status === 401 && retry && !isRefreshing) {
    try {
      isRefreshing = true;
      const refreshRes = await fetch(`${BASE}/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
      });

      if (!refreshRes.ok) throw new Error('Refresh failed');
      
      isRefreshing = false;

      // Retry original request
      return request<T>(path, options, false);
    } catch {
      isRefreshing = false;
      window.location.href = '/login?expired=1';
      throw new Error('Session expired');
    }
  }

  // ── Non-OK responses → throw ApiProblem ──────────────
  if (!res.ok) {
    let problem: ApiProblem;
    try {
      problem = await res.json();
    } catch {
      problem = {
        type: 'unknown',
        title: 'Error',
        status: res.status,
        detail: `Request failed with status ${res.status}`,
      };
    }
    throw problem;
  }

  // ── 204 No Content ────────────────────────────────────
  if (res.status === 204) return undefined as T;

  return res.json() as Promise<T>;
}

const get = <T>(path: string) => request<T>(path, { method: 'GET' });
const post = <T>(path: string, body?: unknown) =>
  request<T>(path, { method: 'POST', body: body ? JSON.stringify(body) : undefined });

// ── Exported API ──────────────────────────────────────────
export const api = {
  // Auth
  login: (body: LoginRequest) =>
    post<TokenResponse>('/auth/login', body),

  register: (body: RegisterRequest) =>
    post<TokenResponse>('/auth/register', body),

  refresh: (body?: RefreshRequest) =>
    post<TokenResponse>('/auth/refresh', body),

  logout: () => post<void>('/auth/logout'),

  me: () => get<UserResponse>('/users/me'),

  updateMe: (payload: { email?: string; newPassword?: string; currentPassword: string }) =>
    request<import('./types').UserResponse>('/users/me', {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),

  // Orders
  estimateOrder: (body: EstimateOrderRequest) =>
    post<LeadTimeEstimateResponse>('/orders/estimate', body),

  placeOrder: (body: PlaceOrderRequest) =>
    post<OrderResponse>('/orders', body),

  getOrder: (orderId: string) =>
    get<OrderResponse>(`/orders/${orderId}`),

  myOrders: (page = 0, size = 10) =>
    get<Page<OrderResponse>>(`/orders/my?page=${page}&size=${size}&sort=placedAt,desc`),

  // Production
  startProductionJob: (orderId: string) =>
    post<ProductionJobResponse>(`/production/orders/${orderId}/start`),

  completeProductionJob: (orderId: string) =>
    post<FulfillmentOrderResponse>(`/production/orders/${orderId}/complete`),

  // Fulfillment
  getFulfillmentQueue: (status: OrderStatus) =>
    get<FulfillmentQueueItem[]>(`/fulfillment/orders?status=${status}`),

  getFulfillmentOrder: (orderId: string) =>
    get<FulfillmentOrderResponse>(`/fulfillment/orders/${orderId}`),

  packOrder: (orderId: string) =>
    post<FulfillmentOrderResponse>(`/fulfillment/orders/${orderId}/pack`),

  dispatchOrder: (orderId: string, body: DispatchOrderRequest) =>
    post<FulfillmentOrderResponse>(`/fulfillment/orders/${orderId}/dispatch`, body),

  markInTransit: (orderId: string) =>
    post<FulfillmentOrderResponse>(`/fulfillment/orders/${orderId}/in-transit`),

  deliverOrder: (orderId: string, body: DeliverOrderRequest) =>
    post<FulfillmentOrderResponse>(`/fulfillment/orders/${orderId}/deliver`, body),

  // Catalog
  getProducts: (page = 0, size = 10) =>
    get<Page<import('./types').ProductResponse>>(`/products?page=${page}&size=${size}`),

  getAllProducts: (page = 0, size = 10) =>
    get<Page<import('./types').ProductResponse>>(`/products/all?page=${page}&size=${size}`),

  getProduct: (id: string) =>
    get<import('./types').ProductResponse>(`/products/${id}`),

  createProduct: (body: import('./types').ProductCreateRequest) =>
    post<import('./types').ProductResponse>(`/products`, body),

  updateProduct: (id: string, body: import('./types').ProductUpdateRequest) =>
    request<import('./types').ProductResponse>(`/products/${id}`, { method: 'PUT', body: JSON.stringify(body) }),

  setProductPrice: (id: string, body: import('./types').ProductPriceRequest) =>
    request<import('./types').ProductResponse>(`/products/${id}/prices`, { method: 'PUT', body: JSON.stringify(body) }),

  // File Upload
  uploadFile: (file: File): Promise<{ url: string }> => {
    const formData = new FormData();
    formData.append('file', file);
    // Pass an empty headers object so Content-Type is NOT set manually.
    // The browser will automatically set multipart/form-data with the correct boundary.
    return request<{ url: string }>('/files/upload', {
      method: 'POST',
      body: formData,
      headers: {} as Record<string, string>,
    });
  },

  // Orders — buyer actions
  cancelOrder: (orderId: string) =>
    post<import('./types').OrderResponse>(`/orders/${orderId}/cancel`),

  // Credit Requests
  getCreditRequests: (status: import('./types').CreditRequestStatus = 'PENDING') =>
    get<import('./types').CreditRequestResponse[]>(`/credit-requests?status=${status}`),

  approveCreditRequest: (id: string) =>
    post<import('./types').CreditRequestResponse>(`/credit-requests/${id}/approve`),

  rejectCreditRequest: (id: string) =>
    post<import('./types').CreditRequestResponse>(`/credit-requests/${id}/reject`),
};
