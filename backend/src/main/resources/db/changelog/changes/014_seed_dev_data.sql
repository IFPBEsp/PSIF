--liquibase formatted sql

-- Dados de desenvolvimento. Rodam so no contexto dev. Senha de todos os usuarios: Senha@123
-- Hash no formato do DelegatingPasswordEncoder ({bcrypt}). Datas relativas ao dia em que a migration roda. Ids: 1=usuarios, 2=cursos, 3=turmas, 4=professores, 5=alunos, 6=responsaveis, 7=dificuldades

--changeset dario:014-enable-pgcrypto-for-dev-seed context:dev
CREATE EXTENSION IF NOT EXISTS pgcrypto;

--changeset dario:014-seed-dev-users context:dev
WITH pwd AS (
    SELECT crypt('Senha@123', gen_salt('bf', 10)) AS hash
)
INSERT INTO users (id, name, email, password_hash, role, job_title, status, first_access_completed_at, created_by)
SELECT v.id::uuid, v.name, v.email, '{bcrypt}' || pwd.hash, v.role, v.job_title, v.status, v.first_access_completed_at, v.created_by::uuid
FROM pwd
CROSS JOIN (VALUES
    ('10000000-0000-0000-0000-000000000001', 'Ana Paula Ferreira', 'psicopedagoga@ifpb.edu.br', 'PSYCHOPEDAGOGUE', 'Psicopedagoga', 'ACTIVE', now() - interval '1 month', NULL),
    ('10000000-0000-0000-0000-000000000002', 'Carla Mendes', 'assistente@ifpb.edu.br', 'PSYCHOPEDAGOGUE', 'Assistente estudantil', 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000003', 'Marcos Oliveira', 'prof.matematica@ifpb.edu.br', 'TEACHER', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000004', 'Helena Cavalcanti', 'prof.portugues@ifpb.edu.br', 'TEACHER', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000005', 'Rafael Lima', 'prof.novo@ifpb.edu.br', 'TEACHER', NULL, 'AWAITING_FIRST_ACCESS', NULL, '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000006', 'João Pedro Silva', 'joao.silva@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000007', 'Beatriz Silva', 'beatriz.silva@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000008', 'Gabriel Santos', 'gabriel.santos@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000009', 'Fernanda Costa', 'fernanda.costa@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000010', 'Rodrigo Pereira', 'rodrigo.pereira@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000011', 'Camila Rocha', 'camila.rocha@academico.ifpb.edu.br', 'STUDENT', NULL, 'AWAITING_FIRST_ACCESS', NULL, '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000012', 'Pedro Henrique Lima', 'pedro.lima@academico.ifpb.edu.br', 'STUDENT', NULL, 'ACTIVE', now() - interval '3 months', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000013', 'Maria Silva', 'maria.silva@email.com', 'GUARDIAN', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000014', 'Paulo Santos', 'paulo.santos@email.com', 'GUARDIAN', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000015', 'Rosa Costa', 'rosa.costa@email.com', 'GUARDIAN', NULL, 'ACTIVE', now() - interval '1 month', '10000000-0000-0000-0000-000000000001'),
    ('10000000-0000-0000-0000-000000000016', 'Sônia Pereira', 'sonia.pereira@email.com', 'GUARDIAN', NULL, 'AWAITING_FIRST_ACCESS', NULL, '10000000-0000-0000-0000-000000000001')
) AS v(id, name, email, role, job_title, status, first_access_completed_at, created_by);

--changeset dario:014-seed-dev-courses-classes-difficulties context:dev
INSERT INTO courses (id, code, name, series_count, status, created_by, updated_at, updated_by) VALUES
    ('20000000-0000-0000-0000-000000000001', 'TIN', 'Técnico em Informática', 4, 'ACTIVE', '10000000-0000-0000-0000-000000000001', now() - interval '5 days', '10000000-0000-0000-0000-000000000001'),
    ('20000000-0000-0000-0000-000000000002', 'TAD', 'Técnico em Administração', 3, 'ACTIVE', '10000000-0000-0000-0000-000000000001', NULL, NULL);

