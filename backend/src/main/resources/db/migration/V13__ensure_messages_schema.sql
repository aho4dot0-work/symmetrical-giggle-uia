-- Ensure messages and related tables exist (idempotent)
CREATE TABLE IF NOT EXISTS messages (
    id varchar(32) PRIMARY KEY,
    conversation_id varchar(32) NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    sender_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    content text NOT NULL,
    client_message_id varchar(255) NOT NULL,
    status varchar(20) NOT NULL DEFAULT 'SENT',
    created_at timestamptz NOT NULL DEFAULT now(),
    edited_at timestamptz,
    edited_by varchar(32) REFERENCES user_accounts(id),
    deleted_at timestamptz,
    deleted_by varchar(32) REFERENCES user_accounts(id),
    version int DEFAULT 0,
    UNIQUE(sender_id, client_message_id)
);

CREATE INDEX IF NOT EXISTS idx_messages_conversation_id ON messages(conversation_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_messages_sender_id ON messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_deleted_at ON messages(deleted_at);

CREATE TABLE IF NOT EXISTS message_delivery_status (
    id varchar(32) PRIMARY KEY,
    message_id varchar(32) NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    status varchar(20) NOT NULL DEFAULT 'SENT',
    delivered_at timestamptz,
    read_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE(message_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_message_delivery_status_user_id ON message_delivery_status(user_id, status);
CREATE INDEX IF NOT EXISTS idx_message_delivery_status_message_id ON message_delivery_status(message_id);
