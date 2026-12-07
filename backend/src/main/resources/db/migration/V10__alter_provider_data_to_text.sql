-- Flyway V10: ensure authentication_providers.provider_data is text to match JPA
ALTER TABLE authentication_providers
    ALTER COLUMN provider_data TYPE text USING provider_data::text;
