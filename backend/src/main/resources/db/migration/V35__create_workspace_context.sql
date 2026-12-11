CREATE TABLE workspaces (
    id varchar(32) PRIMARY KEY,
    name varchar(100) NOT NULL,
    description text,
    avatar_url varchar(1000),
    cover_url varchar(1000),
    rules text,
    contact_info varchar(1000),
    chat_wallpaper_url varchar(1000),
    owner_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    conversation_id varchar(32) NOT NULL UNIQUE REFERENCES conversations(id),
    require_member_approval boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE workspace_members (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    status varchar(20) NOT NULL CHECK (status IN ('PENDING', 'ACTIVE', 'SUSPENDED', 'BANNED', 'LEFT')),
    invited_by_id varchar(32) REFERENCES user_accounts(id),
    approved_by_id varchar(32) REFERENCES user_accounts(id),
    joined_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (workspace_id, user_id)
);
CREATE INDEX idx_workspace_members_user_status ON workspace_members(user_id, status);
CREATE INDEX idx_workspace_members_workspace_status ON workspace_members(workspace_id, status);

CREATE TABLE workspace_roles (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    name varchar(50) NOT NULL,
    color varchar(16),
    position integer NOT NULL DEFAULT 0,
    is_system boolean NOT NULL DEFAULT false,
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uq_workspace_role_name ON workspace_roles(workspace_id, lower(name));

CREATE TABLE workspace_role_permissions (
    role_id varchar(32) NOT NULL REFERENCES workspace_roles(id) ON DELETE CASCADE,
    permission varchar(50) NOT NULL,
    PRIMARY KEY (role_id, permission)
);

CREATE TABLE workspace_member_roles (
    workspace_id varchar(32) NOT NULL,
    user_id varchar(32) NOT NULL,
    role_id varchar(32) NOT NULL REFERENCES workspace_roles(id) ON DELETE CASCADE,
    PRIMARY KEY (workspace_id, user_id, role_id),
    FOREIGN KEY (workspace_id, user_id)
        REFERENCES workspace_members(workspace_id, user_id) ON DELETE CASCADE
);
CREATE INDEX idx_workspace_member_roles_role ON workspace_member_roles(role_id);

CREATE TABLE workspace_invite_links (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    token_hash varchar(64) NOT NULL UNIQUE,
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    max_uses integer NOT NULL CHECK (max_uses > 0),
    use_count integer NOT NULL DEFAULT 0 CHECK (use_count >= 0),
    expires_at timestamptz,
    require_approval boolean NOT NULL DEFAULT false,
    revoked_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_invites_workspace ON workspace_invite_links(workspace_id);

CREATE TABLE workspace_bans (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    banned_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    reason varchar(1000),
    expires_at timestamptz,
    revoked_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (workspace_id, user_id)
);
CREATE INDEX idx_workspace_bans_active ON workspace_bans(workspace_id, user_id, expires_at)
    WHERE revoked_at IS NULL;

CREATE TABLE workspace_audit_events (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    actor_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    action varchar(80) NOT NULL,
    target_id varchar(64),
    details text,
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_audit_created ON workspace_audit_events(workspace_id, created_at DESC);
