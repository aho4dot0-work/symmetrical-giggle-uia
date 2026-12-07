ALTER TABLE user_accounts
    ADD COLUMN IF NOT EXISTS email_verified boolean NOT NULL DEFAULT FALSE;
