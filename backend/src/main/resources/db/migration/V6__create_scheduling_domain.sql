-- src/main/resources/db/migration/V6__create_scheduling_domain.sql

CREATE TABLE production_capacity (
    capacity_date DATE PRIMARY KEY,
    capacity_units INTEGER NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_production_capacity_units
        CHECK (capacity_units >= 0)
);

CREATE TABLE production_jobs (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    status VARCHAR(50) NOT NULL,
    priority INTEGER NOT NULL,
    total_units INTEGER NOT NULL,
    estimated_start_date DATE,
    estimated_completion_date DATE,
    actual_started_at TIMESTAMP WITH TIME ZONE,
    actual_completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_production_jobs_order
        FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT chk_production_jobs_status
        CHECK (status IN (
            'QUEUED',
            'IN_PROGRESS',
            'COMPLETED',
            'CANCELLED'
        )),
    CONSTRAINT chk_production_jobs_priority
        CHECK (priority > 0),
    CONSTRAINT chk_production_jobs_total_units
        CHECK (total_units > 0)
);

CREATE INDEX idx_production_jobs_status
    ON production_jobs (status);

CREATE INDEX idx_production_jobs_estimated_completion
    ON production_jobs (estimated_completion_date);

CREATE INDEX idx_production_jobs_priority
    ON production_jobs (priority DESC);