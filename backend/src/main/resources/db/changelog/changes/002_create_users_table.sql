--liquibase formatted sql

--changeset dario:002-create-users-table
CREATE TABLE users (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    name varchar(150) NOT NULL,
    email varchar(254) NOT NULL,
    password_hash varchar(255) NOT NULL,
    role varchar(20) NOT NULL,
    job_title varchar(100),
    status varchar(30) NOT NULL DEFAULT 'AWAITING_FIRST_ACCESS',
    first_access_completed_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_id_role UNIQUE (id, role),
    CONSTRAINT fk_users_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_users_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT ck_users_role CHECK (role IN ('PSYCHOPEDAGOGUE', 'TEACHER', 'STUDENT', 'GUARDIAN')),
    CONSTRAINT ck_users_status CHECK (status IN ('AWAITING_FIRST_ACCESS', 'ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_users_status_role CHECK (status <> 'INACTIVE' OR role IN ('PSYCHOPEDAGOGUE', 'GUARDIAN')),
    CONSTRAINT ck_users_first_access_completed CHECK (
        (status = 'ACTIVE' AND first_access_completed_at IS NOT NULL)
        OR (status = 'AWAITING_FIRST_ACCESS' AND first_access_completed_at IS NULL)
        OR status = 'INACTIVE'
    ),
    CONSTRAINT ck_users_job_title CHECK ((role = 'PSYCHOPEDAGOGUE') = (job_title IS NOT NULL))
);
CREATE UNIQUE INDEX uk_users_email ON users (lower(email));
--rollback DROP TABLE users;
