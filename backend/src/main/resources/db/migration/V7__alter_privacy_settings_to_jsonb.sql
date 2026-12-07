-- Flyway V7: convert privacy_settings to jsonb for user_accounts

ALTER TABLE user_accounts
    ALTER COLUMN privacy_settings TYPE jsonb USING privacy_settings::jsonb;
