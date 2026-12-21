package br.edu.ifpb.psif.staff.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import br.edu.ifpb.psif.TestcontainersConfiguration;

import static br.edu.ifpb.psif.staff.StaffTestSupport.insertStaffMember;

/**
 * Testes de integração das rotas HTTP da equipe, com login real e PostgreSQL.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class StaffControllerIT {

    private static final String PASSWORD = "Senha@123";

    private static final String UNKNOWN_ID = "10000000-0000-0000-0000-0000000000ff";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient client = HttpClient.newHttpClient();

    private UUID anaId;
    private String anaToken;

    @BeforeEach
    void setUp() throws Exception {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM guardian_access_authorizations");
        jdbcTemplate.update("DELETE FROM student_guardians");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM guardians");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("UPDATE users SET created_by = NULL, updated_by = NULL");
        jdbcTemplate.update("DELETE FROM users");

        anaId = insertStaff("Ana Paula", "ana@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        anaToken = accessToken("ana@ifpb.edu.br");
    }

    @Test
    void shouldCreateConsultListUpdateInactivateAndReactivate() throws Exception {
        HttpResponse<String> created = send("POST", "/staff", anaToken, Map.of(
                "name", "Carla Mendes",
                "jobTitle", "Assistente estudantil",
                "email", "carla@ifpb.edu.br",
                "password", "provisoria1"));

        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.headers().firstValue("Cache-Control")).hasValueSatisfying(
                value -> assertThat(value).contains("no-store"));
        JsonNode body = json(created);
        String carlaId = body.get("member").get("id").asText();
        assertThat(created.headers().firstValue("Location")).contains("/staff/" + carlaId);
        assertThat(body.get("provisionalPassword").asText()).isEqualTo("provisoria1");
        assertThat(body.get("member").get("status").asText()).isEqualTo("AWAITING_FIRST_ACCESS");
        assertThat(body.get("member").get("createdBy").get("name").asText()).isEqualTo("Ana Paula");
        assertThat(body.get("member").has("password")).isFalse();

        HttpResponse<String> consulted = send("GET", "/staff/" + carlaId, anaToken, null);
        assertThat(consulted.statusCode()).isEqualTo(200);
        assertThat(consulted.body()).doesNotContain("provisoria1").doesNotContain("password");

        JsonNode page = json(send("GET", "/staff?q=carla", anaToken, null));
        assertThat(page.get("totalElements").asInt()).isEqualTo(1);

        JsonNode titles = json(send("GET", "/staff/job-titles", anaToken, null));
        assertThat(titles).extracting(JsonNode::asText).containsExactly("Assistente estudantil", "Psicopedagoga");

        HttpResponse<String> updated = send("PUT", "/staff/" + carlaId, anaToken, Map.of(
                "name", "Carla M.", "jobTitle", "Psicopedagoga", "email", "carla@ifpb.edu.br"));
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(json(updated).get("updatedBy").get("name").asText()).isEqualTo("Ana Paula");

        HttpResponse<String> inactivated = send("POST", "/staff/" + carlaId + "/inactivate", anaToken, null);
        assertThat(inactivated.statusCode()).isEqualTo(200);
        assertThat(json(inactivated).get("status").asText()).isEqualTo("INACTIVE");

        HttpResponse<String> reactivated = send("POST", "/staff/" + carlaId + "/reactivate", anaToken, null);
        assertThat(reactivated.statusCode()).isEqualTo(200);
        assertThat(json(reactivated).get("status").asText()).isEqualTo("AWAITING_FIRST_ACCESS");
    }

    @Test
    void shouldReturn400WithFieldsForInvalidPayloadAndListParams() throws Exception {
        HttpResponse<String> empty = send("POST", "/staff", anaToken,
                Map.of("name", " ", "jobTitle", "", "email", "", "password", ""));
        assertThat(empty.statusCode()).isEqualTo(400);
        JsonNode fields = json(empty).get("fields");
        assertThat(fields.get("name").asText()).isEqualTo("Preencha o campo Nome para salvar a pessoa.");
        assertThat(fields.get("jobTitle").asText()).isEqualTo("Preencha o campo Cargo para salvar a pessoa.");
        assertThat(fields.has("email")).isTrue();
        assertThat(fields.has("password")).isTrue();

        HttpResponse<String> outsideDomain = send("POST", "/staff", anaToken, Map.of(
                "name", "Pessoa", "jobTitle", "Psicopedagoga", "email", "pessoa@gmail.com", "password", "provisoria1"));
        assertThat(outsideDomain.statusCode()).isEqualTo(400);
        assertThat(json(outsideDomain).get("fields").get("email").asText())
                .isEqualTo("Use um e-mail institucional com o domínio @ifpb.edu.br.");

        HttpResponse<String> weakPassword = send("POST", "/staff", anaToken, Map.of(
                "name", "Pessoa", "jobTitle", "Psicopedagoga", "email", "pessoa@ifpb.edu.br", "password", "abc12"));
        assertThat(weakPassword.statusCode()).isEqualTo(400);
        assertThat(json(weakPassword).get("fields").has("password")).isTrue();

        assertThat(send("GET", "/staff?sort=email,asc", anaToken, null).statusCode()).isEqualTo(400);
        assertThat(send("GET", "/staff?status=OUTRO", anaToken, null).statusCode()).isEqualTo(400);
    }

    @Test
    void shouldReturn409ForEmailAlreadyUsed() throws Exception {
        HttpResponse<String> duplicate = send("POST", "/staff", anaToken, Map.of(
                "name", "Outra Ana", "jobTitle", "Psicopedagoga", "email", "ANA@ifpb.edu.br", "password", "provisoria1"));

        assertThat(duplicate.statusCode()).isEqualTo(409);
        assertThat(json(duplicate).get("fields").get("email").asText())
                .isEqualTo("Já existe uma conta com este e-mail. Use outro e-mail e salve de novo.");
    }

    @Test
    void shouldReturn422WithoutFieldsForSelfInactivationAndLastActivePerson() throws Exception {
        HttpResponse<String> self = send("POST", "/staff/" + anaId + "/inactivate", anaToken, null);
        assertThat(self.statusCode()).isEqualTo(422);
        assertThat(json(self).get("detail").asText())
                .isEqualTo("Você não pode inativar a própria conta. Peça a outra pessoa da equipe.");
        assertThat(json(self).has("fields")).isFalse();
        assertThat(statusOf(anaId)).isEqualTo("ACTIVE");
    }

    @Test
    void shouldReturn404ForUnknownIdOrOtherProfile() throws Exception {
        UUID teacherId = insertTeacher();

        assertThat(send("GET", "/staff/" + UNKNOWN_ID, anaToken, null).statusCode()).isEqualTo(404);
        assertThat(send("GET", "/staff/" + teacherId, anaToken, null).statusCode()).isEqualTo(404);
        assertThat(send("POST", "/staff/" + teacherId + "/inactivate", anaToken, null).statusCode()).isEqualTo(404);
    }

    @Test
    void shouldEndSessionOfInactivatedPersonAndBlockLoginUntilReactivated() throws Exception {
        UUID beatrizId = insertStaff("Beatriz", "beatriz@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        String beatrizToken = accessToken("beatriz@ifpb.edu.br");
        assertThat(send("GET", "/auth/me", beatrizToken, null).statusCode()).isEqualTo(200);

        assertThat(send("POST", "/staff/" + beatrizId + "/inactivate", anaToken, null).statusCode()).isEqualTo(200);

        HttpResponse<String> nextAction = send("GET", "/auth/me", beatrizToken, null);
        assertThat(nextAction.statusCode()).isEqualTo(401);
        assertThat(json(nextAction).get("type").asText()).isEqualTo("urn:psif:auth:account-disabled");
        assertThat(login("beatriz@ifpb.edu.br").statusCode()).isEqualTo(401);

        assertThat(send("POST", "/staff/" + beatrizId + "/reactivate", anaToken, null).statusCode()).isEqualTo(200);
        assertThat(login("beatriz@ifpb.edu.br").statusCode()).isEqualTo(200);
    }

    @Test
    void shouldGiveAssistantTheSamePermissionsAsPsychopedagogue() throws Exception {
        insertStaff("Carla", "carla@ifpb.edu.br", "Assistente estudantil", "ACTIVE");
        String assistantToken = accessToken("carla@ifpb.edu.br");

        JsonNode me = json(send("GET", "/auth/me", assistantToken, null));
        JsonNode anaMe = json(send("GET", "/auth/me", anaToken, null));
        assertThat(me.get("permissions")).isEqualTo(anaMe.get("permissions"));
        assertThat(send("GET", "/staff", assistantToken, null).statusCode()).isEqualTo(200);
    }

    @Test
    void shouldRefuseSelfPasswordResetInTheBackend() throws Exception {
        HttpResponse<String> response = send("POST", "/users/" + anaId + "/password-reset", anaToken, null);

        assertThat(response.statusCode()).isEqualTo(422);
    }

    @ParameterizedTest
    @ValueSource(strings = {"TEACHER", "STUDENT", "GUARDIAN"})
    void shouldReturn403ForOtherProfilesOnEveryRoute(String role) throws Exception {
        String token = accessToken(insertActiveUserOf(role));
        UUID beatrizId = insertStaff("Beatriz", "beatriz@ifpb.edu.br", "Psicopedagoga", "ACTIVE");
        Map<String, String> body = Map.of(
                "name", "X", "jobTitle", "Psicopedagoga", "email", "x@ifpb.edu.br", "password", "provisoria1");

        List<HttpResponse<String>> responses = List.of(
                send("GET", "/staff", token, null),
                send("GET", "/staff/job-titles", token, null),
                send("GET", "/staff/" + beatrizId, token, null),
                send("POST", "/staff", token, body),
                send("PUT", "/staff/" + beatrizId, token, body),
                send("POST", "/staff/" + beatrizId + "/inactivate", token, null),
                send("POST", "/staff/" + beatrizId + "/reactivate", token, null));

        assertThat(responses).allSatisfy(response -> assertThat(response.statusCode()).isEqualTo(403));
        assertThat(statusOf(beatrizId)).isEqualTo("ACTIVE");
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = 'x@ifpb.edu.br'", Integer.class)).isZero();
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        assertThat(send("GET", "/staff", null, null).statusCode()).isEqualTo(401);
    }

    private UUID insertStaff(String name, String email, String jobTitle, String status) {
        return insertStaffMember(jdbcTemplate, name, email, jobTitle, status, passwordEncoder.encode(PASSWORD));
    }

    private UUID insertTeacher() {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                        + "VALUES ('Professor', 'prof@ifpb.edu.br', 'hash', 'TEACHER', 'ACTIVE', now()) RETURNING id",
                UUID.class);
        jdbcTemplate.update("INSERT INTO teachers (user_id, status) VALUES (?, 'ACTIVE')", userId);
        return userId;
    }

    private String insertActiveUserOf(String role) {
        String email = role.toLowerCase() + "@" + ("STUDENT".equals(role) ? "academico.ifpb.edu.br" : "ifpb.edu.br");
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                        + "VALUES (?, ?, ?, ?, 'ACTIVE', now()) RETURNING id",
                UUID.class, "Usuário " + role, email, passwordEncoder.encode(PASSWORD), role);

        switch (role) {
            case "TEACHER" -> jdbcTemplate.update("INSERT INTO teachers (user_id, status) VALUES (?, 'ACTIVE')", userId);
            case "STUDENT" -> jdbcTemplate.update(
                    "INSERT INTO students (user_id, birth_date, city, status) VALUES (?, ?, 'Esperanca', 'ACTIVE')",
                    userId, LocalDate.now().minusYears(16));
            case "GUARDIAN" -> {
                UUID studentUserId = jdbcTemplate.queryForObject(
                        "INSERT INTO users (name, email, password_hash, role, status, first_access_completed_at) "
                                + "VALUES ('Aluno', 'aluno.vinculado@academico.ifpb.edu.br', 'hash', 'STUDENT', "
                                + "'ACTIVE', now()) RETURNING id",
                        UUID.class);
                UUID studentId = jdbcTemplate.queryForObject(
                        "INSERT INTO students (user_id, birth_date, city, status) "
                                + "VALUES (?, ?, 'Esperanca', 'ACTIVE') RETURNING id",
                        UUID.class, studentUserId, LocalDate.now().minusYears(15));
                UUID guardianId = jdbcTemplate.queryForObject(
                        "INSERT INTO guardians (user_id, name, relationship, phone) "
                                + "VALUES (?, 'Responsável', 'MOTHER', '(83) 99999-0000') RETURNING id",
                        UUID.class, userId);
                jdbcTemplate.update(
                        "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)", studentId, guardianId);
            }
            default -> throw new IllegalArgumentException(role);
        }

        return email;
    }

    private String statusOf(UUID id) {
        return jdbcTemplate.queryForObject("SELECT status FROM users WHERE id = ?", String.class, id);
    }

    private String accessToken(String email) throws IOException, InterruptedException {
        HttpResponse<String> response = login(email);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);
        return objectMapper.readTree(response.body()).get("accessToken").asText();
    }

    private HttpResponse<String> login(String email) throws IOException, InterruptedException {
        return send("POST", "/auth/login", null, Map.of("email", email, "password", PASSWORD));
    }

    private JsonNode json(HttpResponse<String> response) throws IOException {
        return objectMapper.readTree(response.body());
    }

    private HttpResponse<String> send(String method, String path, String token, Map<String, ?> body)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(
                                objectMapper.writeValueAsString(body), StandardCharsets.UTF_8));
        if (body != null) {
            builder.header("Content-Type", "application/json");
        }
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
