--liquibase formatted sql

--changeset dario:009-create-student-class-enrollments-table
CREATE TABLE student_class_enrollments (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL,
    school_class_id uuid NOT NULL,
    started_at timestamptz NOT NULL DEFAULT now(),
    ended_at timestamptz,
    CONSTRAINT pk_student_class_enrollments PRIMARY KEY (id),
    CONSTRAINT fk_student_class_enrollments_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_class_enrollments_school_class_id FOREIGN KEY (school_class_id) REFERENCES school_classes (id),
    CONSTRAINT ck_student_class_enrollments_ended_at CHECK (ended_at IS NULL OR ended_at >= started_at)
);
CREATE UNIQUE INDEX uk_student_class_enrollments_student_id_open ON student_class_enrollments (student_id) WHERE ended_at IS NULL;
CREATE INDEX idx_student_class_enrollments_student_id ON student_class_enrollments (student_id);
CREATE INDEX idx_student_class_enrollments_school_class_id ON student_class_enrollments (school_class_id);
--rollback DROP TABLE student_class_enrollments;
