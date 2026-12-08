package br.edu.ifpb.psif.auth.web;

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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import br.edu.ifpb.psif.TestcontainersConfiguration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de integracao do login de desenvolvimento no perfil dev.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
class AuthDevControllerIT {

    private static final UUID SEED_PSYCHOPEDAGOGUE = UUID.fromString("10000000-0000-0000-0000-000000000001");

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void shouldListSeedAccountsWithoutCredentials() throws Exception {
        HttpResponse<String> response = get("/auth/dev-users");

        assertEquals(200, response.statusCode());
        JsonNode accounts = objectMapper.readTree(response.body());
        assertTrue(accounts.isArray());
        assertTrue(accounts.size() >= 2);
        JsonNode account = find(accounts, "psicopedagoga@ifpb.edu.br");
        assertEquals("PSYCHOPEDAGOGUE", account.get("role").asText());
        assertFalse(account.has("password"));
        assertFalse(account.has("passwordHash"));
        assertFalse(response.body().contains("passwordHash"));
    }

    @Test
    void shouldLoginWithRealSessionFlow() throws Exception {
        HttpResponse<String> login = post("/auth/dev-login", Map.of("userId", SEED_PSYCHOPEDAGOGUE));

        assertEquals(200, login.statusCode(), login.body());
        JsonNode session = objectMapper.readTree(login.body());
        assertFalse(session.get("accessToken").asText().isBlank());
        assertFalse(session.get("refreshToken").asText().isBlank());

        HttpResponse<String> me = get("/auth/me", session.get("accessToken").asText());

        assertEquals(200, me.statusCode());
        assertEquals(
                "psicopedagoga@ifpb.edu.br", objectMapper.readTree(me.body()).get("email").asText());
    }

    @Test
    void shouldReturnNotFoundForUnknownAccount() throws Exception {
        HttpResponse<String> response = post("/auth/dev-login", Map.of("userId", UUID.randomUUID()));

        assertEquals(404, response.statusCode());
    }

    private JsonNode find(JsonNode accounts, String email) {
        for (JsonNode account : accounts) {
            if (email.equals(account.get("email").asText())) {
                return account;
            }
        }

        throw new AssertionError("Conta não encontrada: " + email);
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return get(path, null);
    }

    private HttpResponse<String> get(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path)).GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> post(String path, Map<String, ?> body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
