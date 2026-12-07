-- V21: Add fields for user profile matching the UI mockup
ALTER TABLE user_accounts
    ADD COLUMN IF NOT EXISTS username varchar(50) UNIQUE,
    ADD COLUMN IF NOT EXISTS professional_status varchar(255),
    ADD COLUMN IF NOT EXISTS public_profile boolean DEFAULT true,
    ADD COLUMN IF NOT EXISTS projects_count int DEFAULT 0,
    ADD COLUMN IF NOT EXISTS connections_count int DEFAULT 0;
