package br.edu.ifpb.psif.students.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.users.domain.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração da listagem de alunos do responsável autenticado.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class GuardianStudentsControllerIT {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private static final String PATH = "/me/students";

    private static final String PROBLEM_JSON = "application/problem+json";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SessionService sessions;

    @Autowired
    private UserRepository users;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM user_sessions");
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

    @Test
    void shouldListTwoStudentsOrderedByNameWithCurrentClass() throws Exception {
        UUID guardian = insertGuardian("responsavel@email.com");
        UUID course = insertCourse("TIN");
        UUID previousClass = insertClass(course, 1, 2025);
        UUID currentClass = insertClass(course, 2, 2026);
        UUID zoe = insertStudent("zoe@academico.ifpb.edu.br", "Zoe Silva", "ACTIVE", minorBirthDate());
        UUID ana = insertStudent("ana@academico.ifpb.edu.br", "Ana Silva", "ACTIVE", minorBirthDate());
        linkGuardian(guardian, zoe);
        linkGuardian(guardian, ana);
        enroll(ana, previousClass, true);
        enroll(ana, currentClass, false);

        JsonNode body = getJson(accessToken(guardian));

        assertThat(body.isArray()).isTrue();
        assertThat(body).hasSize(2);
        assertThat(body.get(0).get("name").asText()).isEqualTo("Ana Silva");
        assertThat(body.get(0).get("id").asText()).isEqualTo(studentId(ana).toString());
        assertThat(body.get(0).get("className").asText()).isEqualTo("2º TIN 2026");
        assertThat(body.get(1).get("name").asText()).isEqualTo("Zoe Silva");
        assertThat(body.get(1).get("className").isNull()).isTrue();
        assertThat(body.get(0).propertyNames()).containsExactlyInAnyOrder("id", "name", "className");
    }

    @Test
    void shouldExcludeInactiveStudentAndStudentWithoutAllowedAccess() throws Exception {
        UUID psychopedagogue = insertActiveUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "Psicopedagoga");
        UUID guardian = insertGuardian("responsavel@email.com");
        UUID minor = insertStudent("menor@academico.ifpb.edu.br", "Aluno Menor", "ACTIVE", minorBirthDate());
        UUID inactive = insertStudent("inativo@academico.ifpb.edu.br", "Aluno Inativo", "INACTIVE", minorBirthDate());
        UUID adultWithoutAuthorization = insertStudent(
                "maior@academico.ifpb.edu.br", "Aluno Maior", "ACTIVE", adultBirthDate());
        UUID adultAuthorized = insertStudent(
                "autorizado@academico.ifpb.edu.br", "Aluno Autorizado", "ACTIVE", adultBirthDate());
        insertStudent("solto@academico.ifpb.edu.br", "Aluno Sem Vinculo", "ACTIVE", minorBirthDate());
        linkGuardian(guardian, minor);
        linkGuardian(guardian, inactive);
        linkGuardian(guardian, adultWithoutAuthorization);
        linkGuardian(guardian, adultAuthorized);
        jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id, authorized_by) VALUES (?, ?)",
                studentId(adultAuthorized),
                psychopedagogue);

        JsonNode body = getJson(accessToken(guardian));

        List<String> names = new ArrayList<>();
        body.forEach(item -> names.add(item.get("name").asText()));
        assertThat(names).containsExactly("Aluno Autorizado", "Aluno Menor");
    }

    @Test
    void shouldRejectSessionOfGuardianWithoutAllowedStudents() throws Exception {
        UUID guardian = insertGuardian("responsavel@email.com");

        HttpResponse<String> response = get(accessToken(guardian));

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(objectMapper.readTree(response.body()).get("type").asText())
                .isEqualTo("urn:psif:auth:account-disabled");
    }

    @Test
    void shouldReturnForbiddenProblemForOtherRoles() throws Exception {
        UUID psychopedagogue = insertActiveUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "Psicopedagoga");
        UUID teacher = insertActiveUser("professor@ifpb.edu.br", "TEACHER", "Professor");
        jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", teacher);
        UUID student = insertStudent("aluno@academico.ifpb.edu.br", "Aluno", "ACTIVE", minorBirthDate());

        for (UUID userId : List.of(psychopedagogue, teacher, student)) {
            HttpResponse<String> response = get(accessToken(userId));

            assertThat(response.statusCode()).isEqualTo(403);
            assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith(PROBLEM_JSON);
            assertThat(objectMapper.readTree(response.body()).get("title").asText()).isEqualTo("Acesso negado");
        }
    }

    @Test
    void shouldReturnUnauthorizedWithoutSession() throws Exception {
        HttpResponse<String> response = get(null);

        assertThat(response.statusCode()).isEqualTo(401);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith(PROBLEM_JSON);
    }

    private UUID insertGuardian(String email) {
        UUID userId = insertActiveUser(email, "GUARDIAN", "Responsavel Teste");
        jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel Teste', 'MOTHER', '(83) 99999-0000')",
                userId);
        return userId;
    }

    private UUID insertStudent(String email, String name, String status, LocalDate birthDate) {
        UUID userId = insertActiveUser(email, "STUDENT", name);
        jdbcTemplate.update(
                "INSERT INTO students (user_id, birth_date, city, status) VALUES (?, ?, 'Esperança', ?)",
                userId,
                Date.valueOf(birthDate),
                status);
        return userId;
    }

    private UUID studentId(UUID studentUserId) {
        return jdbcTemplate.queryForObject("SELECT id FROM students WHERE user_id = ?", UUID.class, studentUserId);
    }

    private void linkGuardian(UUID guardianUserId, UUID studentUserId) {
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) "
                        + "SELECT ?, g.id FROM guardians g WHERE g.user_id = ?",
                studentId(studentUserId),
                guardianUserId);
    }

    private void enroll(UUID studentUserId, UUID schoolClassId, boolean ended) {
        jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id, started_at, ended_at) "
                        + "VALUES (?, ?, now() - interval '2 days', "
                        + (ended ? "now() - interval '1 day'" : "NULL") + ")",
                studentId(studentUserId),
                schoolClassId);
    }

    private UUID insertActiveUser(String email, String role, String name) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES (?, ?, '{bcrypt}hash', ?, ?, 'ACTIVE', now()) RETURNING id",
                UUID.class,
                name,
                email,
                role,
                "PSYCHOPEDAGOGUE".equals(role) ? "Psicopedagoga" : null);
    }

    private UUID insertCourse(String code) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO courses (code, name, series_count) VALUES (?, ?, 4) RETURNING id",
                UUID.class,
                code,
                "Curso " + code);
    }

    private UUID insertClass(UUID courseId, int grade, int schoolYear) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO school_classes (course_id, grade, school_year) VALUES (?, ?, ?) RETURNING id",
                UUID.class,
                courseId,
                grade,
                schoolYear);
    }

    private LocalDate minorBirthDate() {
        return LocalDate.now(SAO_PAULO).minusYears(10);
    }

    private LocalDate adultBirthDate() {
        return LocalDate.now(SAO_PAULO).minusYears(20);
    }

    private String accessToken(UUID userId) {
        return sessions.create(users.findById(userId).orElseThrow()).accessToken();
    }

    private JsonNode getJson(String token) throws IOException, InterruptedException {
        HttpResponse<String> response = get(token);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        return objectMapper.readTree(response.body());
    }

    private HttpResponse<String> get(String token) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + PATH)).GET();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }

        return client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
