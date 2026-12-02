--liquibase formatted sql

--changeset dario:003-create-courses-table
CREATE TABLE courses (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    code varchar(10) NOT NULL,
    name varchar(150) NOT NULL,
    series_count smallint NOT NULL,
    status varchar(30) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_courses PRIMARY KEY (id),
    CONSTRAINT fk_courses_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_courses_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT ck_courses_code CHECK (btrim(code) <> ''),
    CONSTRAINT ck_courses_name CHECK (btrim(name) <> ''),
    CONSTRAINT ck_courses_series_count CHECK (series_count BETWEEN 1 AND 4),
    CONSTRAINT ck_courses_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
CREATE UNIQUE INDEX uk_courses_code ON courses (lower(code));
CREATE UNIQUE INDEX uk_courses_name ON courses (lower(immutable_unaccent(name)));
--rollback DROP TABLE courses;
