CREATE TABLE IF NOT EXISTS message_attachments (
    id varchar(32) PRIMARY KEY,
    message_id varchar(32) NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    type varchar(20) NOT NULL, -- MEDIA, FILE, GIF, STICKER
    media_type varchar(100), -- mime type
    url text NOT NULL,
    thumbnail_url text,
    file_name varchar(255),
    file_size bigint,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_message_attachments_message_id ON message_attachments(message_id);
