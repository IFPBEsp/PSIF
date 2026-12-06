package br.edu.ifpb.psif.auth.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.users.domain.Permission;
import br.edu.ifpb.psif.users.domain.RolePermissions;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integracao dos endpoints de autenticacao.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class AuthControllerIT {

    private static final String PASSWORD = "Senha@123";

    private static final String PROBLEM_JSON = "application/problem+json";

    private static final String INVALID_CREDENTIALS = "E-mail ou senha inválidos.";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private UserRepository userRepository;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM guardian_access_authorizations");
        jdbcTemplate.update("DELETE FROM student_guardians");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM guardians");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void shouldLoginAndReturnIdentityWithProfilePermissions() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");

        JsonNode session = login("psicopedagoga@ifpb.edu.br", PASSWORD);

        assertFalse(session.get("accessToken").asText().isBlank());
        assertFalse(session.get("refreshToken").asText().isBlank());
        assertEquals("Bearer", session.get("tokenType").asText());
        assertEquals(600, session.get("expiresInSeconds").asLong());

        HttpResponse<String> me = get("/auth/me", session.get("accessToken").asText());

        assertEquals(200, me.statusCode());
        JsonNode identity = objectMapper.readTree(me.body());
        assertEquals("psicopedagoga@ifpb.edu.br", identity.get("email").asText());
        assertEquals("PSYCHOPEDAGOGUE", identity.get("role").asText());
        assertEquals("Psicopedagoga", identity.get("jobTitle").asText());
        assertEquals("ACTIVE", identity.get("status").asText());
        assertTrue(identity.get("permissions").isArray());
        assertEquals(expectedPermissions(UserRole.PSYCHOPEDAGOGUE), permissionNames(identity));
        assertEquals(identity.get("permissions").size(), new HashSet<>(permissionNames(identity)).size());

        HttpResponse<String> repeated = get("/auth/me", session.get("accessToken").asText());
        assertEquals(permissionNames(identity), permissionNames(objectMapper.readTree(repeated.body())));
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void shouldReturnPermissionsOfEachActiveProfile(UserRole role) throws Exception {
        String email = role.name().toLowerCase() + "@ifpb.edu.br";
        UUID userId = insertUser(email, role.name(), "ACTIVE", role == UserRole.PSYCHOPEDAGOGUE ? "Psicopedagoga" : null);
        if (role == UserRole.GUARDIAN) {
            giveGuardianAccess(userId);
        }

        HttpResponse<String> me = get("/auth/me", accessTokenFor(email));

        assertEquals(200, me.statusCode());
        List<String> permissions = permissionNames(objectMapper.readTree(me.body()));
        assertEquals(expectedPermissions(role), permissions);
        assertEquals(permissions.size(), new HashSet<>(permissions).size());
    }

    @Test
    void shouldRejectWrongPasswordWithGenericMessage() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");

        HttpResponse<String> response = post("/auth/login", Map.of("email", "psicopedagoga@ifpb.edu.br", "password", "errada"));

        assertGenericFailure(response);
    }

    @Test
    void shouldRejectUnknownEmailWithSameGenericMessage() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");

        HttpResponse<String> response = post("/auth/login", Map.of("email", "ninguem@ifpb.edu.br", "password", PASSWORD));

        assertGenericFailure(response);
    }

    @Test
    void shouldRejectInactiveAccountWithSameGenericMessage() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "INACTIVE", "Psicopedagoga");

        HttpResponse<String> response = post("/auth/login", Map.of("email", "psicopedagoga@ifpb.edu.br", "password", PASSWORD));

        assertGenericFailure(response);
    }

    @Test
    void shouldRejectTeacherDeactivatedInProfileWithSameGenericMessage() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        jdbcTemplate.update("UPDATE teachers SET status = 'INACTIVE' WHERE user_id = ?", userId);

        HttpResponse<String> response =
                post("/auth/login", Map.of("email", "professor@ifpb.edu.br", "password", PASSWORD));

        assertGenericFailure(response);
    }

    @Test
    void shouldRejectStudentWithInactiveRecordWithSameGenericMessage() throws Exception {
        UUID userId = insertUser("aluno@academico.ifpb.edu.br", "STUDENT", "ACTIVE", null);
        jdbcTemplate.update("UPDATE students SET status = 'INACTIVE' WHERE user_id = ?", userId);

        HttpResponse<String> response =
                post("/auth/login", Map.of("email", "aluno@academico.ifpb.edu.br", "password", PASSWORD));

        assertGenericFailure(response);
    }

    @Test
    void shouldRejectGuardianWithoutEligibleStudentWithSameGenericMessage() throws Exception {
        UUID userId = insertUser("responsavel@email.com", "GUARDIAN", "ACTIVE", null);
        jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel', 'MOTHER', '(83) 99999-0000')",
                userId);

        HttpResponse<String> response = post("/auth/login", Map.of("email", "responsavel@email.com", "password", PASSWORD));

        assertGenericFailure(response);
    }

    @Test
    void shouldLoginPendingFirstAccessAndReportIt() throws Exception {
        insertUser("novo@ifpb.edu.br", "TEACHER", "AWAITING_FIRST_ACCESS", null);

        JsonNode session = login("novo@ifpb.edu.br", PASSWORD);

        HttpResponse<String> me = get("/auth/me", session.get("accessToken").asText());

        assertEquals(200, me.statusCode());
        JsonNode identity = objectMapper.readTree(me.body());
        assertEquals("AWAITING_FIRST_ACCESS", identity.get("status").asText());
        assertTrue(identity.get("permissions").isArray());
        assertEquals(0, identity.get("permissions").size());
    }

    @Test
    void shouldRotateRefreshTokenAndTolerateConcurrentRenewal() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        JsonNode session = login("psicopedagoga@ifpb.edu.br", PASSWORD);
        String originalRefreshToken = session.get("refreshToken").asText();

        HttpResponse<String> refreshed = post(
                "/auth/refresh", Map.of("refreshToken", originalRefreshToken));

        assertEquals(200, refreshed.statusCode());
        JsonNode renewed = objectMapper.readTree(refreshed.body());
        assertNotEquals(originalRefreshToken, renewed.get("refreshToken").asText());
        assertNotEquals(session.get("accessToken").asText(), renewed.get("accessToken").asText());
        assertEquals(7200, renewed.get("refreshExpiresInSeconds").asLong());

        HttpResponse<String> concurrent = post(
                "/auth/refresh", Map.of("refreshToken", originalRefreshToken));

        assertEquals(200, concurrent.statusCode());
        JsonNode tolerated = objectMapper.readTree(concurrent.body());
        assertTrue(tolerated.get("refreshToken").isNull());
        assertEquals(200, get("/auth/me", tolerated.get("accessToken").asText()).statusCode());

        jdbcTemplate.update(
                "UPDATE user_sessions SET previous_refresh_token_valid_until = now() - interval '1 second'");
        HttpResponse<String> reused = post(
                "/auth/refresh", Map.of("refreshToken", originalRefreshToken));

        assertEquals(401, reused.statusCode());
        assertEquals("urn:psif:auth:session-ended", objectMapper.readTree(reused.body()).get("type").asText());
    }

    @Test
    void shouldEndSessionOnLogout() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        JsonNode session = login("psicopedagoga@ifpb.edu.br", PASSWORD);
        String accessToken = session.get("accessToken").asText();

        HttpResponse<String> logout = post("/auth/logout", Map.of(), accessToken);

        assertEquals(204, logout.statusCode());
        HttpResponse<String> me = get("/auth/me", accessToken);
        assertEquals(401, me.statusCode());
        assertEquals("urn:psif:auth:session-ended", objectMapper.readTree(me.body()).get("type").asText());
    }

    @Test
    void shouldRevokeOtherSessionsKeepingTheCurrentOne() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        JsonNode current = login("psicopedagoga@ifpb.edu.br", PASSWORD);
        JsonNode other = login("psicopedagoga@ifpb.edu.br", PASSWORD);

        HttpResponse<String> response = post(
                "/auth/sessions/revoke-others", Map.of(), current.get("accessToken").asText());

        assertEquals(204, response.statusCode());
        assertEquals(200, get("/auth/me", current.get("accessToken").asText()).statusCode());

        HttpResponse<String> revokedSession = get("/auth/me", other.get("accessToken").asText());
        assertEquals(401, revokedSession.statusCode());
        assertEquals("urn:psif:auth:session-ended", objectMapper.readTree(revokedSession.body()).get("type").asText());
    }

    @Test
    void shouldAnswerNoContentWhenThereAreNoOtherSessions() throws Exception {
        insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        JsonNode current = login("psicopedagoga@ifpb.edu.br", PASSWORD);
        String accessToken = current.get("accessToken").asText();

        assertEquals(204, post("/auth/sessions/revoke-others", Map.of(), accessToken).statusCode());
        assertEquals(204, post("/auth/sessions/revoke-others", Map.of(), accessToken).statusCode());
        assertEquals(200, get("/auth/me", accessToken).statusCode());
    }

    @Test
    void shouldRejectRevokeOtherSessionsWithoutSession() throws Exception {
        HttpResponse<String> response = post("/auth/sessions/revoke-others", Map.of());

        assertEquals(401, response.statusCode());
        assertEquals("Não autenticado", objectMapper.readTree(response.body()).get("title").asText());
    }

    @Test
    void shouldValidateLoginPayload() throws Exception {
        HttpResponse<String> response = post("/auth/login", Map.of("email", "invalido", "password", ""));

        assertEquals(400, response.statusCode());
        JsonNode problem = objectMapper.readTree(response.body());
        assertEquals("Dados inválidos", problem.get("title").asText());
        assertTrue(problem.get("fields").has("email"));
        assertTrue(problem.get("fields").has("password"));
    }

    private void assertGenericFailure(HttpResponse<String> response) throws IOException {
        assertEquals(401, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith(PROBLEM_JSON));
        JsonNode problem = objectMapper.readTree(response.body());
        assertEquals("about:blank", problem.get("type").asText());
        assertEquals("Não autenticado", problem.get("title").asText());
        assertEquals(INVALID_CREDENTIALS, problem.get("detail").asText());
    }

    private JsonNode login(String email, String password) throws IOException, InterruptedException {
        HttpResponse<String> response = post("/auth/login", Map.of("email", email, "password", password));

        assertEquals(200, response.statusCode(), response.body());
        return objectMapper.readTree(response.body());
    }

    private void giveGuardianAccess(UUID guardianUserId) {
        UUID studentUserId = insertUser("aluno-vinculado@ifpb.edu.br", "STUDENT", "ACTIVE", null);
        UUID studentId = jdbcTemplate.queryForObject(
                "SELECT id FROM students WHERE user_id = ?", UUID.class, studentUserId);
        UUID guardianId = jdbcTemplate.queryForObject(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel', 'MOTHER', '(83) 99999-0000') RETURNING id",
                UUID.class,
                guardianUserId);
        jdbcTemplate.update(
                "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)",
                studentId,
                guardianId);
    }

    private String accessTokenFor(String email) {
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        return sessionService.create(user).accessToken();
    }

    private List<String> permissionNames(JsonNode identity) {
        List<String> names = new ArrayList<>();
        identity.get("permissions").forEach(node -> names.add(node.asText()));
        return names;
    }

    private List<String> expectedPermissions(UserRole role) {
        return RolePermissions.forRole(role).stream()
                .map(Permission::name)
                .toList();
    }

    private UUID insertUser(String email, String role, String status, String jobTitle) {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES ('Pessoa Teste', ?, ?, ?, ?, ?, "
                        + "CASE WHEN ? = 'ACTIVE' THEN now() ELSE NULL END) RETURNING id",
                UUID.class,
                email,
                passwordEncoder.encode(PASSWORD),
                role,
                jobTitle,
                status,
                status);

        if ("TEACHER".equals(role)) {
            jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", userId);
        }
        if ("STUDENT".equals(role)) {
            jdbcTemplate.update(
                    "INSERT INTO students (user_id, birth_date, city) "
                            + "VALUES (?, (current_date - INTERVAL '10 years')::date, 'Esperança')",
                    userId);
        }

        return userId;
    }

    private HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> post(String path, Map<String, ?> body) throws IOException, InterruptedException {
        return post(path, body, null);
    }

    private HttpResponse<String> post(String path, Map<String, ?> body, String token)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(body), StandardCharsets.UTF_8));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
