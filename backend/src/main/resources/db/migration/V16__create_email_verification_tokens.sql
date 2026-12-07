CREATE TABLE IF NOT EXISTS email_verification_tokens (
  id varchar(32) PRIMARY KEY,
  user_account_id varchar(32) NOT NULL,
  token_hash varchar(1024) NOT NULL,
  salt varchar(255) NOT NULL,
  algorithm varchar(100) NOT NULL DEFAULT 'PBKDF2WithHmacSHA256',
  issued_at timestamptz NOT NULL DEFAULT now(),
  expires_at timestamptz NOT NULL,
  verified_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT fk_email_verification_tokens_user_account FOREIGN KEY (user_account_id) REFERENCES user_accounts(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_email_verification_tokens_user_account_id ON email_verification_tokens(user_account_id);
