--liquibase formatted sql

--changeset jose-arthur:016-create-guardian-student-access-view
CREATE VIEW guardian_student_access AS
SELECT
    g.user_id AS guardian_user_id,
    s.id AS student_id
FROM guardians g
JOIN student_guardians sg
    ON sg.guardian_id = g.id AND sg.unlinked_at IS NULL
JOIN students s
    ON s.id = sg.student_id AND s.status = 'ACTIVE'
WHERE s.birth_date > (now() AT TIME ZONE 'America/Sao_Paulo')::date - INTERVAL '18 years'
   OR EXISTS (
       SELECT 1
       FROM guardian_access_authorizations a
       WHERE a.student_id = s.id AND a.revoked_at IS NULL
   );
--rollback DROP VIEW guardian_student_access;
