-- Ensure friend_requests.message column exists
ALTER TABLE friend_requests
    ADD COLUMN IF NOT EXISTS message text;
