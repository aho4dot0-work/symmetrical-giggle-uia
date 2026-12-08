CREATE TABLE realtime_outbox_events (
    event_id varchar(36) PRIMARY KEY,
    event_type varchar(50) NOT NULL,
    conversation_id varchar(32) NOT NULL,
    payload text NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    available_at timestamptz NOT NULL DEFAULT now(),
    published_at timestamptz,
    attempts integer NOT NULL DEFAULT 0,
    last_error varchar(1000)
);

CREATE INDEX idx_realtime_outbox_pending
    ON realtime_outbox_events (available_at, created_at)
    WHERE published_at IS NULL;
