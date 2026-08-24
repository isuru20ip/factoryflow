import type { OrderStatus, ShipmentStatus, ProductionJobStatus } from '../../lib/types';

const ORDER_STATUS_CONFIG: Record<OrderStatus, { label: string; color: string; bg: string }> = {
  ORDER_PLACED:           { label: 'Placed',            color: '#93c5fd', bg: 'rgba(59,130,246,0.15)' },
  CREDIT_PENDING:         { label: 'Credit Pending',    color: '#fdba74', bg: 'rgba(249,115,22,0.15)' },
  QUEUED_IN_PRODUCTION:   { label: 'In Production Queue', color: '#c4b5fd', bg: 'rgba(139,92,246,0.15)' },
  READY_FOR_PICKING:      { label: 'Ready for Picking', color: '#fde047', bg: 'rgba(234,179,8,0.15)' },
  PACKED:                 { label: 'Packed',            color: '#67e8f9', bg: 'rgba(6,182,212,0.15)' },
  DISPATCHED_TO_COURIER:  { label: 'Dispatched',        color: '#a5b4fc', bg: 'rgba(99,102,241,0.15)' },
  IN_TRANSIT:             { label: 'In Transit',        color: '#5eead4', bg: 'rgba(20,184,166,0.15)' },
  DELIVERED:              { label: 'Delivered',         color: '#86efac', bg: 'rgba(34,197,94,0.15)' },
  CANCELLED:              { label: 'Cancelled',         color: '#fca5a5', bg: 'rgba(239,68,68,0.15)' },
};

const SHIPMENT_STATUS_CONFIG: Record<ShipmentStatus, { label: string; color: string; bg: string }> = {
  PENDING:                { label: 'Pending',           color: '#94a3b8', bg: 'rgba(100,116,139,0.15)' },
  DISPATCHED_TO_COURIER:  { label: 'Dispatched',        color: '#a5b4fc', bg: 'rgba(99,102,241,0.15)' },
  IN_TRANSIT:             { label: 'In Transit',        color: '#5eead4', bg: 'rgba(20,184,166,0.15)' },
  DELIVERED:              { label: 'Delivered',         color: '#86efac', bg: 'rgba(34,197,94,0.15)' },
  CANCELLED:              { label: 'Cancelled',         color: '#fca5a5', bg: 'rgba(239,68,68,0.15)' },
};

const JOB_STATUS_CONFIG: Record<ProductionJobStatus, { label: string; color: string; bg: string }> = {
  QUEUED:      { label: 'Queued',      color: '#fde047', bg: 'rgba(234,179,8,0.15)' },
  IN_PROGRESS: { label: 'In Progress', color: '#67e8f9', bg: 'rgba(6,182,212,0.15)' },
  COMPLETED:   { label: 'Completed',   color: '#86efac', bg: 'rgba(34,197,94,0.15)' },
  CANCELLED:   { label: 'Cancelled',   color: '#fca5a5', bg: 'rgba(239,68,68,0.15)' },
};

interface Props {
  status: OrderStatus | ShipmentStatus | ProductionJobStatus;
  type?: 'order' | 'shipment' | 'job';
}

export function StatusBadge({ status, type = 'order' }: Props) {
  const cfg =
    type === 'shipment'
      ? SHIPMENT_STATUS_CONFIG[status as ShipmentStatus]
      : type === 'job'
      ? JOB_STATUS_CONFIG[status as ProductionJobStatus]
      : ORDER_STATUS_CONFIG[status as OrderStatus];

  if (!cfg) return <span className="badge">{status}</span>;

  return (
    <span
      className="badge"
      style={{ color: cfg.color, background: cfg.bg, border: `1px solid ${cfg.color}33` }}
    >
      {cfg.label}
    </span>
  );
}
