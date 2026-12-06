package br.edu.ifpb.psif.auth.infrastructure;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityManager;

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
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.auth.application.SessionTokens;
import br.edu.ifpb.psif.users.domain.Permission;
import br.edu.ifpb.psif.users.domain.RolePermissions;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.testsupport.SecurityTestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integracao da seguranca HTTP e da validacao de sessao no servidor.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import({TestcontainersConfiguration.class, SessionSecurityIT.TestEndpoints.class})
@ActiveProfiles("production")
class SessionSecurityIT {

    private static final String PROBLEM_JSON = "application/problem+json";

    private static final String SESSION_ENDED = "urn:psif:auth:session-ended";

    private static final String ACCOUNT_DISABLED = "urn:psif:auth:account-disabled";

    private static final String FIRST_ACCESS_REQUIRED = "urn:psif:auth:first-access-required";

    @LocalServerPort
    private int port;

    @Autowired
    private SessionService sessions;

    @Autowired
    private UserRepository users;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SecurityTestController securityTestController;

    private final HttpClient client = HttpClient.newHttpClient();

    @BeforeEach
    void cleanDatabase() {
        securityTestController.resetPermissionInvocations();
        jdbcTemplate.update("DELETE FROM user_sessions");
        jdbcTemplate.update("DELETE FROM guardian_access_authorizations");
        jdbcTemplate.update("DELETE FROM student_guardians");
        jdbcTemplate.update("DELETE FROM students");
        jdbcTemplate.update("DELETE FROM guardians");
        jdbcTemplate.update("DELETE FROM teachers");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        HttpResponse<String> response = get("/test/business", null);

        assertEquals(401, response.statusCode());
        assertTrue(contentType(response).startsWith(PROBLEM_JSON));
        assertProblem(response.body(), "about:blank", "Não autenticado");
    }

