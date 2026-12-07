-- Flyway migration: Refactor user email model to explicit ownership
ALTER TABLE user_accounts ADD COLUMN vdspace_email VARCHAR(255);
ALTER TABLE user_accounts ADD COLUMN google_email VARCHAR(255);

-- Data migration: populate vdspace_email from LOCAL authentication provider
UPDATE user_accounts ua
SET vdspace_email = (
    SELECT ap.provider_key
    FROM authentication_providers ap
    WHERE ap.user_account_id = ua.id AND ap.provider_type = 'LOCAL'
    LIMIT 1
);

-- Data migration: populate google_email from primary_email if account has a GOOGLE provider
-- We assume that if a GOOGLE provider exists, the email associated with it was stored in primary_email
-- (or synced there during login/link).
UPDATE user_accounts ua
SET google_email = ua.primary_email
WHERE EXISTS (
    SELECT 1
    FROM authentication_providers ap
    WHERE ap.user_account_id = ua.id AND ap.provider_type = 'GOOGLE'
);

-- Ensure primary_email reflects the VDSpace email if it exists, otherwise Google email.
-- This aligns existing data with the new policy.
UPDATE user_accounts
SET primary_email = COALESCE(vdspace_email, google_email)
WHERE vdspace_email IS NOT NULL OR google_email IS NOT NULL;
