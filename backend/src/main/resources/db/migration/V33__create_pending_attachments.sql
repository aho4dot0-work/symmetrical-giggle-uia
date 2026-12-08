CREATE TABLE pending_attachments (
    id varchar(32) PRIMARY KEY,
    owner_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    type varchar(20) NOT NULL,
    media_type varchar(100),
    url text NOT NULL UNIQUE,
    file_name varchar(255) NOT NULL,
    file_size bigint NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    expires_at timestamptz NOT NULL
);

CREATE INDEX idx_pending_attachments_owner_id
    ON pending_attachments(owner_id);

CREATE INDEX idx_pending_attachments_expires_at
    ON pending_attachments(expires_at);
