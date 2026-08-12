-- src/main/resources/db/migration/V8__add_credit_request_order_link.sql

ALTER TABLE credit_requests
    ADD COLUMN order_id UUID;

ALTER TABLE credit_requests
    ADD CONSTRAINT fk_credit_requests_order
        FOREIGN KEY (order_id) REFERENCES orders(id);

CREATE INDEX idx_credit_requests_order_id
    ON credit_requests (order_id);
