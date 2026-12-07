ALTER TABLE messages ADD COLUMN reply_to_id VARCHAR(32) REFERENCES messages(id) ON DELETE SET NULL;
CREATE INDEX idx_messages_reply_to_id ON messages(reply_to_id);
