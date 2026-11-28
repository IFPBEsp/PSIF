--liquibase formatted sql

--changeset dario:011-create-student-guardians-table
CREATE TABLE student_guardians (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL,
    guardian_id uuid NOT NULL,
    linked_at timestamptz NOT NULL DEFAULT now(),
    unlinked_at timestamptz,
    CONSTRAINT pk_student_guardians PRIMARY KEY (id),
    CONSTRAINT fk_student_guardians_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_guardians_guardian_id FOREIGN KEY (guardian_id) REFERENCES guardians (id),
    CONSTRAINT ck_student_guardians_period CHECK (unlinked_at IS NULL OR unlinked_at >= linked_at)
);
CREATE UNIQUE INDEX uk_student_guardians_current ON student_guardians (student_id, guardian_id) WHERE unlinked_at IS NULL;
CREATE INDEX idx_student_guardians_student_id ON student_guardians (student_id);
CREATE INDEX idx_student_guardians_guardian_id ON student_guardians (guardian_id);
--rollback DROP TABLE student_guardians;
