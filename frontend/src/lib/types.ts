// ============================================================
// FactoryFlow — API Type Definitions
// Mirrors every request/response shape from the Spring Boot API
// ============================================================

// ----------------------------------------------------------
// Enums
// ----------------------------------------------------------

export type RoleName =
  | 'BUYER_LOCAL'
  | 'BUYER_OVERSEAS'
  | 'MANAGER'
  | 'OWNER'
  | 'WAREHOUSE'
  | 'DELIVERY';

export type OrderStatus =
  | 'ORDER_PLACED'
  | 'CREDIT_PENDING'
  | 'QUEUED_IN_PRODUCTION'
  | 'READY_FOR_PICKING'
  | 'PACKED'
  | 'DISPATCHED_TO_COURIER'
  | 'IN_TRANSIT'
  | 'DELIVERED'
  | 'CANCELLED';

export type OrderType = 'STANDARD' | 'FAST_TRACK';

export type PaymentMethod = 'STANDARD_CHECKOUT' | 'CREDIT_LINE';

export type ShipmentStatus =
  | 'PENDING'
  | 'DISPATCHED_TO_COURIER'
  | 'IN_TRANSIT'
  | 'DELIVERED'
  | 'CANCELLED';

export type ProductionJobStatus = 'QUEUED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export type RegisterRole = 'BUYER_LOCAL' | 'BUYER_OVERSEAS';

// ----------------------------------------------------------
// Auth
// ----------------------------------------------------------

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  role: RegisterRole;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface UserResponse {
  id: string;
  username: string;
  email: string;
  roles: RoleName[];
  active: boolean;
  createdAt: string;
}

// ----------------------------------------------------------
// Credit
// ----------------------------------------------------------

export type CreditRequestStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface CreditRequestResponse {
  id: string;
  buyerId: string;
  orderId: string | null;
  requestedAmountMinor: number;
  currency: string;
  status: CreditRequestStatus;
  reason: string;
  requestedAt: string;
  decidedAt: string | null;
  decidedBy: string | null;
}

// ----------------------------------------------------------
// Orders
// ----------------------------------------------------------

export interface OrderItemRequest {
  productId: string;
  quantity: number;
}

export interface PlaceOrderRequest {
  currency: string;
  orderType: OrderType;
  paymentMethod: PaymentMethod;
  items: OrderItemRequest[];
}

export interface EstimateOrderRequest {
  orderType: OrderType;
  items: OrderItemRequest[];
}

export interface OrderItemResponse {
  productId: string;
  productSku: string;
  productName: string;
  quantity: number;
  unitPriceMinor: number;
  currency: string;
  lineTotalMinor: number;
}

export interface LeadTimeEstimateResponse {
  totalUnits: number;
  backlogUnits: number;
  dailyCapacityUnits: number;
  priorityMultiplierBasisPoints: number;
  leadTimeDays: number;
  estimatedStartDate: string;   // YYYY-MM-DD
  estimatedCompletionDate: string;
}

export interface OrderResponse {
  id: string;
  orderNumber: string;
  status: OrderStatus;
  orderType: OrderType;
  paymentMethod: PaymentMethod;
  currency: string;
  subtotalAmountMinor: number;
  feeAmountMinor: number;
  discountAmountMinor: number;
  taxAmountMinor: number;
  totalAmountMinor: number;
  baseCurrency: string;
  baseTotalAmountMinor: number;
  placedAt: string;
  items: OrderItemResponse[];
  leadTimeEstimate: LeadTimeEstimateResponse | null;
}

// ----------------------------------------------------------
// Production / Scheduling
// ----------------------------------------------------------

export interface ProductionJobResponse {
  id: string;
  orderId: string;
  status: ProductionJobStatus;
  priority: number;
  totalUnits: number;
  estimatedStartDate: string | null;
  estimatedCompletionDate: string | null;
  actualStartedAt: string | null;
  actualCompletedAt: string | null;
}

// ----------------------------------------------------------
// Fulfillment
// ----------------------------------------------------------

export interface DispatchOrderRequest {
  courier: string;
  trackingNumber: string;
}

export interface DeliverOrderRequest {
  proofOfDeliveryUrl?: string;
}

export interface FulfillmentOrderResponse {
  orderId: string;
  orderNumber: string;
  orderStatus: OrderStatus;
  buyerId: string;
  currency: string;
  totalAmountMinor: number;
  placedAt: string;
  shipmentId: string | null;
  shipmentStatus: ShipmentStatus | null;
  courier: string | null;
  trackingNumber: string | null;
  dispatchedAt: string | null;
  deliveredAt: string | null;
  items: OrderItemResponse[];
}

export interface FulfillmentQueueItem {
  orderId: string;
  orderNumber: string;
  orderStatus: OrderStatus;
  shipmentStatus: ShipmentStatus | null;
  totalUnits: number;
  placedAt: string;
}

// ----------------------------------------------------------
// Pagination
// ----------------------------------------------------------

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;       // current page (0-indexed)
  first: boolean;
  last: boolean;
}

// ----------------------------------------------------------
// Error (RFC 9457 Problem Detail)
// ----------------------------------------------------------

export interface ApiProblem {
  type: string;
  title: string;
  status: number;
  detail: string;
  instance?: string;
  timestamp?: string;
}

// ----------------------------------------------------------
// Catalog
// ----------------------------------------------------------

export interface ProductPriceResponse {
  currency: string;
  unitPriceMinor: number;
}

export interface ProductResponse {
  id: string;
  sku: string;
  name: string;
  description: string;
  active: boolean;
  imageUrl?: string;
  prices: ProductPriceResponse[];
}

export interface ProductCreateRequest {
  sku: string;
  name: string;
  description: string;
  imageUrl?: string;
}

export interface ProductUpdateRequest {
  name: string;
  description: string;
  active: boolean;
  imageUrl?: string;
}

export interface ProductPriceRequest {
  currency: string;
  unitPriceMinor: number;
}

export const SUPPORTED_CURRENCIES = ['USD', 'EUR', 'GBP'];

// ----------------------------------------------------------
// Role & Status constant maps (use these instead of raw strings)
// ----------------------------------------------------------

export const RoleNames = {
  BUYER_LOCAL:    'BUYER_LOCAL',
  BUYER_OVERSEAS: 'BUYER_OVERSEAS',
  MANAGER:        'MANAGER',
  OWNER:          'OWNER',
  WAREHOUSE:      'WAREHOUSE',
  DELIVERY:       'DELIVERY',
} as const satisfies Record<string, RoleName>;

export const OrderStatuses = {
  ORDER_PLACED:          'ORDER_PLACED',
  CREDIT_PENDING:        'CREDIT_PENDING',
  QUEUED_IN_PRODUCTION:  'QUEUED_IN_PRODUCTION',
  READY_FOR_PICKING:     'READY_FOR_PICKING',
  PACKED:                'PACKED',
  DISPATCHED_TO_COURIER: 'DISPATCHED_TO_COURIER',
  IN_TRANSIT:            'IN_TRANSIT',
  DELIVERED:             'DELIVERED',
  CANCELLED:             'CANCELLED',
} as const satisfies Record<string, OrderStatus>;
