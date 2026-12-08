--liquibase formatted sql

--changeset jose-arthur:017-add-previous-refresh-token-to-user-sessions
ALTER TABLE user_sessions
    ADD COLUMN previous_refresh_token_hash varchar(64),
    ADD COLUMN previous_refresh_token_valid_until timestamptz,
    ADD CONSTRAINT ck_user_sessions_previous_refresh_token CHECK (
        (previous_refresh_token_hash IS NULL) = (previous_refresh_token_valid_until IS NULL)
    );
CREATE INDEX idx_user_sessions_previous_refresh_token_hash
    ON user_sessions (previous_refresh_token_hash)
    WHERE previous_refresh_token_hash IS NOT NULL;
--rollback ALTER TABLE user_sessions DROP COLUMN previous_refresh_token_valid_until, DROP COLUMN previous_refresh_token_hash;
