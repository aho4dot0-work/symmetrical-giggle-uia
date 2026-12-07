-- Flyway V9: Revert privacy_settings to text (undo jsonb migration V7)
ALTER TABLE user_accounts
    ALTER COLUMN privacy_settings TYPE text USING privacy_settings::text;
