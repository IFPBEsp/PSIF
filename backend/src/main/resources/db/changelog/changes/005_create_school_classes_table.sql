--liquibase formatted sql

--changeset dario:006-create-school-classes-table
CREATE TABLE school_classes (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    course_id uuid NOT NULL,
    grade smallint NOT NULL,
    school_year smallint NOT NULL,
    status varchar(30) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),
    created_by uuid,
    updated_at timestamptz,
    updated_by uuid,
    CONSTRAINT pk_school_classes PRIMARY KEY (id),
    CONSTRAINT fk_school_classes_course_id FOREIGN KEY (course_id) REFERENCES courses (id),
    CONSTRAINT fk_school_classes_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT fk_school_classes_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT uk_school_classes_course_grade_year UNIQUE (course_id, grade, school_year),
    CONSTRAINT ck_school_classes_grade CHECK (grade BETWEEN 1 AND 4),
    CONSTRAINT ck_school_classes_school_year CHECK (school_year BETWEEN 1000 AND 9999),
    CONSTRAINT ck_school_classes_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
--rollback DROP TABLE school_classes;
