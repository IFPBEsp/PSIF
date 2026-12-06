package br.edu.ifpb.psif.students;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.students.application.StudentVisibilityService;
import br.edu.ifpb.psif.students.domain.StudentPage;
import br.edu.ifpb.psif.students.domain.StudentScope;
import br.edu.ifpb.psif.students.domain.StudentSummary;
import br.edu.ifpb.psif.students.infrastructure.StudentVisibilityRepository;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.testsupport.StudentVisibilityTestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integração da política de visibilidade de alunos, exercitada por endpoints de prova
 * porque as telas de alunos ainda não existem.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import({TestcontainersConfiguration.class, StudentVisibilityIT.TestEndpoints.class})
@ActiveProfiles("production")
class StudentVisibilityIT {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");

    private static final String PROBLEM_JSON = "application/problem+json";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SessionService sessions;

    @Autowired
    private StudentVisibilityRepository visibility;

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
    void shouldListActiveAndInactiveStudentsForPsychopedagogue() throws Exception {
        Account psychopedagogue = insertPsychopedagogue("psicopedagoga@ifpb.edu.br");
        Account active = insertStudent("ativo@academico.ifpb.edu.br", "Aluno Ativo", "ACTIVE", minorBirthDate());
        Account inactive = insertStudent("inativo@academico.ifpb.edu.br", "Aluno Inativo", "INACTIVE", minorBirthDate());

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(psychopedagogue.userId()));

