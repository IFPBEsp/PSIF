--liquibase formatted sql

--changeset dario:013-create-student-difficulties-table
CREATE TABLE student_difficulties (
    student_id uuid NOT NULL,
    difficulty_id uuid NOT NULL,
    CONSTRAINT pk_student_difficulties PRIMARY KEY (student_id, difficulty_id),
    CONSTRAINT fk_student_difficulties_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_student_difficulties_difficulty_id FOREIGN KEY (difficulty_id) REFERENCES difficulties (id)
);
CREATE INDEX idx_student_difficulties_difficulty_id ON student_difficulties (difficulty_id);
--rollback DROP TABLE student_difficulties;
