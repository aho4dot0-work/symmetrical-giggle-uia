-- Flyway migration: create friend_requests table
CREATE TABLE IF NOT EXISTS friend_requests (
    id varchar(64) PRIMARY KEY,
    sender_id varchar(64) NOT NULL,
    receiver_id varchar(64) NOT NULL,
    status varchar(20) NOT NULL,
    message text,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz,
    expires_at timestamptz
);

CREATE INDEX IF NOT EXISTS ix_friendreq_sender ON friend_requests(sender_id);
CREATE INDEX IF NOT EXISTS ix_friendreq_receiver ON friend_requests(receiver_id);
