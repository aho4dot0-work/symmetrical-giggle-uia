ALTER TABLE password_reset_tokens ADD COLUMN IF NOT EXISTS verified_at timestamptz;