        assertEquals(2, page.get("total").asLong());
        assertEquals(Set.of(active.profileId(), inactive.profileId()), studentIds(page));
    }

    @Test
    void shouldListOnlyActiveStudentsFromAssignedClassesForTeacher() throws Exception {
        Account teacher = insertTeacher("professor@ifpb.edu.br");
        UUID assignedClass = insertClass(insertCourse("TIN"), 1, 2026);
        UUID otherClass = insertClass(insertCourse("TME"), 1, 2026);
        assignTeacher(teacher.profileId(), assignedClass);

        Account visible = insertStudentInClass("visivel@academico.ifpb.edu.br", "Aluno Visivel", "ACTIVE", assignedClass);
        insertStudentInClass("inativo@academico.ifpb.edu.br", "Aluno Inativo", "INACTIVE", assignedClass);
        insertStudentInClass("outra-turma@academico.ifpb.edu.br", "Aluno Outra Turma", "ACTIVE", otherClass);

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(teacher.userId()));

        assertEquals(1, page.get("total").asLong());
        assertEquals(Set.of(visible.profileId()), studentIds(page));
    }

    @Test
    void shouldStopListingStudentsAfterTeacherIsDeactivated() {
        Account teacher = insertTeacher("professor@ifpb.edu.br");
        UUID schoolClass = insertClass(insertCourse("TIN"), 1, 2026);
        assignTeacher(teacher.profileId(), schoolClass);
        Account student = insertStudentInClass(
                "aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", schoolClass);

        assertEquals(Set.of(student.profileId()), itemIds(
                visibility.findPage(teacher.userId(), StudentScope.TEACHER, 0, 10)));
        assertTrue(visibility.canView(teacher.userId(), StudentScope.TEACHER, student.profileId()));

        jdbcTemplate.update("UPDATE teachers SET status = 'INACTIVE' WHERE id = ?", teacher.profileId());

        assertEquals(0, visibility.findPage(teacher.userId(), StudentScope.TEACHER, 0, 10).total());
        assertTrue(itemIds(visibility.findPage(teacher.userId(), StudentScope.TEACHER, 0, 10)).isEmpty());
        assertFalse(visibility.canView(teacher.userId(), StudentScope.TEACHER, student.profileId()));
    }

    @Test
    void shouldStopListingStudentAfterTeacherLosesClass() throws Exception {
        Account teacher = insertTeacher("professor@ifpb.edu.br");
        UUID schoolClass = insertClass(insertCourse("TIN"), 1, 2026);
        assignTeacher(teacher.profileId(), schoolClass);
        Account student = insertStudentInClass(
                "aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", schoolClass);

        JsonNode before = getJson("/test/students?page=0&size=10", accessToken(teacher.userId()));
        assertEquals(Set.of(student.profileId()), studentIds(before));

        jdbcTemplate.update(
                "UPDATE teacher_class_assignments SET unlinked_at = now() WHERE teacher_id = ?",
                teacher.profileId());

        JsonNode after = getJson("/test/students?page=0&size=10", accessToken(teacher.userId()));
        assertEquals(0, after.get("total").asLong());
        assertTrue(studentIds(after).isEmpty());
    }

    @Test
    void shouldListOnlySelfForStudent() throws Exception {
        Account student = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", minorBirthDate());
        insertStudent("outro@academico.ifpb.edu.br", "Outro Aluno", "ACTIVE", minorBirthDate());

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(student.userId()));

        assertEquals(1, page.get("total").asLong());
        assertEquals(Set.of(student.profileId()), studentIds(page));
    }

    @Test
    void shouldStopListingInactiveStudentRecordForTheStudent() {
        Account student = insertStudent(
                "aluno@academico.ifpb.edu.br", "Aluno Teste", "INACTIVE", minorBirthDate());

        assertEquals(0, visibility.findPage(student.userId(), StudentScope.STUDENT, 0, 10).total());
        assertTrue(itemIds(visibility.findPage(student.userId(), StudentScope.STUDENT, 0, 10)).isEmpty());
        assertFalse(visibility.canView(student.userId(), StudentScope.STUDENT, student.profileId()));
    }

    @Test
    void shouldMoveStudentVisibilityWhenStudentChangesClass() throws Exception {
        Account previousTeacher = insertTeacher("anterior@ifpb.edu.br");
        Account currentTeacher = insertTeacher("atual@ifpb.edu.br");
        UUID previousClass = insertClass(insertCourse("TIN"), 1, 2026);
        UUID currentClass = insertClass(insertCourse("TME"), 1, 2026);
        assignTeacher(previousTeacher.profileId(), previousClass);
        assignTeacher(currentTeacher.profileId(), currentClass);
        Account student = insertStudentInClass(
                "aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", previousClass);

        assertEquals(Set.of(student.profileId()), studentIds(
                getJson("/test/students?page=0&size=10", accessToken(previousTeacher.userId()))));
        assertEquals(0, getJson("/test/students?page=0&size=10", accessToken(currentTeacher.userId()))
                .get("total").asLong());

        jdbcTemplate.update(
                "UPDATE student_class_enrollments SET ended_at = now() "
                        + "WHERE student_id = ? AND school_class_id = ?",
                student.profileId(),
                previousClass);
        jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id) VALUES (?, ?)",
                student.profileId(),
                currentClass);

        String previousToken = accessToken(previousTeacher.userId());
        String currentToken = accessToken(currentTeacher.userId());

        assertEquals(0, getJson("/test/students?page=0&size=10", previousToken).get("total").asLong());
        assertEquals(404, get("/test/students/" + student.profileId(), previousToken).statusCode());
        assertEquals(Set.of(student.profileId()),
                studentIds(getJson("/test/students?page=0&size=10", currentToken)));
        assertEquals(200, get("/test/students/" + student.profileId(), currentToken).statusCode());
    }

    @Test
    void shouldStopListingStudentAfterGuardianIsUnlinked() {
        Account guardian = insertGuardian("responsavel@email.com");
        Account student = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", minorBirthDate());
        linkGuardian(guardian.profileId(), student.profileId());

        assertTrue(visibility.canView(guardian.userId(), StudentScope.GUARDIAN, student.profileId()));

        jdbcTemplate.update(
                "UPDATE student_guardians SET unlinked_at = now() WHERE guardian_id = ? AND student_id = ?",
                guardian.profileId(),
                student.profileId());

        assertEquals(0, visibility.findPage(guardian.userId(), StudentScope.GUARDIAN, 0, 10).total());
        assertFalse(visibility.canView(guardian.userId(), StudentScope.GUARDIAN, student.profileId()));
    }

    @Test
    void shouldStopListingAdultStudentAfterAuthorizationIsRevoked() {
        Account psychopedagogue = insertPsychopedagogue("psicopedagoga@ifpb.edu.br");
        Account guardian = insertGuardian("responsavel@email.com");
        Account student = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", adultBirthDate());
        linkGuardian(guardian.profileId(), student.profileId());
        authorizeGuardian(student.profileId(), psychopedagogue.userId());

        assertTrue(visibility.canView(guardian.userId(), StudentScope.GUARDIAN, student.profileId()));

        jdbcTemplate.update(
                "UPDATE guardian_access_authorizations SET revoked_at = now(), revoked_by = ? "
                        + "WHERE student_id = ?",
                psychopedagogue.userId(),
                student.profileId());

        assertEquals(0, visibility.findPage(guardian.userId(), StudentScope.GUARDIAN, 0, 10).total());
        assertFalse(visibility.canView(guardian.userId(), StudentScope.GUARDIAN, student.profileId()));
    }

    @Test
    void shouldRequireAuthorizationWhenStudentTurnsEighteenToday() throws Exception {
        Account guardian = insertGuardian("responsavel@email.com");
        LocalDate today = LocalDate.now(SAO_PAULO);
        Account turnsEighteenToday = insertStudent(
                "aniversariante@academico.ifpb.edu.br", "Aluno Aniversariante", "ACTIVE", today.minusYears(18));
        Account almostEighteen = insertStudent(
                "quase-dezoito@academico.ifpb.edu.br",
                "Aluno Quase Dezoito",
                "ACTIVE",
                today.minusYears(18).plusDays(1));
        linkGuardian(guardian.profileId(), turnsEighteenToday.profileId());
        linkGuardian(guardian.profileId(), almostEighteen.profileId());

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(guardian.userId()));

        assertEquals(1, page.get("total").asLong());
        assertEquals(Set.of(almostEighteen.profileId()), studentIds(page));
        assertEquals(404, get("/test/students/" + turnsEighteenToday.profileId(), accessToken(guardian.userId()))
                .statusCode());
    }

    @Test
    void shouldListOnlyLinkedActiveStudentsWithinGuardianAccess() throws Exception {
        Account psychopedagogue = insertPsychopedagogue("psicopedagoga@ifpb.edu.br");
        Account guardian = insertGuardian("responsavel@email.com");

        Account minor = insertStudent("menor@academico.ifpb.edu.br", "Aluno Menor", "ACTIVE", minorBirthDate());
        Account adultWithoutAuthorization = insertStudent(
                "maior-sem-autorizacao@academico.ifpb.edu.br", "Aluno Maior", "ACTIVE", adultBirthDate());
        Account adultWithAuthorization = insertStudent(
                "maior-com-autorizacao@academico.ifpb.edu.br", "Aluno Autorizado", "ACTIVE", adultBirthDate());
        Account inactiveMinor = insertStudent(
                "menor-inativo@academico.ifpb.edu.br", "Aluno Menor Inativo", "INACTIVE", minorBirthDate());

        linkGuardian(guardian.profileId(), minor.profileId());
        linkGuardian(guardian.profileId(), adultWithoutAuthorization.profileId());
        linkGuardian(guardian.profileId(), adultWithAuthorization.profileId());
        linkGuardian(guardian.profileId(), inactiveMinor.profileId());
        authorizeGuardian(adultWithAuthorization.profileId(), psychopedagogue.userId());

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(guardian.userId()));

        assertEquals(2, page.get("total").asLong());
        assertEquals(
                Set.of(minor.profileId(), adultWithAuthorization.profileId()),
                studentIds(page));
    }

    @Test
    void shouldApplyScopeBeforeCountingAndPaging() throws Exception {
        Account teacher = insertTeacher("professor@ifpb.edu.br");
        UUID assignedClass = insertClass(insertCourse("TIN"), 1, 2026);
        UUID otherClass = insertClass(insertCourse("TME"), 1, 2026);
        assignTeacher(teacher.profileId(), assignedClass);

        Set<UUID> visible = new HashSet<>();
        for (int index = 0; index < 3; index++) {
            visible.add(insertStudentInClass(
                    "visivel" + index + "@academico.ifpb.edu.br",
                    "Aluno Visivel " + index,
                    "ACTIVE",
                    assignedClass).profileId());
        }
        for (int index = 0; index < 2; index++) {
            insertStudentInClass(
                    "oculto" + index + "@academico.ifpb.edu.br",
                    "Aluno Oculto " + index,
                    "ACTIVE",
                    otherClass);
        }

        String token = accessToken(teacher.userId());
        Set<UUID> seen = new HashSet<>();
        for (int pageNumber = 0; pageNumber < 3; pageNumber++) {
            JsonNode page = getJson("/test/students?page=" + pageNumber + "&size=1", token);

            assertEquals(3, page.get("total").asLong());
            assertEquals(1, page.get("items").size());
            UUID item = studentIds(page).iterator().next();
            assertTrue(visible.contains(item));
            seen.add(item);
        }

        assertEquals(visible, seen);
        JsonNode beyondLastPage = getJson("/test/students?page=3&size=1", token);
        assertEquals(3, beyondLastPage.get("total").asLong());
        assertTrue(studentIds(beyondLastPage).isEmpty());
    }

    @Test
    void shouldReturnSameNotFoundForMissingAndOutOfScopeStudent() throws Exception {
        Account teacher = insertTeacher("professor@ifpb.edu.br");
        UUID assignedClass = insertClass(insertCourse("TIN"), 1, 2026);
        UUID otherClass = insertClass(insertCourse("TME"), 1, 2026);
        assignTeacher(teacher.profileId(), assignedClass);
        Account visible = insertStudentInClass(
                "visivel@academico.ifpb.edu.br", "Aluno Visivel", "ACTIVE", assignedClass);
        Account outOfScope = insertStudentInClass(
                "outra-turma@academico.ifpb.edu.br", "Aluno Outra Turma", "ACTIVE", otherClass);

        String token = accessToken(teacher.userId());

        HttpResponse<String> visibleResponse = get("/test/students/" + visible.profileId(), token);
        assertEquals(200, visibleResponse.statusCode());

        HttpResponse<String> missingResponse = get("/test/students/" + UUID.randomUUID(), token);
        HttpResponse<String> outOfScopeResponse = get("/test/students/" + outOfScope.profileId(), token);

        assertEquals(404, missingResponse.statusCode());
        assertEquals(404, outOfScopeResponse.statusCode());
        assertTrue(contentType(missingResponse).startsWith(PROBLEM_JSON));
        assertTrue(contentType(outOfScopeResponse).startsWith(PROBLEM_JSON));

        JsonNode missing = objectMapper.readTree(missingResponse.body());
        JsonNode denied = objectMapper.readTree(outOfScopeResponse.body());
        assertEquals(missing.get("type"), denied.get("type"));
        assertEquals(missing.get("title"), denied.get("title"));
        assertEquals(missing.get("detail"), denied.get("detail"));
        assertEquals("about:blank", missing.get("type").asText());
        assertEquals("Recurso não encontrado", missing.get("title").asText());
        assertEquals("Aluno não encontrado.", missing.get("detail").asText());
        assertNotEquals(missing.get("instance"), denied.get("instance"));
    }

    @Test
    void shouldTreatAnotherStudentAsNotFound() throws Exception {
        Account student = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste", "ACTIVE", minorBirthDate());
        Account other = insertStudent("outro@academico.ifpb.edu.br", "Outro Aluno", "ACTIVE", minorBirthDate());

        HttpResponse<String> response = get("/test/students/" + other.profileId(), accessToken(student.userId()));

        assertEquals(404, response.statusCode());
        assertEquals("Aluno não encontrado.", objectMapper.readTree(response.body()).get("detail").asText());
    }

    @Test
    void shouldReturnEmptyPageForScopeWithoutStudents() throws Exception {
        Account teacher = insertTeacher("professor@ifpb.edu.br");

        JsonNode page = getJson("/test/students?page=0&size=10", accessToken(teacher.userId()));

        assertEquals(0, page.get("total").asLong());
        assertTrue(studentIds(page).isEmpty());
    }

    private Account insertPsychopedagogue(String email) {
        UUID userId = insertActiveUser(email, "PSYCHOPEDAGOGUE", "Psicopedagoga Teste");
        return new Account(userId, userId);
    }

    private Account insertTeacher(String email) {
        UUID userId = insertActiveUser(email, "TEACHER", "Professor Teste");
        UUID teacherId = jdbcTemplate.queryForObject(
                "INSERT INTO teachers (user_id) VALUES (?) RETURNING id", UUID.class, userId);
        return new Account(userId, teacherId);
    }

    private Account insertGuardian(String email) {
        UUID userId = insertActiveUser(email, "GUARDIAN", "Responsavel Teste");
        UUID guardianId = jdbcTemplate.queryForObject(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel Teste', 'MOTHER', '(83) 99999-0000') RETURNING id",
                UUID.class,
                userId);
        return new Account(userId, guardianId);
    }

    private Account insertStudent(String email, String name, String status, LocalDate birthDate) {
        UUID userId = insertActiveUser(email, "STUDENT", name);
        UUID studentId = jdbcTemplate.queryForObject(
                "INSERT INTO students (user_id, birth_date, city, status) "
                        + "VALUES (?, ?, 'Esperança', ?) RETURNING id",
                UUID.class,
                userId,
                java.sql.Date.valueOf(birthDate),
                status);
        return new Account(userId, studentId);
    }

    private Account insertStudentInClass(String email, String name, String status, UUID schoolClassId) {
        Account student = insertStudent(email, name, status, minorBirthDate());
        jdbcTemplate.update(
                "INSERT INTO student_class_enrollments (student_id, school_class_id) VALUES (?, ?)",
                student.profileId(),
                schoolClassId);
        return student;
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

    private void assignTeacher(UUID teacherId, UUID schoolClassId) {
        jdbcTemplate.update(
                "INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject) "
                        + "VALUES (?, ?, 'Matemática')",
                teacherId,
                schoolClassId);
    }

    private void linkGuardian(UUID guardianId, UUID studentId) {
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)",
                studentId,
                guardianId);
    }

    private void authorizeGuardian(UUID studentId, UUID authorizedBy) {
        jdbcTemplate.update(
                "INSERT INTO guardian_access_authorizations (student_id, authorized_by) VALUES (?, ?)",
                studentId,
                authorizedBy);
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

    private JsonNode getJson(String path, String token) throws IOException, InterruptedException {
        HttpResponse<String> response = get(path, token);
        assertEquals(200, response.statusCode(), response.body());
        return objectMapper.readTree(response.body());
    }

    private HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private Set<UUID> studentIds(JsonNode page) {
        Set<UUID> ids = new HashSet<>();
        page.get("items").forEach(item -> ids.add(UUID.fromString(item.get("id").asText())));
        return ids;
    }

    private Set<UUID> itemIds(StudentPage page) {
        Set<UUID> ids = new HashSet<>();
        page.items().stream().map(StudentSummary::id).forEach(ids::add);
        return ids;
    }

    private String contentType(HttpResponse<String> response) {
        return response.headers().firstValue("Content-Type").orElse("");
    }

    private record Account(UUID userId, UUID profileId) {
    }

    /**
     * Registra os endpoints de prova da visibilidade de alunos.
     */
    @TestConfiguration(proxyBeanMethods = false)
    static class TestEndpoints {

        @Bean
        StudentVisibilityTestController studentVisibilityTestController(StudentVisibilityService visibility) {
            return new StudentVisibilityTestController(visibility);
        }
    }
}
