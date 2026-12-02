--liquibase formatted sql

--changeset dario:007-create-students-table
CREATE TABLE students (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    user_id uuid NOT NULL,
    user_role varchar(20) NOT NULL DEFAULT 'STUDENT',
    birth_date date NOT NULL,
    phone varchar(20),
    address text,
    city varchar(100) NOT NULL,
    personal_email varchar(254),
    status varchar(30) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_students PRIMARY KEY (id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id, user_role) REFERENCES users (id, role),
    CONSTRAINT fk_students_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_students_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT uk_students_user_id UNIQUE (user_id),
    CONSTRAINT ck_students_user_role CHECK (user_role = 'STUDENT'),
    CONSTRAINT ck_students_city CHECK (btrim(city) <> ''),
    CONSTRAINT ck_students_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
--rollback DROP TABLE students;
