--liquibase formatted sql

--changeset dario:011-create-guardian-access-authorizations-table
CREATE TABLE guardian_access_authorizations (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    student_id uuid NOT NULL,
    authorized_at timestamptz NOT NULL DEFAULT now(),
    authorized_by uuid NOT NULL,
    revoked_at timestamptz,
    revoked_by uuid,
    CONSTRAINT pk_guardian_access_authorizations PRIMARY KEY (id),
    CONSTRAINT fk_guardian_access_authorizations_student_id FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_guardian_access_authorizations_authorized_by FOREIGN KEY (authorized_by) REFERENCES users (id),
    CONSTRAINT fk_guardian_access_authorizations_revoked_by FOREIGN KEY (revoked_by) REFERENCES users (id),
    CONSTRAINT ck_guardian_access_authorizations_revoked_at_revoked_by CHECK ((revoked_at IS NULL) = (revoked_by IS NULL)),
    CONSTRAINT ck_guardian_access_authorizations_revoked_at_authorized_at CHECK (revoked_at IS NULL OR revoked_at >= authorized_at)
);
CREATE UNIQUE INDEX uk_guardian_access_authorizations_student_id_open ON guardian_access_authorizations (student_id) WHERE revoked_at IS NULL;
CREATE INDEX idx_guardian_access_authorizations_student_id ON guardian_access_authorizations (student_id);
--rollback DROP TABLE guardian_access_authorizations;
