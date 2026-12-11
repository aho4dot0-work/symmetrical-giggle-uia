CREATE TABLE workspace_media_assets (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    media_kind varchar(30) NOT NULL CHECK (media_kind IN ('AVATAR', 'COVER', 'CHAT_WALLPAPER', 'STICKER')),
    display_name varchar(200),
    storage_key varchar(80) NOT NULL UNIQUE,
    media_type varchar(100) NOT NULL,
    file_size bigint NOT NULL CHECK (file_size > 0),
    uploaded_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_media_workspace ON workspace_media_assets(workspace_id, media_kind);

CREATE TABLE workspace_stickers (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    name varchar(100) NOT NULL,
    asset_id varchar(32) NOT NULL UNIQUE REFERENCES workspace_media_assets(id) ON DELETE CASCADE,
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    archived_at timestamptz,
    UNIQUE (workspace_id, name)
);

CREATE TABLE workspace_tasks (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    title varchar(200) NOT NULL,
    description text,
    status varchar(20) NOT NULL DEFAULT 'OPEN'
        CHECK (status IN ('OPEN', 'IN_PROGRESS', 'BLOCKED', 'COMPLETED', 'CANCELLED')),
    priority varchar(20) NOT NULL DEFAULT 'NORMAL'
        CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    starts_at timestamptz,
    due_at timestamptz,
    work_minutes integer CHECK (work_minutes IS NULL OR work_minutes >= 0),
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    completed_at timestamptz
);
CREATE INDEX idx_workspace_tasks_workspace_due ON workspace_tasks(workspace_id, due_at);

CREATE TABLE workspace_task_assignees (
    id varchar(32) PRIMARY KEY,
    task_id varchar(32) NOT NULL REFERENCES workspace_tasks(id) ON DELETE CASCADE,
    assignee_type varchar(20) NOT NULL CHECK (assignee_type IN ('USER', 'ROLE', 'ALL_MEMBERS')),
    assignee_id varchar(32),
    CHECK ((assignee_type = 'ALL_MEMBERS' AND assignee_id IS NULL)
        OR (assignee_type IN ('USER', 'ROLE') AND assignee_id IS NOT NULL))
);
CREATE UNIQUE INDEX uq_workspace_task_assignee
    ON workspace_task_assignees(task_id, assignee_type, assignee_id)
    WHERE assignee_id IS NOT NULL;
CREATE UNIQUE INDEX uq_workspace_task_all_members
    ON workspace_task_assignees(task_id)
    WHERE assignee_type = 'ALL_MEMBERS';

CREATE TABLE workspace_task_checklist_items (
    id varchar(32) PRIMARY KEY,
    task_id varchar(32) NOT NULL REFERENCES workspace_tasks(id) ON DELETE CASCADE,
    title varchar(300) NOT NULL,
    position integer NOT NULL DEFAULT 0,
    completed boolean NOT NULL DEFAULT false,
    completed_by_id varchar(32) REFERENCES user_accounts(id),
    completed_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_task_checklist_position ON workspace_task_checklist_items(task_id, position);

CREATE TABLE workspace_task_notes (
    id varchar(32) PRIMARY KEY,
    task_id varchar(32) NOT NULL REFERENCES workspace_tasks(id) ON DELETE CASCADE,
    author_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    content text NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_task_notes_created ON workspace_task_notes(task_id, created_at);

CREATE TABLE workspace_task_relations (
    id varchar(32) PRIMARY KEY,
    task_id varchar(32) NOT NULL REFERENCES workspace_tasks(id) ON DELETE CASCADE,
    related_task_id varchar(32) NOT NULL REFERENCES workspace_tasks(id) ON DELETE CASCADE,
    relation_type varchar(20) NOT NULL CHECK (relation_type IN ('RELATED', 'DEPENDS_ON')),
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now(),
    CHECK (task_id <> related_task_id),
    UNIQUE (task_id, related_task_id, relation_type)
);
CREATE INDEX idx_workspace_task_relations_related ON workspace_task_relations(related_task_id, relation_type);

CREATE TABLE workspace_polls (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    question varchar(500) NOT NULL,
    multiple_choice boolean NOT NULL DEFAULT false,
    anonymous boolean NOT NULL DEFAULT false,
    closes_at timestamptz,
    closed_at timestamptz,
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_workspace_polls_workspace_created ON workspace_polls(workspace_id, created_at DESC);

CREATE TABLE workspace_poll_options (
    id varchar(32) PRIMARY KEY,
    poll_id varchar(32) NOT NULL REFERENCES workspace_polls(id) ON DELETE CASCADE,
    option_text varchar(300) NOT NULL,
    position integer NOT NULL DEFAULT 0,
    UNIQUE (poll_id, position)
);

CREATE TABLE workspace_poll_votes (
    id varchar(32) PRIMARY KEY,
    poll_id varchar(32) NOT NULL REFERENCES workspace_polls(id) ON DELETE CASCADE,
    option_id varchar(32) NOT NULL REFERENCES workspace_poll_options(id) ON DELETE CASCADE,
    voter_id varchar(32) NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (poll_id, option_id, voter_id)
);
CREATE INDEX idx_workspace_poll_votes_option ON workspace_poll_votes(option_id);

CREATE TABLE workspace_reminders (
    id varchar(32) PRIMARY KEY,
    workspace_id varchar(32) NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    title varchar(200) NOT NULL,
    message varchar(2000),
    remind_at timestamptz NOT NULL,
    target_type varchar(20) NOT NULL CHECK (target_type IN ('USER', 'ROLE', 'ALL_MEMBERS')),
    target_id varchar(32),
    created_by_id varchar(32) NOT NULL REFERENCES user_accounts(id),
    status varchar(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'SENT', 'CANCELLED')),
    sent_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    CHECK ((target_type = 'ALL_MEMBERS' AND target_id IS NULL)
        OR (target_type IN ('USER', 'ROLE') AND target_id IS NOT NULL))
);
CREATE INDEX idx_workspace_reminders_due ON workspace_reminders(remind_at, created_at)
    WHERE status = 'PENDING';
