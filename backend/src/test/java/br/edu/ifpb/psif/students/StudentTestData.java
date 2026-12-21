package br.edu.ifpb.psif.students;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Apoio para criar alunos, turmas, responsáveis e dificuldades nos testes de integração.
 */
public final class StudentTestData {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private final JdbcTemplate jdbcTemplate;

    public StudentTestData(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Conta do usuário e identificador do cadastro ligado a ela.
     */
    public record Account(UUID userId, UUID profileId) {
    }

    public void clean() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM document_prints");
        jdbcTemplate.update("DELETE FROM files");
        jdbcTemplate.update("DELETE FROM student_difficulties");
        jdbcTemplate.update("DELETE FROM difficulties");
        jdbcTemplate.update("DELETE FROM guardian_access_authorizations");
        jdbcTemplate.update("DELETE FROM student_guardians");
        jdbcTemplate.update("DELETE FROM student_class_enrollments");
        jdbcTemplate.update("DELETE FROM teacher_class_assignments");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("DELETE FROM guardians");
        jdbcTemplate.update("DELETE FROM school_classes");
        jdbcTemplate.update("DELETE FROM courses");
        jdbcTemplate.update("DELETE FROM users");
    }

    public UUID psychopedagogue() {
        return user("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "Ana Paula Ferreira");
    }

    public Account teacher(String email) {
        UUID userId = user(email, "TEACHER", "Marcos Oliveira");
        UUID teacherId = jdbcTemplate.queryForObject(
                "INSERT INTO teachers (user_id) VALUES (?) RETURNING id", UUID.class, userId);

        return new Account(userId, teacherId);
    }

    public Account student(String email, String name, String status, LocalDate birthDate) {
        UUID userId = user(email, "STUDENT", name);
        UUID studentId = jdbcTemplate.queryForObject(
                "INSERT INTO students (user_id, birth_date, phone, address, city, personal_email, status) "
                        + "VALUES (?, ?, '(83) 98888-0001', 'Rua das Flores, 100', 'Esperança', "
                        + "'pessoal@email.com', ?) RETURNING id",
                UUID.class,
                userId,
                Date.valueOf(birthDate),
                status);

        return new Account(userId, studentId);
    }

    public Account guardian(String email, String name) {
        UUID userId = user(email, "GUARDIAN", name);

        return new Account(userId, insertGuardian(userId, name));
    }

    public UUID guardianWithoutAccount(String name) {
        return insertGuardian(null, name);
    }

    public UUID course(String code) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO courses (code, name, series_count) VALUES (?, ?, 4) RETURNING id",
                UUID.class,
                code,
                "Curso " + code);
    }

    public UUID schoolClass(UUID courseId, int grade, int schoolYear) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO school_classes (course_id, grade, school_year) VALUES (?, ?, ?) RETURNING id",
                UUID.class,
                courseId,
                grade,
                schoolYear);
    }

    public void enroll(UUID studentId, UUID classId) {
        jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id, started_at) "
                        + "VALUES (?, ?, now() - interval '1 day')",
                studentId,
                classId);
    }

    public void enrollInThePast(UUID studentId, UUID classId, int startedDaysAgo, int endedDaysAgo) {
        jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id, started_at, ended_at) "
                        + "VALUES (?, ?, now() - make_interval(days => ?), now() - make_interval(days => ?))",
                studentId,
                classId,
                startedDaysAgo,
                endedDaysAgo);
    }

    public void assign(UUID teacherId, UUID classId) {
        jdbcTemplate.update(
                "INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject) "
                        + "VALUES (?, ?, 'Matemática')",
                teacherId,
                classId);
    }

    public void link(UUID studentId, UUID guardianId) {
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)", studentId, guardianId);
    }

    public void linkInThePast(UUID studentId, UUID guardianId, int linkedDaysAgo, int unlinkedDaysAgo) {
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id, linked_at, unlinked_at) "
                        + "VALUES (?, ?, now() - make_interval(days => ?), now() - make_interval(days => ?))",
                studentId,
                guardianId,
                linkedDaysAgo,
                unlinkedDaysAgo);
    }

    public void authorizeGuardians(UUID studentId, UUID authorizedBy) {
        jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id, authorized_by) VALUES (?, ?)",
                studentId,
                authorizedBy);
    }

    public void difficulty(UUID studentId, String name, String status) {
        UUID difficultyId = jdbcTemplate.queryForObject(
                "INSERT INTO difficulties (name, type, description, characteristics, more_info, status) "
                        + "VALUES (?, 'DISORDER', ?, 'Característica reservada', 'Detalhe reservado', ?) RETURNING id",
                UUID.class,
                name,
                "Descrição de " + name,
                status);
        jdbcTemplate.update(
                "INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)", studentId, difficultyId);
    }

    public UUID photo(UUID studentId, UUID uploadedBy) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO files (owner_type, owner_id, original_name, content_type, size_bytes, storage_key, "
                        + "uploaded_by) VALUES ('STUDENT_PHOTO', ?, 'foto.png', 'image/png', 10, ?, ?) RETURNING id",
                UUID.class,
                studentId,
                "student_photo/" + studentId,
                uploadedBy);
    }

    public LocalDate minorBirthDate() {
        return LocalDate.now(SAO_PAULO).minusYears(16).minusMonths(3);
    }

    public LocalDate adultBirthDate() {
        return LocalDate.now(SAO_PAULO).minusYears(20).minusMonths(3);
    }

    private UUID insertGuardian(UUID userId, String name) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, ?, 'MOTHER', '(83) 99111-0001') RETURNING id",
                UUID.class,
                userId,
                name);
    }

    private UUID user(String email, String role, String name) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES (?, ?, '{bcrypt}hash', ?, ?, 'ACTIVE', now()) RETURNING id",
                UUID.class,
                name,
                email,
                role,
                "PSYCHOPEDAGOGUE".equals(role) ? "Psicopedagoga" : null);
    }
}
