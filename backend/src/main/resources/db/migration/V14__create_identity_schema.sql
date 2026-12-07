-- Flyway migration: create identity schema (users, providers, credentials, sessions, tokens)
CREATE TABLE IF NOT EXISTS user_accounts (
  id varchar(32) PRIMARY KEY,
  primary_email varchar(320) NOT NULL UNIQUE,
  display_name varchar(256),
  avatar_url text,
  status varchar(20) NOT NULL DEFAULT 'ACTIVE',
  privacy_settings jsonb,
  created_at timestamptz DEFAULT now(),
  updated_at timestamptz DEFAULT now()
);

CREATE TABLE IF NOT EXISTS authentication_providers (
  id varchar(32) PRIMARY KEY,
  user_account_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  provider_type varchar(32) NOT NULL,
  provider_key varchar(255) NOT NULL,
  provider_data jsonb,
  is_primary boolean DEFAULT false,
  linked_at timestamptz DEFAULT now(),
  UNIQUE(provider_type, provider_key)
);

CREATE TABLE IF NOT EXISTS credentials (
  provider_id varchar(32) PRIMARY KEY REFERENCES authentication_providers(id) ON DELETE CASCADE,
  password_hash varchar(255) NOT NULL,
  algorithm varchar(64) NOT NULL,
  salt varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_sessions (
  id varchar(32) PRIMARY KEY,
  user_account_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  device_id varchar(128),
  device_info varchar(512),
  ip varchar(64),
  created_at timestamptz DEFAULT now(),
  last_seen_at timestamptz,
  revoked_at timestamptz,
  revoked_reason varchar(255)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
  id varchar(64) PRIMARY KEY,
  session_id varchar(32) NOT NULL REFERENCES user_sessions(id) ON DELETE CASCADE,
  token_hash varchar(255) NOT NULL,
  issued_at timestamptz DEFAULT now(),
  revoked_at timestamptz
);

CREATE TABLE IF NOT EXISTS login_history (
  id varchar(32) PRIMARY KEY,
  user_account_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
  event_type varchar(32) NOT NULL,
  device_info varchar(512),
  ip varchar(64),
  created_at timestamptz DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_user_sessions_user_account ON user_sessions(user_account_id);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_session ON refresh_tokens(session_id);
CREATE INDEX IF NOT EXISTS idx_auth_providers_user ON authentication_providers(user_account_id);
