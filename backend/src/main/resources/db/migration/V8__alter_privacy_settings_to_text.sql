-- Flyway V8: alter privacy settings to text

ALTER TABLE user_accounts
    ALTER COLUMN privacy_settings TYPE text USING privacy_settings::text;
