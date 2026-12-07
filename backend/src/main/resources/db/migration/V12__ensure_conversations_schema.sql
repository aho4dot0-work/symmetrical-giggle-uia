-- Ensure conversations and conversation_participants tables exist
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
