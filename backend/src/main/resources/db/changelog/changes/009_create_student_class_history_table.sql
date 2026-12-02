--liquibase formatted sql

--changeset dario:009-create-student-class-history-table
CREATE TABLE student_class_history (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL,
    class_id uuid NOT NULL,
    started_at timestamptz NOT NULL DEFAULT now(),
    ended_at timestamptz,
    CONSTRAINT pk_student_class_history PRIMARY KEY (id),
    CONSTRAINT fk_student_class_history_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_class_history_class_id FOREIGN KEY (class_id) REFERENCES school_classes (id),
    CONSTRAINT ck_student_class_history_period CHECK (ended_at IS NULL OR ended_at >= started_at)
);
CREATE UNIQUE INDEX uk_student_class_history_current ON student_class_history (student_id) WHERE ended_at IS NULL;
CREATE INDEX idx_student_class_history_student_id ON student_class_history (student_id);
CREATE INDEX idx_student_class_history_class_id ON student_class_history (class_id);
--rollback DROP TABLE student_class_history;