INSERT INTO school_classes (id, course_id, grade, school_year, status, created_by) VALUES
    ('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 2, EXTRACT(YEAR FROM CURRENT_DATE)::int, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('30000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001', 3, EXTRACT(YEAR FROM CURRENT_DATE)::int, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('30000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000002', 1, EXTRACT(YEAR FROM CURRENT_DATE)::int, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('30000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000001', 1, EXTRACT(YEAR FROM CURRENT_DATE)::int - 1, 'INACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('30000000-0000-0000-0000-000000000005', '20000000-0000-0000-0000-000000000001', 2, EXTRACT(YEAR FROM CURRENT_DATE)::int - 1, 'INACTIVE', '10000000-0000-0000-0000-000000000001');

INSERT INTO difficulties (id, name, type, description, characteristics, more_info, status, created_by, updated_at, updated_by) VALUES
    ('70000000-0000-0000-0000-000000000001', 'Dislexia', 'LEARNING_DIFFICULTY', 'Dificuldade persistente na leitura e na escrita, sem relação com a inteligência do aluno.', 'Troca letras parecidas, lê devagar e se cansa com textos longos.', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001', NULL, NULL),
    ('70000000-0000-0000-0000-000000000002', 'TDAH', 'DISORDER', 'Transtorno do neurodesenvolvimento que afeta a atenção, a impulsividade e a atividade motora.', 'Distrai-se com facilidade, tem dificuldade para concluir tarefas e precisa de pausas.', 'Funciona melhor com tarefas curtas e instruções objetivas.', 'ACTIVE', '10000000-0000-0000-0000-000000000001', now() - interval '3 days', '10000000-0000-0000-0000-000000000001'),
    ('70000000-0000-0000-0000-000000000003', 'Transtorno do Espectro Autista', 'DISORDER', 'Condição que afeta a comunicação, a interação social e os padrões de comportamento e interesse.', 'Pode preferir rotinas previsíveis e ter sensibilidade a ruídos e luzes.', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001', NULL, NULL),
    ('70000000-0000-0000-0000-000000000004', 'Deficiência visual', 'DISABILITY', 'Redução parcial ou total da capacidade de enxergar, mesmo com o uso de óculos ou lentes.', 'Precisa de materiais ampliados ou em formato acessível e de boa iluminação.', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001', NULL, NULL),
    ('70000000-0000-0000-0000-000000000005', 'Discalculia', 'LEARNING_DIFFICULTY', 'Dificuldade específica na compreensão de números e em operações matemáticas.', NULL, 'Inativada no catálogo e mantida nos alunos que já a têm.', 'INACTIVE', '10000000-0000-0000-0000-000000000001', NULL, NULL);

--changeset dario:014-seed-dev-teachers-students-classes context:dev
INSERT INTO teachers (id, user_id, phone, status, created_by) VALUES
    ('40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000003', '(83) 99999-1111', 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000004', '(83) 99999-2222', 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('40000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000005', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001');

INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject, linked_at, unlinked_at) VALUES
    ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', 'Matemática', now() - interval '2 months', NULL),
    ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000002', 'Matemática', now() - interval '2 months', NULL),
    ('40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000001', 'Língua Portuguesa', now() - interval '2 months', NULL),
    ('40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000003', 'Língua Portuguesa', now() - interval '2 months', NULL),
    ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000004', 'Matemática', now() - interval '14 months', now() - interval '2 months'),
    ('40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', 'Língua Portuguesa', now() - interval '14 months', now() - interval '1 month');

INSERT INTO students (id, user_id, birth_date, phone, address, city, personal_email, status, created_by) VALUES
    ('50000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000006', (CURRENT_DATE - INTERVAL '16 years 3 months')::date, '(83) 98888-0001', 'Rua das Flores, 100', 'Esperança', 'joao.pessoal@email.com', 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000007', (CURRENT_DATE - INTERVAL '15 years 2 months')::date, NULL, NULL, 'Esperança', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000008', ((CURRENT_DATE + 15) - INTERVAL '18 years')::date, '(83) 98888-0003', 'Sítio Pau Ferrado', 'Areial', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000009', (CURRENT_DATE - INTERVAL '19 years 2 months')::date, '(83) 98888-0004', NULL, 'Campina Grande', 'fernanda.pessoal@email.com', 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000010', (CURRENT_DATE - INTERVAL '20 years 6 months')::date, NULL, 'Rua do Comércio, 45', 'Esperança', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000011', (CURRENT_DATE - INTERVAL '21 years')::date, '(83) 98888-0006', NULL, 'Remígio', NULL, 'ACTIVE', '10000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000012', (CURRENT_DATE - INTERVAL '14 years 1 month')::date, NULL, NULL, 'Montadas', NULL, 'INACTIVE', '10000000-0000-0000-0000-000000000001');

INSERT INTO student_class_enrollments (student_id, school_class_id, started_at, ended_at) VALUES
    ('50000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000004', now() - interval '14 months', now() - interval '2 months'),
    ('50000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000003', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000005', now() - interval '14 months', now() - interval '2 months'),
    ('50000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000002', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000004', '30000000-0000-0000-0000-000000000002', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000005', '30000000-0000-0000-0000-000000000001', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000006', '30000000-0000-0000-0000-000000000003', now() - interval '2 months', NULL),
    ('50000000-0000-0000-0000-000000000007', '30000000-0000-0000-0000-000000000004', now() - interval '14 months', NULL);

--changeset dario:014-seed-dev-guardians-and-links context:dev
INSERT INTO guardians (id, user_id, name, relationship, phone) VALUES
    ('60000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000013', 'Maria Silva', 'MOTHER', '(83) 99111-0001'),
    ('60000000-0000-0000-0000-000000000002', NULL, 'José Silva', 'FATHER', '(83) 99111-0002'),
    ('60000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000014', 'Paulo Santos', 'FATHER', '(83) 99111-0003'),
    ('60000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000015', 'Rosa Costa', 'MOTHER', '(83) 99111-0004'),
    ('60000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000016', 'Sônia Pereira', 'MOTHER', '(83) 99111-0005'),
    ('60000000-0000-0000-0000-000000000006', NULL, 'Antônio Lima', 'GRANDPARENT', '(83) 99111-0006');

INSERT INTO student_guardians (student_id, guardian_id) VALUES
    ('50000000-0000-0000-0000-000000000001', '60000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000001', '60000000-0000-0000-0000-000000000002'),
    ('50000000-0000-0000-0000-000000000002', '60000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000003', '60000000-0000-0000-0000-000000000003'),
    ('50000000-0000-0000-0000-000000000004', '60000000-0000-0000-0000-000000000004'),
    ('50000000-0000-0000-0000-000000000005', '60000000-0000-0000-0000-000000000005'),
    ('50000000-0000-0000-0000-000000000007', '60000000-0000-0000-0000-000000000006');

INSERT INTO guardian_access_authorizations (student_id, authorized_at, authorized_by) VALUES
    ('50000000-0000-0000-0000-000000000004', now() - interval '30 days', '10000000-0000-0000-0000-000000000001');

INSERT INTO student_difficulties (student_id, difficulty_id) VALUES
    ('50000000-0000-0000-0000-000000000001', '70000000-0000-0000-0000-000000000001'),
    ('50000000-0000-0000-0000-000000000001', '70000000-0000-0000-0000-000000000002'),
    ('50000000-0000-0000-0000-000000000003', '70000000-0000-0000-0000-000000000003'),
    ('50000000-0000-0000-0000-000000000004', '70000000-0000-0000-0000-000000000004'),
    ('50000000-0000-0000-0000-000000000005', '70000000-0000-0000-0000-000000000005');
