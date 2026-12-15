--liquibase formatted sql

--changeset allan:018-create-files-table
CREATE TABLE files (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    owner_type varchar(40) NOT NULL,
    owner_id uuid NOT NULL,
    original_name varchar(255) NOT NULL,
    content_type varchar(100) NOT NULL,
    size_bytes bigint NOT NULL,
    storage_key varchar(100) NOT NULL,
    uploaded_by uuid NOT NULL,
    uploaded_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_files PRIMARY KEY (id),
    CONSTRAINT fk_files_uploaded_by FOREIGN KEY (uploaded_by) REFERENCES users (id),
    CONSTRAINT uk_files_storage_key UNIQUE (storage_key),
    CONSTRAINT ck_files_owner_type CHECK (owner_type ~ '^[A-Z][A-Z_]*$'),
    CONSTRAINT ck_files_original_name CHECK (btrim(original_name) <> ''),
    CONSTRAINT ck_files_content_type CHECK (content_type IN ('application/pdf', 'image/jpeg', 'image/png')),
    CONSTRAINT ck_files_size_bytes CHECK (size_bytes > 0)
);
CREATE INDEX idx_files_owner_type_owner_id ON files (owner_type, owner_id);
--rollback DROP TABLE files;
