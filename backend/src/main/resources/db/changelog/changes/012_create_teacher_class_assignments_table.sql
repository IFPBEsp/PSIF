--liquibase formatted sql

--changeset dario:012-create-teacher-class-assignments-table
CREATE TABLE teacher_class_assignments (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    teacher_id uuid NOT NULL,
    school_class_id uuid NOT NULL,
    subject varchar(100) NOT NULL,
    linked_at timestamptz NOT NULL DEFAULT now(),
    unlinked_at timestamptz,
    CONSTRAINT pk_teacher_class_assignments PRIMARY KEY (id),
    CONSTRAINT fk_teacher_class_assignments_teacher_id FOREIGN KEY (teacher_id) REFERENCES teachers (id),
    CONSTRAINT fk_teacher_class_assignments_school_class_id FOREIGN KEY (school_class_id) REFERENCES school_classes (id),
    CONSTRAINT ck_teacher_class_assignments_subject CHECK (btrim(subject) <> ''),
    CONSTRAINT ck_teacher_class_assignments_unlinked_at CHECK (unlinked_at IS NULL OR unlinked_at >= linked_at)
);
CREATE UNIQUE INDEX uk_teacher_class_assignments_teacher_id_class_id_subject_open
    ON teacher_class_assignments (teacher_id, school_class_id, lower(immutable_unaccent(btrim(subject))))
    WHERE unlinked_at IS NULL;
CREATE INDEX idx_teacher_class_assignments_teacher_id ON teacher_class_assignments (teacher_id);
CREATE INDEX idx_teacher_class_assignments_school_class_id ON teacher_class_assignments (school_class_id);
--rollback DROP TABLE teacher_class_assignments;
