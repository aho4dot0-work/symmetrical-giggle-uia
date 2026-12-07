-- Flyway migration: create friendships table
CREATE TABLE IF NOT EXISTS friendships (
    id varchar(64) PRIMARY KEY,
    user_a_id varchar(64) NOT NULL,
    user_b_id varchar(64) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_friendship_pair ON friendships(LEAST(user_a_id, user_b_id), GREATEST(user_a_id, user_b_id));
CREATE INDEX IF NOT EXISTS ix_friendship_user_a ON friendships(user_a_id);
CREATE INDEX IF NOT EXISTS ix_friendship_user_b ON friendships(user_b_id);
