--liquibase formatted sql

--changeset dario:005-create-difficulties-table
CREATE TABLE difficulties (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    name varchar(150) NOT NULL,
    type varchar(30) NOT NULL,
    description varchar(300) NOT NULL,
    characteristics text,
    more_info text,
    status varchar(30) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_difficulties PRIMARY KEY (id),
    CONSTRAINT fk_difficulties_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_difficulties_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT ck_difficulties_name CHECK (btrim(name) <> ''),
    CONSTRAINT ck_difficulties_description CHECK (btrim(description) <> ''),
    CONSTRAINT ck_difficulties_type CHECK (type IN ('DISABILITY', 'DISORDER', 'LEARNING_DIFFICULTY', 'OTHER')),
    CONSTRAINT ck_difficulties_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
CREATE UNIQUE INDEX uk_difficulties_name ON difficulties (lower(immutable_unaccent(name)));
--rollback DROP TABLE difficulties;
