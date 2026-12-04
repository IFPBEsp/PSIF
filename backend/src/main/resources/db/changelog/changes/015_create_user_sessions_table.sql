--liquibase formatted sql

--changeset jose-arthur:015-create-user-sessions-table
CREATE TABLE user_sessions (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    refresh_token_hash varchar(64) NOT NULL,
    last_activity_at timestamptz NOT NULL DEFAULT now(),
    revoked_at timestamptz,
    revocation_reason varchar(30),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_user_sessions PRIMARY KEY (id),
    CONSTRAINT fk_user_sessions_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_user_sessions_refresh_token_hash UNIQUE (refresh_token_hash),
    CONSTRAINT ck_user_sessions_revocation CHECK (
        (revoked_at IS NULL AND revocation_reason IS NULL)
        OR (revoked_at IS NOT NULL AND revocation_reason IN ('LOGOUT', 'INACTIVITY', 'ACCOUNT_DISABLED', 'OTHER_SESSIONS', 'ALL_SESSIONS', 'PASSWORD_CHANGED'))
    )
);
CREATE INDEX idx_user_sessions_user_id_open ON user_sessions (user_id) WHERE revoked_at IS NULL;
CREATE INDEX idx_user_sessions_last_activity_at ON user_sessions (last_activity_at);
--rollback DROP TABLE user_sessions;
