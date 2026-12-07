-- V22: Add contact details to user accounts
ALTER TABLE user_accounts
    ADD COLUMN IF NOT EXISTS phone_number varchar(20),
    ADD COLUMN IF NOT EXISTS location varchar(255);
