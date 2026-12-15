package br.edu.ifpb.psif.files.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.AfterEach;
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

import br.edu.ifpb.psif.MinioTestcontainersConfiguration;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.files.application.FileOwnerPolicy;
import br.edu.ifpb.psif.files.domain.FileKind;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao do fluxo HTTP de arquivos, com PostgreSQL e MinIO reais.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import({
    TestcontainersConfiguration.class,
    MinioTestcontainersConfiguration.class,
    FileControllerIT.TestAttachmentsConfiguration.class
})
@ActiveProfiles("production")
class FileControllerIT {

    private static final String PHOTO = "STUDENT_PHOTO";
    private static final String ATTACHMENTS = "TEST_ATTACHMENTS";
    private static final String BOUNDARY = "psif-test-boundary";
    private static final String PROBLEM_JSON = "application/problem+json";

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 4, 5, 6};
    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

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

    private UUID psychopedagogue;

    @BeforeEach
    void setUp() {
        cleanDatabase();
        psychopedagogue = insertActiveUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "Ana Psicopedagoga");
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    @Test
    void shouldUploadListAndDownloadStudentPhoto() throws Exception {
        UUID student = studentId(insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste"));
        String token = accessToken(psychopedagogue);

        HttpResponse<String> uploaded = upload(token, PHOTO, student, "foto.png", PNG);

        assertThat(uploaded.statusCode()).as(uploaded.body()).isEqualTo(201);
        JsonNode file = objectMapper.readTree(uploaded.body());
        assertThat(file.propertyNames())
                .containsExactlyInAnyOrder("id", "name", "contentType", "sizeBytes", "uploadedAt", "uploadedByName");
        assertThat(file.get("contentType").asText()).isEqualTo("image/png");
        assertThat(file.get("uploadedByName").asText()).isEqualTo("Ana Psicopedagoga");

        HttpResponse<String> listed = list(token, PHOTO, student);
        assertThat(listed.statusCode()).isEqualTo(200);
        assertThat(objectMapper.readTree(listed.body())).hasSize(1);
        assertThat(listed.body()).doesNotContain("minio").doesNotContain("student_photo/").doesNotContain("9000");

        HttpResponse<byte[]> content = content(token, file.get("id").asText());
        assertThat(content.statusCode()).isEqualTo(200);
        assertThat(content.body()).isEqualTo(PNG);
        assertThat(content.headers().firstValue("Content-Type")).hasValue("image/png");
        assertThat(content.headers().firstValue("X-Content-Type-Options")).hasValue("nosniff");
        assertThat(content.headers().firstValue("Location")).isEmpty();
    }

    @Test
    void shouldReplaceStudentPhoto() throws Exception {
        UUID student = studentId(insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste"));
        String token = accessToken(psychopedagogue);
        String oldId = id(upload(token, PHOTO, student, "antiga.png", PNG));

        String newId = id(upload(token, PHOTO, student, "nova.jpg", JPEG));

        JsonNode listed = objectMapper.readTree(list(token, PHOTO, student).body());
        assertThat(listed).hasSize(1);
        assertThat(listed.get(0).get("id").asText()).isEqualTo(newId);
        assertThat(content(token, oldId).statusCode()).isEqualTo(404);
    }

    @Test
    void shouldRejectPdfAsPhotoWithPrdMessage() throws Exception {
        UUID student = studentId(insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste"));

        HttpResponse<String> response = upload(accessToken(psychopedagogue), PHOTO, student, "foto.png", PDF);

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(objectMapper.readTree(response.body()).get("detail").asText())
                .isEqualTo("A foto deve ser JPG ou PNG com até 5 MB. Escolha outro arquivo.");
        assertThat(count()).isZero();
    }

    @Test
    void shouldAnswerFileOfHiddenStudentAsNotFoundEvenWithDirectAddress() throws Exception {
        UUID studentUser = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste");
        UUID otherStudentUser = insertStudent("outro@academico.ifpb.edu.br", "Outro Aluno");
        UUID student = studentId(studentUser);
        String fileId = id(upload(accessToken(psychopedagogue), PHOTO, student, "foto.png", PNG));
        String otherToken = accessToken(otherStudentUser);

        HttpResponse<byte[]> hidden = content(otherToken, fileId);
        HttpResponse<byte[]> missing = content(otherToken, UUID.randomUUID().toString());

        assertThat(hidden.statusCode()).isEqualTo(404);
        assertThat(missing.statusCode()).isEqualTo(404);
        assertThat(detail(hidden)).isEqualTo(detail(missing));
        assertThat(list(otherToken, PHOTO, student).statusCode()).isEqualTo(404);
    }

    @Test
    void shouldLetStudentAndLinkedGuardianSeeThePhoto() throws Exception {
        UUID studentUser = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste");
        UUID student = studentId(studentUser);
        UUID guardian = insertGuardian("responsavel@email.com");
        linkGuardian(guardian, student);
        String fileId = id(upload(accessToken(psychopedagogue), PHOTO, student, "foto.png", PNG));

        assertThat(content(accessToken(studentUser), fileId).statusCode()).isEqualTo(200);
        assertThat(content(accessToken(guardian), fileId).statusCode()).isEqualTo(200);
    }

    @Test
    void shouldDenyStudentChangingOwnPhoto() throws Exception {
        UUID studentUser = insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste");
        UUID student = studentId(studentUser);
        String fileId = id(upload(accessToken(psychopedagogue), PHOTO, student, "foto.png", PNG));
        String studentToken = accessToken(studentUser);

        HttpResponse<String> uploadResponse = upload(studentToken, PHOTO, student, "minha.png", PNG);
        HttpResponse<String> deleteResponse = delete(studentToken, fileId);

        assertThat(uploadResponse.statusCode()).isEqualTo(403);
        assertThat(objectMapper.readTree(uploadResponse.body()).get("type").asText())
                .isEqualTo("urn:psif:auth:access-denied");
        assertThat(deleteResponse.statusCode()).isEqualTo(403);
        assertThat(count()).isEqualTo(1);
    }

    @Test
    void shouldHidePhotoFromTeacherWhoLostTheClass() throws Exception {
        UUID student = studentId(insertStudent("aluno@academico.ifpb.edu.br", "Aluno Teste"));
        UUID teacher = insertActiveUser("professor@ifpb.edu.br", "TEACHER", "Professor Teste");
        UUID teacherId = jdbcTemplate.queryForObject(
                "INSERT INTO teachers (user_id) VALUES (?) RETURNING id", UUID.class, teacher);
        UUID schoolClass = insertClass();
        jdbcTemplate.update("INSERT INTO student_class_enrollments (student_id, school_class_id) VALUES (?, ?)",
                student, schoolClass);
        jdbcTemplate.update(
                "INSERT INTO teacher_class_assignments (teacher_id, school_class_id, subject) VALUES (?, ?, 'Matemática')",
                teacherId, schoolClass);
        String fileId = id(upload(accessToken(psychopedagogue), PHOTO, student, "foto.png", PNG));
        String teacherToken = accessToken(teacher);
        assertThat(content(teacherToken, fileId).statusCode()).isEqualTo(200);

        jdbcTemplate.update("UPDATE teacher_class_assignments SET unlinked_at = now() WHERE teacher_id = ?", teacherId);

        assertThat(content(teacherToken, fileId).statusCode()).isEqualTo(404);
    }

    @Test
    void shouldRejectSixthAttachmentAndKeepTheFive() throws Exception {
        String token = accessToken(psychopedagogue);
        UUID owner = UUID.randomUUID();
        for (int index = 0; index < 5; index++) {
            assertThat(upload(token, ATTACHMENTS, owner, "anexo-" + index + ".pdf", PDF).statusCode()).isEqualTo(201);
        }

        HttpResponse<String> sixth = upload(token, ATTACHMENTS, owner, "sexto.pdf", PDF);

        assertThat(sixth.statusCode()).isEqualTo(422);
        assertThat(objectMapper.readTree(sixth.body()).get("detail").asText())
                .isEqualTo("Cada registro aceita até 5 anexos. Remova um anexo para enviar outro.");
        assertThat(objectMapper.readTree(list(token, ATTACHMENTS, owner).body())).hasSize(5);
    }

    @Test
    void shouldAcceptOnlyOneOfTwoSimultaneousUploadsAtTheLimit() throws Exception {
        String token = accessToken(psychopedagogue);
        UUID owner = UUID.randomUUID();
        for (int index = 0; index < 4; index++) {
            upload(token, ATTACHMENTS, owner, "anexo-" + index + ".pdf", PDF);
        }

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Callable<Integer> send = () -> upload(token, ATTACHMENTS, owner, "concorrente.pdf", PDF).statusCode();
            List<Future<Integer>> results = executor.invokeAll(List.of(send, send));
            for (Future<Integer> result : results) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).containsExactlyInAnyOrder(201, 422);
        assertThat(objectMapper.readTree(list(token, ATTACHMENTS, owner).body())).hasSize(5);
    }

    @Test
    void shouldRemoveAttachment() throws Exception {
        String token = accessToken(psychopedagogue);
        UUID owner = UUID.randomUUID();
        String fileId = id(upload(token, ATTACHMENTS, owner, "laudo.pdf", PDF));

        assertThat(delete(token, fileId).statusCode()).isEqualTo(204);

        assertThat(objectMapper.readTree(list(token, ATTACHMENTS, owner).body())).isEmpty();
        assertThat(content(token, fileId).statusCode()).isEqualTo(404);
    }

    @Test
    void shouldAnswerUnknownOwnerTypeAsNotFound() throws Exception {
        HttpResponse<String> response = upload(
                accessToken(psychopedagogue), "UNKNOWN_OWNER", UUID.randomUUID(), "laudo.pdf", PDF);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(count()).isZero();
    }

    @Test
    void shouldRejectUploadAboveServerLimit() throws Exception {
        byte[] large = Arrays.copyOf(PDF, 12 * 1024 * 1024);

        HttpResponse<String> response = upload(accessToken(psychopedagogue), ATTACHMENTS, UUID.randomUUID(), "grande.pdf", large);

        assertThat(response.statusCode()).isEqualTo(413);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith(PROBLEM_JSON);
        assertThat(count()).isZero();
    }

    @Test
    void shouldRequireSession() throws Exception {
        HttpResponse<String> response = list(null, PHOTO, UUID.randomUUID());

        assertThat(response.statusCode()).isEqualTo(401);
    }

    private HttpResponse<String> upload(String token, String ownerType, UUID ownerId, String name, byte[] content)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = request(token, "/files?ownerType=" + ownerType + "&ownerId=" + ownerId)
                .header("Content-Type", "multipart/form-data; boundary=" + BOUNDARY)
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipart(name, content)));

        return client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> list(String token, String ownerType, UUID ownerId)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = request(token, "/files?ownerType=" + ownerType + "&ownerId=" + ownerId).GET();

        return client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<byte[]> content(String token, String fileId) throws IOException, InterruptedException {
        return client.send(request(token, "/files/" + fileId + "/content").GET().build(),
                HttpResponse.BodyHandlers.ofByteArray());
    }

    private HttpResponse<String> delete(String token, String fileId) throws IOException, InterruptedException {
        return client.send(request(token, "/files/" + fileId).DELETE().build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpRequest.Builder request(String token, String path) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return request;
    }

    private static byte[] multipart(String name, byte[] content) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(("--" + BOUNDARY + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + name + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(content);
        body.write(("\r\n--" + BOUNDARY + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return body.toByteArray();
    }

    private String id(HttpResponse<String> response) throws IOException {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(201);
        return objectMapper.readTree(response.body()).get("id").asText();
    }

    private String detail(HttpResponse<byte[]> response) throws IOException {
        return objectMapper.readTree(response.body()).get("detail").asText();
    }

    private int count() {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM files", Integer.class);
    }

    private void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM files");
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

    private UUID insertStudent(String email, String name) {
        UUID userId = insertActiveUser(email, "STUDENT", name);
        jdbcTemplate.update(
                "INSERT INTO students (user_id, birth_date, city, status) VALUES (?, ?, 'Esperança', 'ACTIVE')",
                userId,
                Date.valueOf(LocalDate.now().minusYears(15)));
        return userId;
    }

    private UUID studentId(UUID studentUserId) {
        return jdbcTemplate.queryForObject("SELECT id FROM students WHERE user_id = ?", UUID.class, studentUserId);
    }

    private UUID insertGuardian(String email) {
        UUID userId = insertActiveUser(email, "GUARDIAN", "Responsavel Teste");
        jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel Teste', 'MOTHER', '(83) 99999-0000')",
                userId);
        return userId;
    }

    private void linkGuardian(UUID guardianUserId, UUID studentId) {
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) "
                        + "SELECT ?, g.id FROM guardians g WHERE g.user_id = ?",
                studentId,
                guardianUserId);
    }

    private UUID insertClass() {
        UUID course = jdbcTemplate.queryForObject(
                "INSERT INTO courses (code, name, series_count) VALUES ('TIN', 'Curso TIN', 4) RETURNING id",
                UUID.class);
        return jdbcTemplate.queryForObject(
                "INSERT INTO school_classes (course_id, grade, school_year) VALUES (?, 1, 2026) RETURNING id",
                UUID.class,
                course);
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

    private String accessToken(UUID userId) {
        return sessions.create(users.findById(userId).orElseThrow()).accessToken();
    }

    /**
     * Registra um tipo de dono de anexos usado só nos testes, ja que nenhuma tela da fase 1
     * registra anexos nesta change.
     */
    @TestConfiguration(proxyBeanMethods = false)
    static class TestAttachmentsConfiguration {

        @Bean
        FileOwnerPolicy testAttachmentsPolicy() {
            return new FileOwnerPolicy() {
                @Override
                public String type() {
                    return ATTACHMENTS;
                }

                @Override
                public FileKind kind() {
                    return FileKind.ATTACHMENT;
                }

                @Override
                public boolean canView(User user, UUID ownerId) {
                    return user.getRole() == UserRole.PSYCHOPEDAGOGUE;
                }

                @Override
                public boolean canManage(User user, UUID ownerId) {
                    return user.getRole() == UserRole.PSYCHOPEDAGOGUE;
                }
            };
        }
    }
}
