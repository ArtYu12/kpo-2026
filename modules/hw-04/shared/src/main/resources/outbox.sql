CREATE TABLE IF NOT EXISTS outbox (
    id UUID PRIMARY KEY,
    routing_key VARCHAR(100) NOT NULL,
    body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS outbox_pending_idx ON outbox (created_at, id);
