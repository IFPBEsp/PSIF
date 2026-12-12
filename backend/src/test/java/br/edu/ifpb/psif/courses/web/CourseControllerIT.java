package br.edu.ifpb.psif.courses.web;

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
 * Testes de integração das rotas HTTP de cursos com MockMvc e PostgreSQL real.
 */
@SpringBootTest(properties = {
        "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
        "psif.auth.bootstrap.enabled=false"
})
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("production")
class CourseControllerIT {

    private static final String UNKNOWN_ID = "20000000-0000-0000-0000-0000000000ff";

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
    void shouldCreateConsultListUpdateInactivateAndReactivateCourse() throws Exception {
        String createBody = """
                {"code":"TIN","name":"Técnico em Informática","seriesCount":4}
                """;

        String responseBody = mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.code").value("TIN"))
                .andExpect(jsonPath("$.name").value("Técnico em Informática"))
                .andExpect(jsonPath("$.seriesCount").value(4))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdBy.id").value(actorId.toString()))
                .andExpect(jsonPath("$.createdBy.name").value("Psicopedagoga Teste"))
                .andExpect(jsonPath("$.updatedAt", nullValue()))
                .andExpect(jsonPath("$.updatedBy", nullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String courseId = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id");

        mockMvc.perform(get("/courses/" + courseId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseId))
                .andExpect(jsonPath("$.code").value("TIN"));

        mockMvc.perform(get("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("q", "tecnico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(courseId));

        String updateBody = """
                {"code":"TIN","name":"Técnico em Informática Integrado","seriesCount":3}
                """;

        mockMvc.perform(put("/courses/" + courseId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Técnico em Informática Integrado"))
                .andExpect(jsonPath("$.seriesCount").value(3))
                .andExpect(jsonPath("$.updatedBy.id").value(actorId.toString()));

        mockMvc.perform(post("/courses/" + courseId + "/inactivate")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        mockMvc.perform(post("/courses/" + courseId + "/reactivate")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldReturn400WithFieldsWhenPayloadOrQueryParamsAreInvalid() throws Exception {
        String invalidBody = """
                {"code":"","name":"   ","seriesCount":5}
                """;

        mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.code").value("Preencha o campo Sigla para salvar o curso."))
                .andExpect(jsonPath("$.fields.name").value("Preencha o campo Nome para salvar o curso."))
                .andExpect(jsonPath("$.fields.seriesCount")
                        .value("O número de séries deve ser de 1 a 4. Corrija e salve de novo."));

        mockMvc.perform(get("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("q", "a"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.q").value("Digite pelo menos 2 caracteres para pesquisar."));
    }

    @Test
    void shouldReturn409WithFieldWhenCodeOrNameDuplicatesExistingCourse() throws Exception {
        DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Técnico em Informática", 4);

        mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"tin\",\"name\":\"Outro Curso\",\"seriesCount\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.code")
                        .value("Já existe um curso com esta sigla. Use outra sigla e salve de novo."));

        mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"INF\",\"name\":\"TECNICO EM INFORMATICA\",\"seriesCount\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.fields.name")
                        .value("Já existe um curso com este nome. Use outro nome e salve de novo."));
    }

    @Test
    void shouldReturn422ForRn03AndRn04Violations() throws Exception {
        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Técnico em Informática", 4);
        DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 3, 2026);

        mockMvc.perform(post("/courses/" + courseId + "/inactivate")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail")
                        .value("Este curso tem turmas ativas. Inative as turmas antes de inativar o curso."))
                .andExpect(jsonPath("$.fields").doesNotExist());

        mockMvc.perform(put("/courses/" + courseId)
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"TIN\",\"name\":\"Técnico em Informática\",\"seriesCount\":2}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.fields.seriesCount").value(
                        "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes."));
    }

    @Test
    void shouldReturn404ForUnknownCourseAnd405ForDeletePreservingRecord() throws Exception {
        mockMvc.perform(get("/courses/" + UNKNOWN_ID)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Curso não encontrado."));

        UUID courseId = DatabaseTestSupport.insertCourse(jdbcTemplate, "TIN", "Técnico em Informática", 4);

        mockMvc.perform(delete("/courses/" + courseId)
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Método não permitido"));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM courses WHERE id = ?", Integer.class, courseId);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @EnumSource(value = UserRole.class, names = {"TEACHER", "STUDENT", "GUARDIAN"})
    void shouldReturn403WhenAuthenticatedUserLacksCoursePermissions(UserRole role) throws Exception {
        UUID roleUserId = insertActiveUserWithRoleLink(role);
        User roleUser = users.findById(roleUserId).orElseThrow();
        String token = "Bearer " + sessions.create(roleUser).accessToken();

        mockMvc.perform(post("/courses")
                        .header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"TIN\",\"name\":\"Técnico em Informática\",\"seriesCount\":4}"))
                .andExpect(status().isForbidden());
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
