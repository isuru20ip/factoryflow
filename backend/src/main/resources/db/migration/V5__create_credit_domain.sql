-- src/main/resources/db/migration/V5__create_credit_domain.sql

CREATE TABLE credit_lines (
    id UUID PRIMARY KEY,
    buyer_id UUID NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL,
    credit_limit_minor BIGINT NOT NULL,
    credit_used_minor BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_credit_lines_buyer
        FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT chk_credit_lines_limit
        CHECK (credit_limit_minor >= 0),
    CONSTRAINT chk_credit_lines_used
        CHECK (credit_used_minor >= 0)
);

CREATE TABLE credit_requests (
    id UUID PRIMARY KEY,
    buyer_id UUID NOT NULL,
    requested_amount_minor BIGINT NOT NULL,
    currency CHAR(3) NOT NULL,
    status VARCHAR(50) NOT NULL,
    reason TEXT,
    requested_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decided_at TIMESTAMP WITH TIME ZONE,
    decided_by UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_credit_requests_buyer
        FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT fk_credit_requests_decided_by
        FOREIGN KEY (decided_by) REFERENCES users(id),
    CONSTRAINT chk_credit_requests_amount
        CHECK (requested_amount_minor > 0),
    CONSTRAINT chk_credit_requests_status
        CHECK (status IN (
            'PENDING',
            'APPROVED',
            'REJECTED'
        ))
);

CREATE INDEX idx_credit_requests_buyer_id
    ON credit_requests (buyer_id);

CREATE INDEX idx_credit_requests_status
    ON credit_requests (status);