    @Test
    void shouldRejectMalformedToken() throws Exception {
        HttpResponse<String> response = get("/test/business", "token-invalido");

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), "about:blank", "Não autenticado");
    }

    @Test
    void shouldRejectExpiredAccessToken() throws Exception {
        String expired = expiredToken();

        HttpResponse<String> response = get("/test/business", expired);

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), "about:blank", "Não autenticado");
    }

    @Test
    void shouldAuthenticateValidSession() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(200, response.statusCode());
        assertEquals(userId.toString(), objectMapper.readTree(response.body()).get("userId").asText());
    }

    @Test
    void shouldPublishRoleAndPermissionAuthorities() throws Exception {
        UUID userId = insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/auth/test-authorities", tokens.accessToken());

        assertEquals(200, response.statusCode());
        List<String> authorities = authorities(response.body());
        List<String> expected = new ArrayList<>();
        expected.add("ROLE_PSYCHOPEDAGOGUE");
        RolePermissions.forRole(UserRole.PSYCHOPEDAGOGUE).stream()
                .map(Permission::name)
                .forEach(expected::add);

        assertEquals(expected.stream().sorted().toList(), authorities);
    }

    @Test
    void shouldNotPublishPermissionsForPendingFirstAccess() throws Exception {
        UUID userId = insertUser("novo@ifpb.edu.br", "TEACHER", "AWAITING_FIRST_ACCESS");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/auth/test-authorities", tokens.accessToken());

        assertEquals(200, response.statusCode());
        assertEquals(List.of("ROLE_TEACHER"), authorities(response.body()));
    }

    @Test
    void shouldAllowOperationWhenProfileHasPermission() throws Exception {
        UUID userId = insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/test/permission", tokens.accessToken());

        assertEquals(200, response.statusCode());
        assertEquals(1, securityTestController.permissionInvocations());
    }

    @Test
    void shouldDenyOperationWithoutPermissionAndWithoutSideEffect() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/test/permission", tokens.accessToken());

        assertEquals(403, response.statusCode());
        assertTrue(contentType(response).startsWith(PROBLEM_JSON));
        JsonNode problem = objectMapper.readTree(response.body());
        assertEquals("urn:psif:auth:access-denied", problem.get("type").asText());
        assertEquals("Acesso negado", problem.get("title").asText());
        assertEquals("Você não tem acesso a esta tela.", problem.get("detail").asText());
        assertEquals(0, securityTestController.permissionInvocations());
    }

    @Test
    void shouldRejectUnauthenticatedOperationBeforeCheckingPermission() throws Exception {
        HttpResponse<String> response = get("/test/permission", null);

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), "about:blank", "Não autenticado");
        assertEquals(0, securityTestController.permissionInvocations());
    }

    @Test
    void shouldReportSessionEndedAfterLogout() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        sessions.logout(tokens.sessionId());
        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), SESSION_ENDED, "Sessão encerrada");
    }

    @Test
    void shouldReportSessionEndedAfterInactivity() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        jdbcTemplate.update(
                "UPDATE user_sessions SET last_activity_at = now() - interval '2 hours 1 minute' WHERE id = ?",
                tokens.sessionId());
        entityManager.clear();
        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), SESSION_ENDED, "Sessão encerrada");
    }

    @Test
    void shouldReportAccountDisabledForInactiveUser() throws Exception {
        UUID userId = insertUser("psicopedagoga@ifpb.edu.br", "PSYCHOPEDAGOGUE", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        jdbcTemplate.update("UPDATE users SET status = 'INACTIVE' WHERE id = ?", userId);
        entityManager.clear();
        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), ACCOUNT_DISABLED, "Acesso desativado");

        HttpResponse<String> repeated = get("/test/business", tokens.accessToken());

        assertEquals(401, repeated.statusCode());
        assertProblem(repeated.body(), ACCOUNT_DISABLED, "Acesso desativado");
    }

    @Test
    void shouldReportAccountDisabledForTeacherDeactivatedInProfile() throws Exception {
        UUID userId = insertUser("professor@ifpb.edu.br", "TEACHER", "ACTIVE");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        jdbcTemplate.update("UPDATE teachers SET status = 'INACTIVE' WHERE user_id = ?", userId);
        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), ACCOUNT_DISABLED, "Acesso desativado");
    }

    @Test
    void shouldReportAccountDisabledForStudentWithInactiveRecord() throws Exception {
        UUID userId = insertUser("aluno@academico.ifpb.edu.br", "STUDENT", "ACTIVE");
        jdbcTemplate.update(
                "INSERT INTO students (user_id, birth_date, city) "
                        + "VALUES (?, (current_date - INTERVAL '16 years')::date, 'Esperança')",
                userId);
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        jdbcTemplate.update("UPDATE students SET status = 'INACTIVE' WHERE user_id = ?", userId);
        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), ACCOUNT_DISABLED, "Acesso desativado");
    }

    @Test
    void shouldReportAccountDisabledForGuardianWithoutEligibleStudent() throws Exception {
        UUID userId = insertUser("responsavel@email.com", "GUARDIAN", "ACTIVE");
        jdbcTemplate.update(
                "INSERT INTO guardians (user_id, name, relationship, phone) "
                        + "VALUES (?, 'Responsavel', 'MOTHER', '(83) 99999-0000')",
                userId);
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(401, response.statusCode());
        assertProblem(response.body(), ACCOUNT_DISABLED, "Acesso desativado");
    }

    @Test
    void shouldBlockBusinessRouteForPendingFirstAccess() throws Exception {
        UUID userId = insertUser("novo@ifpb.edu.br", "TEACHER", "AWAITING_FIRST_ACCESS");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/test/business", tokens.accessToken());

        assertEquals(403, response.statusCode());
        assertProblem(response.body(), FIRST_ACCESS_REQUIRED, "Primeiro acesso pendente");
    }

    @Test
    void shouldAllowIdentityRouteForPendingFirstAccess() throws Exception {
        UUID userId = insertUser("novo@ifpb.edu.br", "TEACHER", "AWAITING_FIRST_ACCESS");
        SessionTokens tokens = sessions.create(users.findById(userId).orElseThrow());

        HttpResponse<String> response = get("/auth/test-identity", tokens.accessToken());

        assertEquals(200, response.statusCode());
    }

    private UUID insertUser(String email, String role, String status) {
        UUID userId = jdbcTemplate.queryForObject(
                "INSERT INTO users (name, email, password_hash, role, job_title, status, first_access_completed_at) "
                        + "VALUES ('Pessoa Teste', ?, '{bcrypt}hash', ?, ?, ?, "
                        + "CASE WHEN ? = 'ACTIVE' THEN now() ELSE NULL END) RETURNING id",
                UUID.class,
                email,
                role,
                "PSYCHOPEDAGOGUE".equals(role) ? "Psicopedagoga" : null,
                status,
                status);

        if ("TEACHER".equals(role)) {
            jdbcTemplate.update("INSERT INTO teachers (user_id) VALUES (?)", userId);
        }

        return userId;
    }

    private String expiredToken() {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(UUID.randomUUID().toString())
                .claim("sid", UUID.randomUUID().toString())
                .issuedAt(now.minusSeconds(3600))
                .expiresAt(now.minusSeconds(1800))
                .build();

        return jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private String contentType(HttpResponse<String> response) {
        return response.headers().firstValue("Content-Type").orElse("");
    }

    private List<String> authorities(String body) throws IOException {
        List<String> names = new ArrayList<>();
        objectMapper.readTree(body).get("authorities").forEach(node -> names.add(node.asText()));
        return names;
    }

    private void assertProblem(String body, String type, String title) throws IOException {
        JsonNode problem = objectMapper.readTree(body);
        assertEquals(type, problem.get("type").asText());
        assertEquals(title, problem.get("title").asText());
        assertTrue(problem.hasNonNull("detail"));
    }

    /**
     * Registra os endpoints de teste usados para exercitar a cadeia de segurança.
     */
    @TestConfiguration(proxyBeanMethods = false)
    static class TestEndpoints {

        @Bean
        SecurityTestController securityTestController() {
            return new SecurityTestController();
        }
    }
}
