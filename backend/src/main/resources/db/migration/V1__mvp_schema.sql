-- Flyway V1: MVP schema for Identity, Social, Conversation, Messaging

-- user_accounts
CREATE TABLE IF NOT EXISTS user_accounts (
    id varchar(32) PRIMARY KEY,
    primary_email varchar(255) UNIQUE,
    display_name varchar(255),
    avatar_url varchar(1024),
    status varchar(50),
    privacy_settings text,
    created_at timestamptz DEFAULT now()
);

-- authentication_providers (dependent on user_accounts)
CREATE TABLE IF NOT EXISTS authentication_providers (
    id varchar(32) PRIMARY KEY,
    user_account_id varchar(32) NOT NULL,
    provider_type varchar(50) NOT NULL,
    provider_key varchar(255) NOT NULL,
    provider_data text,
    is_primary boolean DEFAULT false,
    linked_at timestamptz DEFAULT now(),
    CONSTRAINT fk_authprov_user FOREIGN KEY(user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_authprov_provider_key ON authentication_providers(provider_type, provider_key);
CREATE INDEX IF NOT EXISTS ix_authprov_user ON authentication_providers(user_account_id);

-- credentials (for LOCAL provider)
CREATE TABLE IF NOT EXISTS credentials (
    id varchar(32) PRIMARY KEY,
    authentication_provider_id varchar(32) NOT NULL,
    password_hash varchar(1024),
    salt varchar(255),
    algorithm varchar(100),
    CONSTRAINT fk_cred_authprov FOREIGN KEY(authentication_provider_id) REFERENCES authentication_providers(id) ON DELETE CASCADE
);

-- user_sessions
CREATE TABLE IF NOT EXISTS user_sessions (
    id varchar(32) PRIMARY KEY,
    user_account_id varchar(32) NOT NULL,
    device_id varchar(255),
    device_info text,
    ip varchar(100),
    created_at timestamptz DEFAULT now(),
    last_seen_at timestamptz,
    revoked_at timestamptz,
    CONSTRAINT fk_session_user FOREIGN KEY(user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_sessions_user ON user_sessions(user_account_id);

-- refresh_tokens
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id varchar(32) PRIMARY KEY,
    session_id varchar(32) NOT NULL,
    refresh_token_hash varchar(1024) NOT NULL,
    salt varchar(255) NOT NULL,
    algorithm varchar(100) NOT NULL,
    expires_at timestamptz,
    created_at timestamptz DEFAULT now(),
    rotated_from_id varchar(32),
    CONSTRAINT fk_refresh_session FOREIGN KEY(session_id) REFERENCES user_sessions(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_refresh_session ON refresh_tokens(session_id);

-- friend_requests
CREATE TABLE IF NOT EXISTS friend_requests (
    id varchar(32) PRIMARY KEY,
    sender_id varchar(32) NOT NULL,
    receiver_id varchar(32) NOT NULL,
    status varchar(50) NOT NULL DEFAULT 'PENDING',
    message text,
    created_at timestamptz DEFAULT now(),
    updated_at timestamptz,
    expires_at timestamptz,
    CONSTRAINT fk_fr_sender FOREIGN KEY(sender_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_fr_receiver FOREIGN KEY(receiver_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_friendreq_sender ON friend_requests(sender_id);
CREATE INDEX IF NOT EXISTS ix_friendreq_receiver ON friend_requests(receiver_id);

-- friendships
CREATE TABLE IF NOT EXISTS friendships (
    id varchar(32) PRIMARY KEY,
    user_a_id varchar(32) NOT NULL,
    user_b_id varchar(32) NOT NULL,
    created_at timestamptz DEFAULT now(),
    CONSTRAINT fk_friend_a FOREIGN KEY(user_a_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_friend_b FOREIGN KEY(user_b_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_friendships_user_a ON friendships(user_a_id);
CREATE INDEX IF NOT EXISTS ix_friendships_user_b ON friendships(user_b_id);

-- conversations
CREATE TABLE IF NOT EXISTS conversations (
    id varchar(32) PRIMARY KEY,
    conversation_type varchar(20) NOT NULL,
    name varchar(255),
    description text,
    avatar_url varchar(500),
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_conversations_created_by_id ON conversations(created_by_id);
CREATE INDEX IF NOT EXISTS idx_conversations_created_at ON conversations(created_at DESC);

-- conversation_participants
CREATE TABLE IF NOT EXISTS conversation_participants (
    id varchar(32) PRIMARY KEY,
    conversation_id varchar(32) NOT NULL,
    user_id varchar(32) NOT NULL,
    role varchar(20) NOT NULL DEFAULT 'MEMBER',
    joined_at timestamptz NOT NULL DEFAULT now(),
    left_at timestamptz,
    CONSTRAINT fk_cp_conv FOREIGN KEY(conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_cp_user FOREIGN KEY(user_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    UNIQUE(conversation_id, user_id)
);
CREATE INDEX IF NOT EXISTS idx_conversation_participants_user_id ON conversation_participants(user_id);
CREATE INDEX IF NOT EXISTS idx_conversation_participants_conversation_id ON conversation_participants(conversation_id);

-- blocks
CREATE TABLE IF NOT EXISTS block_relationships (
    id varchar(32) PRIMARY KEY,
    blocker_id varchar(32) NOT NULL,
    blocked_id varchar(32) NOT NULL,
    reason text,
    created_at timestamptz DEFAULT now(),
    CONSTRAINT fk_br_blocker FOREIGN KEY(blocker_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_br_blocked FOREIGN KEY(blocked_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT ux_block_pair UNIQUE (blocker_id, blocked_id)
);
CREATE INDEX IF NOT EXISTS ix_blocks_blocker ON block_relationships(blocker_id);
CREATE INDEX IF NOT EXISTS ix_blocks_blocked ON block_relationships(blocked_id);

-- mutes
CREATE TABLE IF NOT EXISTS mute_relationships (
    id varchar(32) PRIMARY KEY,
    muter_id varchar(32) NOT NULL,
    muted_id varchar(32) NOT NULL,
    reason text,
    muted_until timestamptz,
    created_at timestamptz DEFAULT now(),
    CONSTRAINT fk_mr_muter FOREIGN KEY(muter_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_mr_muted FOREIGN KEY(muted_id) REFERENCES user_accounts(id) ON DELETE CASCADE,
    CONSTRAINT ux_mute_pair UNIQUE (muter_id, muted_id)
);
CREATE INDEX IF NOT EXISTS ix_mutes_muter ON mute_relationships(muter_id);
CREATE INDEX IF NOT EXISTS ix_mutes_muted ON mute_relationships(muted_id);

-- presence_statuses
CREATE TABLE IF NOT EXISTS presence_statuses (
    id varchar(32) PRIMARY KEY,
    user_id varchar(32) NOT NULL UNIQUE REFERENCES user_accounts(id) ON DELETE CASCADE,
    status varchar(20) NOT NULL DEFAULT 'OFFLINE',
    last_seen_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_presence_statuses_user_id ON presence_statuses(user_id);

-- messages
CREATE TABLE IF NOT EXISTS messages (
    id varchar(32) PRIMARY KEY,
    conversation_id varchar(32) NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    sender_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    content text NOT NULL,
    client_message_id varchar(255) NOT NULL,
    sequence bigint,
    content_type varchar(100),
    status varchar(20) NOT NULL DEFAULT 'SENT',
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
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

-- message delivery status
CREATE TABLE IF NOT EXISTS message_delivery_status (
    id varchar(32) PRIMARY KEY,
    message_id varchar(32) NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    user_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    status varchar(20) NOT NULL DEFAULT 'SENT',
    delivered_at timestamptz,
    read_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(message_id, user_id)
);
CREATE INDEX IF NOT EXISTS idx_message_delivery_status_user_id ON message_delivery_status(user_id, status);
CREATE INDEX IF NOT EXISTS idx_message_delivery_status_message_id ON message_delivery_status(message_id);

-- message_deliveries
CREATE TABLE IF NOT EXISTS message_deliveries (
    id varchar(32) PRIMARY KEY,
    message_id varchar(32) NOT NULL,
    user_account_id varchar(32) NOT NULL,
    delivered_at timestamptz,
    read_at timestamptz,
    CONSTRAINT fk_md_msg FOREIGN KEY(message_id) REFERENCES messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_md_user FOREIGN KEY(user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_msgdel_message ON message_deliveries(message_id);

-- login_history
CREATE TABLE IF NOT EXISTS login_history (
    id varchar(32) PRIMARY KEY,
    user_account_id varchar(32) NOT NULL,
    session_id varchar(32),
    ip varchar(100),
    device_info text,
    created_at timestamptz DEFAULT now(),
    CONSTRAINT fk_lh_user FOREIGN KEY(user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_login_history_user ON login_history(user_account_id);
