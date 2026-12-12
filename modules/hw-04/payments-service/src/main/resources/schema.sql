CREATE TABLE IF NOT EXISTS accounts (
    user_id VARCHAR(100) PRIMARY KEY,
    balance NUMERIC NOT NULL DEFAULT 0.00 CHECK (balance >= 0)
);

CREATE TABLE IF NOT EXISTS payment_inbox (
    order_id UUID PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    processed BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS inbox_pending_idx
ON payment_inbox (received_at, order_id) WHERE processed = FALSE;
