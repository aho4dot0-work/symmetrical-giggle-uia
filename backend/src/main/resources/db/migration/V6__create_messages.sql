CREATE TABLE IF NOT EXISTS messages (
    id VARCHAR(32) PRIMARY KEY,
    conversation_id VARCHAR(32) NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    sender_id VARCHAR(32) NOT NULL REFERENCES user_accounts(id),
    content TEXT NOT NULL,
    client_message_id VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SENT', -- 'SENT', 'DELIVERED', 'READ'
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    edited_at TIMESTAMPTZ,
    edited_by VARCHAR(32) REFERENCES user_accounts(id),
    deleted_at TIMESTAMPTZ,
    deleted_by VARCHAR(32) REFERENCES user_accounts(id),
    version INT DEFAULT 0,
    UNIQUE(sender_id, client_message_id)
);

CREATE INDEX IF NOT EXISTS idx_messages_conversation_id ON messages(conversation_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_messages_sender_id ON messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_deleted_at ON messages(deleted_at);

CREATE TABLE IF NOT EXISTS message_delivery_status (
    id VARCHAR(32) PRIMARY KEY,
    message_id VARCHAR(32) NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id VARCHAR(32) NOT NULL REFERENCES user_accounts(id),
    status VARCHAR(20) NOT NULL DEFAULT 'SENT', -- 'SENT', 'DELIVERED', 'READ'
    delivered_at TIMESTAMPTZ,
    read_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(message_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_message_delivery_status_user_id ON message_delivery_status(user_id, status);
CREATE INDEX IF NOT EXISTS idx_message_delivery_status_message_id ON message_delivery_status(message_id);
