-- Flyway migration: create blocks and mutes tables for Phase 2 social features

-- block_relationships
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

-- mute_relationships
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
