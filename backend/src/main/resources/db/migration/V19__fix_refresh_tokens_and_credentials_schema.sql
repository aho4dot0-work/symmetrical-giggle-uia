-- V19: Unify refresh_tokens and credentials schema with entities
DO $$
BEGIN
    -- refresh_tokens table unification
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='token_hash') AND
       NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='refresh_token_hash') THEN
        ALTER TABLE refresh_tokens RENAME COLUMN token_hash TO refresh_token_hash;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='salt') THEN
        ALTER TABLE refresh_tokens ADD COLUMN salt varchar(255);
        UPDATE refresh_tokens SET salt = '' WHERE salt IS NULL;
        ALTER TABLE refresh_tokens ALTER COLUMN salt SET NOT NULL;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='algorithm') THEN
        ALTER TABLE refresh_tokens ADD COLUMN algorithm varchar(100);
        UPDATE refresh_tokens SET algorithm = 'bcrypt' WHERE algorithm IS NULL;
        ALTER TABLE refresh_tokens ALTER COLUMN algorithm SET NOT NULL;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='expires_at') THEN
        ALTER TABLE refresh_tokens ADD COLUMN expires_at timestamptz;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='created_at') THEN
        ALTER TABLE refresh_tokens ADD COLUMN created_at timestamptz DEFAULT now();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='refresh_tokens' AND column_name='rotated_from_id') THEN
        ALTER TABLE refresh_tokens ADD COLUMN rotated_from_id varchar(32);
    END IF;

    -- credentials table unification
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='credentials' AND column_name='provider_id') AND
       NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='credentials' AND column_name='authentication_provider_id') THEN
        ALTER TABLE credentials RENAME COLUMN provider_id TO authentication_provider_id;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='credentials' AND column_name='id') THEN
        ALTER TABLE credentials ADD COLUMN id varchar(32);
        UPDATE credentials SET id = authentication_provider_id WHERE id IS NULL;
        ALTER TABLE credentials ALTER COLUMN id SET NOT NULL;
    END IF;

    -- Ensure columns are nullable/non-nullable as per entity
    ALTER TABLE refresh_tokens ALTER COLUMN refresh_token_hash TYPE varchar(1024);
    ALTER TABLE credentials ALTER COLUMN password_hash TYPE varchar(1024);

END $$;
