-- src/main/resources/db/migration/V7__create_fulfillment_domain.sql

CREATE TABLE shipments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL,
    courier VARCHAR(100),
    tracking_number VARCHAR(100),
    dispatched_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    proof_of_delivery_url TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_shipments_order
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT chk_shipments_status
        CHECK (status IN (
            'PENDING',
            'DISPATCHED_TO_COURIER',
            'IN_TRANSIT',
            'DELIVERED',
            'CANCELLED'
        ))
);

CREATE INDEX idx_shipments_status
    ON shipments (status);
