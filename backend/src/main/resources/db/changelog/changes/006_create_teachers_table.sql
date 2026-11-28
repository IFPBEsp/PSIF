--liquibase formatted sql

--changeset dario:007-create-teachers-table
CREATE TABLE teachers (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    user_role varchar(20) NOT NULL DEFAULT 'TEACHER',
    phone varchar(20),
    status varchar(30) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_teachers PRIMARY KEY (id),
    CONSTRAINT fk_teachers_user FOREIGN KEY (user_id, user_role) REFERENCES users (id, role),
    CONSTRAINT fk_teachers_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_teachers_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT uk_teachers_user_id UNIQUE (user_id),
    CONSTRAINT ck_teachers_user_role CHECK (user_role = 'TEACHER'),
    CONSTRAINT ck_teachers_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
--rollback DROP TABLE teachers;
