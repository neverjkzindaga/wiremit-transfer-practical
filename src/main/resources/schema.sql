-- PostgreSQL schema for the first version of the transfer service.
-- Keeping this file checked in makes the database structure reviewable and repeatable.

CREATE TABLE IF NOT EXISTS customers (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS recipients (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    full_name VARCHAR(120) NOT NULL,
    mobile_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transfers (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL REFERENCES customers(id),
    recipient_id UUID NOT NULL REFERENCES recipients(id),
    amount NUMERIC(12, 2) NOT NULL CHECK (amount BETWEEN 10 AND 1000),
    fee NUMERIC(12, 2) NOT NULL CHECK (fee >= 0),
    total NUMERIC(12, 2) NOT NULL CHECK (total = amount + fee),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD' CHECK (currency = 'USD'),
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_recipients_customer_id ON recipients(customer_id);
CREATE INDEX IF NOT EXISTS idx_transfers_customer_created ON transfers(customer_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_transfers_status_created ON transfers(status, created_at);
