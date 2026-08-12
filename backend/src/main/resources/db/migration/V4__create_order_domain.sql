-- src/main/resources/db/migration/V4__create_order_domain.sql

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    buyer_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL,
    order_type VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    currency CHAR(3) NOT NULL,
    base_currency CHAR(3) NOT NULL,
    subtotal_amount_minor BIGINT NOT NULL,
    fee_amount_minor BIGINT NOT NULL DEFAULT 0,
    discount_amount_minor BIGINT NOT NULL DEFAULT 0,
    tax_amount_minor BIGINT NOT NULL DEFAULT 0,
    total_amount_minor BIGINT NOT NULL,
    base_total_amount_minor BIGINT NOT NULL,
    placed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_orders_buyer
        FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT chk_orders_status
        CHECK (status IN (
            'ORDER_PLACED',
            'CREDIT_PENDING',
            'QUEUED_IN_PRODUCTION',
            'READY_FOR_PICKING',
            'PACKED',
            'DISPATCHED_TO_COURIER',
            'IN_TRANSIT',
            'DELIVERED',
            'CANCELLED'
        )),
    CONSTRAINT chk_orders_order_type
        CHECK (order_type IN (
            'STANDARD',
            'FAST_TRACK'
        )),
    CONSTRAINT chk_orders_payment_method
        CHECK (payment_method IN (
            'STANDARD_CHECKOUT',
            'CREDIT_LINE'
        )),
    CONSTRAINT chk_orders_subtotal_amount
        CHECK (subtotal_amount_minor >= 0),
    CONSTRAINT chk_orders_fee_amount
        CHECK (fee_amount_minor >= 0),
    CONSTRAINT chk_orders_discount_amount
        CHECK (discount_amount_minor >= 0),
    CONSTRAINT chk_orders_tax_amount
        CHECK (tax_amount_minor >= 0),
    CONSTRAINT chk_orders_total_amount
        CHECK (total_amount_minor >= 0),
    CONSTRAINT chk_orders_base_total_amount
        CHECK (base_total_amount_minor >= 0)
);

CREATE INDEX idx_orders_buyer_id
    ON orders (buyer_id);

CREATE INDEX idx_orders_status
    ON orders (status);

CREATE INDEX idx_orders_order_type
    ON orders (order_type);

CREATE INDEX idx_orders_placed_at
    ON orders (placed_at);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    product_sku VARCHAR(100) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price_minor BIGINT NOT NULL,
    currency CHAR(3) NOT NULL,
    line_total_minor BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT chk_order_items_quantity
        CHECK (quantity > 0),
    CONSTRAINT chk_order_items_unit_price
        CHECK (unit_price_minor >= 0),
    CONSTRAINT chk_order_items_line_total
        CHECK (line_total_minor >= 0)
);

CREATE INDEX idx_order_items_order_id
    ON order_items (order_id);

CREATE INDEX idx_order_items_product_id
    ON order_items (product_id);

CREATE TABLE order_status_history (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    from_status VARCHAR(50),
    to_status VARCHAR(50) NOT NULL,
    changed_by UUID,
    reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_order_status_history_order
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_status_history_changed_by
        FOREIGN KEY (changed_by) REFERENCES users(id)
);

CREATE INDEX idx_order_status_history_order_id
    ON order_status_history (order_id);