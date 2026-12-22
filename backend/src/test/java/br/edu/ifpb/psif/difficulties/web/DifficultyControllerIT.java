package br.edu.ifpb.psif.difficulties.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRepository;
import br.edu.ifpb.psif.users.domain.UserRole;

/**
 * Testes de integração das rotas HTTP de dificuldades com MockMvc e PostgreSQL real.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false"
})
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("production")
class DifficultyControllerIT {

    private static final String UNKNOWN_ID = "70000000-0000-0000-0000-0000000000ff";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository users;

    @Autowired
    private SessionService sessions;

    private UUID actorId;
    private String authorization;

    @BeforeEach
    void setUpAuth() {
        actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        jdbcTemplate.update(
                "UPDATE users SET status = 'ACTIVE', first_access_completed_at = NOW() WHERE id = ?",
                actorId);
        User psychopedagogue = users.findById(actorId).orElseThrow();
        authorization = "Bearer " + sessions.create(psychopedagogue).accessToken();
    }

    @Test
    void shouldCreateConsultListUpdateInactivateAndReactivateDifficulty() throws Exception {
        String createBody = """
                {
                  "name": "Dislexia",
                  "type": "LEARNING_DIFFICULTY",
                  "description": "Dificuldade persistente na leitura e na escrita.",
                  "characteristics": "Troca letras parecidas.",
                  "moreInfo": ""
                }
                """;

        String responseBody = mockMvc.perform(post("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.name").value("Dislexia"))
                .andExpect(jsonPath("$.type").value("LEARNING_DIFFICULTY"))
                .andExpect(jsonPath("$.description").value("Dificuldade persistente na leitura e na escrita."))
                .andExpect(jsonPath("$.characteristics").value("Troca letras parecidas."))
                .andExpect(jsonPath("$.moreInfo", nullValue()))
                .andExpect(jsonPath("$.activeStudentCount").value(0))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdBy.id").value(actorId.toString()))
                .andExpect(jsonPath("$.updatedAt", nullValue()))
                .andExpect(jsonPath("$.updatedBy", nullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String difficultyId = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id");

        UUID activeStudent = DatabaseTestSupport.insertStudent(jdbcTemplate, "ativo@academico.ifpb.edu.br");
        UUID inactiveStudent = DatabaseTestSupport.insertStudent(jdbcTemplate, "inativo@academico.ifpb.edu.br");
        jdbcTemplate.update("UPDATE students SET status = 'INACTIVE' WHERE id = ?", inactiveStudent);
        jdbcTemplate.update(
                "INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)",
                activeStudent, UUID.fromString(difficultyId));
        jdbcTemplate.update(
                "INSERT INTO student_difficulties (student_id, difficulty_id) VALUES (?, ?)",
                inactiveStudent, UUID.fromString(difficultyId));

        mockMvc.perform(get("/difficulties/" + difficultyId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(difficultyId))
                .andExpect(jsonPath("$.activeStudentCount").value(1));

        mockMvc.perform(get("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("q", "disléxia")
                        .param("type", "LEARNING_DIFFICULTY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].activeStudentCount").value(1));

        mockMvc.perform(get("/difficulties/active")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(difficultyId));

        String updateBody = """
                {
                  "name": "Dislexia severa",
                  "type": "LEARNING_DIFFICULTY",
                  "description": "Descrição atualizada."
                }
                """;

        mockMvc.perform(put("/difficulties/" + difficultyId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Dislexia severa"))
                .andExpect(jsonPath("$.description").value("Descrição atualizada."))
                .andExpect(jsonPath("$.updatedBy.id").value(actorId.toString()));

        mockMvc.perform(post("/difficulties/" + difficultyId + "/inactivate")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"))
                .andExpect(jsonPath("$.activeStudentCount").value(1));

        mockMvc.perform(get("/difficulties/active")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("status", "INATIVOS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(difficultyId));

        mockMvc.perform(post("/difficulties/" + difficultyId + "/reactivate")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldReturn409IgnoringCaseAndAccentForDuplicateName() throws Exception {
        DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");

        mockMvc.perform(post("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"dislexia\",\"type\":\"LEARNING_DIFFICULTY\",\"description\":\"Desc\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.name")
                        .value("Já existe uma dificuldade com este nome. Use outro nome e salve de novo."));

        mockMvc.perform(post("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"disléxia\",\"type\":\"LEARNING_DIFFICULTY\",\"description\":\"Desc\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.name")
                        .value("Já existe uma dificuldade com este nome. Use outro nome e salve de novo."));
    }

    @Test
    void shouldReturn400WithFieldsWhenPayloadOrQueryParamsAreInvalid() throws Exception {
        String invalidBody = """
                {"name":"  ","type":"","description":"%s"}
                """.formatted("A".repeat(301));

        mockMvc.perform(post("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").value("Preencha o campo Nome para salvar a dificuldade."))
                .andExpect(jsonPath("$.fields.type").value("Preencha o campo Tipo para salvar a dificuldade."))
                .andExpect(jsonPath("$.fields.description")
                        .value("O campo O que é pode ter até 300 caracteres. Reduza o texto e salve de novo."));

        mockMvc.perform(get("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("type", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.type").exists());

        mockMvc.perform(get("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("sort", "type,desc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.sort").exists());
    }

    @Test
    void shouldPaginateTwentyPerPageOrderedByNameAscending() throws Exception {
        for (int i = 1; i <= 25; i++) {
            DatabaseTestSupport.insertDifficulty(jdbcTemplate, String.format("Dificuldade %02d", i));
        }

        mockMvc.perform(get("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.content", hasSize(20)))
                .andExpect(jsonPath("$.content[0].name").value("Dificuldade 01"))
                .andExpect(jsonPath("$.content[19].name").value("Dificuldade 20"));
    }

    @Test
    void shouldReturn404ForUnknownDifficultyAnd405ForDeletePreservingRecord() throws Exception {
        mockMvc.perform(get("/difficulties/" + UNKNOWN_ID)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Dificuldade não encontrada."));

        UUID difficultyId = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Dislexia");

        mockMvc.perform(delete("/difficulties/" + difficultyId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Método não permitido"));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM difficulties WHERE id = ?", Integer.class, difficultyId);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/difficulties"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/difficulties/active"))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"TEACHER", "STUDENT", "GUARDIAN"})
    void shouldReturn403WhenAuthenticatedUserLacksDifficultyPermissions(UserRole role) throws Exception {
        UUID roleUserId = insertActiveUserWithRoleLink(role);
        User roleUser = users.findById(roleUserId).orElseThrow();
        String token = "Bearer " + sessions.create(roleUser).accessToken();
        String body = "{\"name\":\"Dislexia\",\"type\":\"LEARNING_DIFFICULTY\",\"description\":\"Desc\"}";
        UUID active = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "TDAH");
        UUID inactive = DatabaseTestSupport.insertDifficulty(jdbcTemplate, "Discalculia");
        jdbcTemplate.update("UPDATE difficulties SET status = 'INACTIVE' WHERE id = ?", inactive);

        mockMvc.perform(get("/difficulties").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/difficulties/active").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/difficulties")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/difficulties/" + active).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/difficulties/" + active)
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/difficulties/" + active + "/inactivate").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/difficulties/" + inactive + "/reactivate").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isForbidden());

        assertThat(jdbcTemplate.queryForList("SELECT name || ' ' || status FROM difficulties", String.class))
                .containsExactlyInAnyOrder("TDAH ACTIVE", "Discalculia INACTIVE");
    }

    private UUID insertActiveUserWithRoleLink(UserRole role) {
        UUID userId = UUID.randomUUID();
        String suffix = userId.toString().substring(0, 8);
        jdbcTemplate.update(
                "INSERT INTO users (id, name, email, password_hash, role, status, first_access_completed_at) "
                        + "VALUES (?, ?, ?, 'hash', ?, 'ACTIVE', NOW())",
                userId, "Usuário " + role.name(), role.name().toLowerCase() + "." + suffix + "@ifpb.edu.br", role.name());

        switch (role) {
            case TEACHER -> jdbcTemplate.update(
                    "INSERT INTO teachers (user_id, status) VALUES (?, 'ACTIVE')", userId);
            case STUDENT -> jdbcTemplate.update(
                    "INSERT INTO students (user_id, birth_date, city, status) VALUES (?, ?, 'Esperanca', 'ACTIVE')",
                    userId, LocalDate.now().minusYears(16));
            case GUARDIAN -> {
                UUID studentUserId = UUID.randomUUID();
                jdbcTemplate.update(
                        "INSERT INTO users (id, name, email, password_hash, role, status, first_access_completed_at) "
                                + "VALUES (?, 'Aluno Vinculado', ?, 'hash', 'STUDENT', 'ACTIVE', NOW())",
                        studentUserId, "aluno." + suffix + "@ifpb.edu.br");
                UUID studentId = jdbcTemplate.queryForObject(
                        "INSERT INTO students (user_id, birth_date, city, status) "
                                + "VALUES (?, ?, 'Esperanca', 'ACTIVE') RETURNING id",
                        UUID.class, studentUserId, LocalDate.now().minusYears(15));
                UUID guardianId = jdbcTemplate.queryForObject(
                        "INSERT INTO guardians (user_id, name, relationship, phone) "
                                + "VALUES (?, 'Responsável Teste', 'MOTHER', '(83) 99999-0000') RETURNING id",
                        UUID.class, userId);
                jdbcTemplate.update(
                        "INSERT INTO student_guardians (student_id, guardian_id) VALUES (?, ?)",
                        studentId, guardianId);
            }
            default -> throw new IllegalArgumentException("Perfil não esperado no teste de 403: " + role);
        }

        return userId;
    }
}
