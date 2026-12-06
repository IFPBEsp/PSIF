package br.edu.ifpb.psif.users.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.PasswordPolicy;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integracao da redefinicao de senha por terceiro.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class UserCredentialControllerIT {

    private static final String PASSWORD = "Senha@123";

    private static final String TYPED_PASSWORD = "Provisoria1";

    private static final String PROBLEM_JSON = "application/problem+json";

    private static final String SESSION_ENDED = "urn:psif:auth:session-ended";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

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
    void shouldResetPasswordReturningItOnceAndReturnTargetToFirstAccess() throws Exception {
        UUID psychologistId = insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        String psychologistToken = accessToken("psico@ifpb.edu.br");
        String targetToken = accessToken("professor@ifpb.edu.br");

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                psychologistToken);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        JsonNode body = objectMapper.readTree(response.body());
        assertThat(body.get("provisionalPassword").asText()).isEqualTo(TYPED_PASSWORD);

        Map<String, Object> stored = storedCredential(teacherId);
        assertThat(stored.get("password_hash")).isNotEqualTo(TYPED_PASSWORD);
        assertThat(passwordEncoder.matches(TYPED_PASSWORD, (String) stored.get("password_hash"))).isTrue();
        assertThat(stored.get("status")).isEqualTo("AWAITING_FIRST_ACCESS");
        assertThat(stored.get("first_access_completed_at")).isNull();

        HttpResponse<String> oldSession = get("/auth/me", targetToken);
        assertThat(oldSession.statusCode()).isEqualTo(401);
        assertThat(objectMapper.readTree(oldSession.body()).get("type").asText()).isEqualTo(SESSION_ENDED);

        HttpResponse<String> login = post(
                "/auth/login",
                Map.of("email", "professor@ifpb.edu.br", "password", TYPED_PASSWORD));
        assertThat(login.statusCode()).isEqualTo(200);

        HttpResponse<String> identity = get("/auth/me", psychologistToken);
        assertThat(identity.body()).doesNotContain(TYPED_PASSWORD);
    }

    @Test
    void shouldGeneratePasswordWhenBodyIsOmitted() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset", null, accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(200);
        String password = objectMapper.readTree(response.body()).get("provisionalPassword").asText();
        assertThat(PasswordPolicy.isValid(password)).isTrue();
        assertThat(password).hasSize(12);
        assertThat(storedCredential(teacherId).get("password_hash")).isNotEqualTo(password);
    }

    @Test
    void shouldRejectProfileWithoutPermissionWithoutSideEffect() throws Exception {
        insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        UUID targetId = insertUser("outro@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        String targetToken = accessToken("outro@ifpb.edu.br");
        Map<String, Object> before = storedCredential(targetId);

        HttpResponse<String> response = post(
                "/users/" + targetId + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                accessToken("professor@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith(PROBLEM_JSON);
        JsonNode problem = objectMapper.readTree(response.body());
        assertThat(problem.get("type").asText()).isEqualTo("urn:psif:auth:access-denied");
        assertThat(problem.get("title").asText()).isEqualTo("Acesso negado");
        assertThat(storedCredential(targetId)).isEqualTo(before);
        assertThat(get("/auth/me", targetToken).statusCode()).isEqualTo(200);
    }

    @Test
    void shouldRejectUnknownTarget() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");

        HttpResponse<String> response = post(
                "/users/" + UUID.randomUUID() + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith(PROBLEM_JSON);
    }

    @Test
    void shouldRejectInvalidTypedPasswordWithoutChangingCredential() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        Map<String, Object> before = storedCredential(teacherId);

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset",
                Map.of("password", "123"),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(422);
        JsonNode problem = objectMapper.readTree(response.body());
        assertThat(problem.get("title").asText()).isEqualTo("Regra de negócio violada");
        assertThat(problem.get("detail").asText())
                .isEqualTo("A senha deve ter no mínimo 8 caracteres, com letras e números.");
        assertThat(storedCredential(teacherId)).isEqualTo(before);
    }

    @Test
    void shouldAcceptTypedPasswordAtTheBcryptByteLimit() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        String password = "a1" + "x".repeat(70);

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset",
                Map.of("password", password),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(objectMapper.readTree(response.body()).get("provisionalPassword").asText())
                .isEqualTo(password);
    }

    @Test
    void shouldRejectTypedPasswordAboveTheBcryptByteLimit() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE", null);
        Map<String, Object> before = storedCredential(teacherId);

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset",
                Map.of("password", "a1" + "x".repeat(71)),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(422);
        JsonNode problem = objectMapper.readTree(response.body());
        assertThat(problem.get("title").asText()).isEqualTo("Regra de negócio violada");
        assertThat(problem.get("detail").asText()).isEqualTo("A senha deve ter no máximo 72 caracteres.");
        assertThat(storedCredential(teacherId)).isEqualTo(before);
    }

    @Test
    void shouldRejectInactiveTargetPreservingStatus() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID teacherId = insertUser("responsavel@email.com", "GUARDIAN", "INACTIVE", null);
        Map<String, Object> before = storedCredential(teacherId);

        HttpResponse<String> response = post(
                "/users/" + teacherId + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(objectMapper.readTree(response.body()).get("detail").asText())
                .isEqualTo("Reative a conta antes de redefinir a senha.");
        assertThat(storedCredential(teacherId)).isEqualTo(before);
    }

    @Test
    void shouldRejectSelfResetThroughThirdPartyFlow() throws Exception {
        UUID psychologistId = insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        Map<String, Object> before = storedCredential(psychologistId);
        String token = accessToken("psico@ifpb.edu.br");

        HttpResponse<String> response = post(
                "/users/" + psychologistId + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                token);

        assertThat(response.statusCode()).isEqualTo(422);
        assertThat(objectMapper.readTree(response.body()).get("detail").asText())
                .contains("Minha conta");
        assertThat(storedCredential(psychologistId)).isEqualTo(before);
        assertThat(get("/auth/me", token).statusCode()).isEqualTo(200);
    }

    @Test
    void shouldAllowPsychopedagogueToResetAnotherPsychopedagogue() throws Exception {
        insertUser("psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        UUID otherPsychologistId =
                insertUser("outra.psico@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE", "Psicopedagoga");
        String targetToken = accessToken("outra.psico@ifpb.edu.br");

        HttpResponse<String> response = post(
                "/users/" + otherPsychologistId + "/password-reset",
                Map.of("password", TYPED_PASSWORD),
                accessToken("psico@ifpb.edu.br"));

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(storedCredential(otherPsychologistId).get("status")).isEqualTo("AWAITING_FIRST_ACCESS");
        assertThat(get("/auth/me", targetToken).statusCode()).isEqualTo(401);
    }

    private Map<String, Object> storedCredential(UUID userId) {
        return jdbcTemplate.queryForMap(
                "SELECT password_hash, status, first_access_completed_at FROM users WHERE id = ?", userId);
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

        return userId;
    }

    private String accessToken(String email) throws IOException, InterruptedException {
        HttpResponse<String> response = post(
                "/auth/login", Map.of("email", email, "password", PASSWORD));

        assertThat(response.statusCode()).isEqualTo(200);
        return objectMapper.readTree(response.body()).get("accessToken").asText();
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
                .POST(body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(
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
