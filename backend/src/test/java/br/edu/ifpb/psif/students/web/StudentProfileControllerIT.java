package br.edu.ifpb.psif.students.web;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.AfterEach;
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
import br.edu.ifpb.psif.students.StudentTestData;
import br.edu.ifpb.psif.students.StudentTestData.Account;
import br.edu.ifpb.psif.users.domain.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração do perfil do aluno e do registro de impressão da ficha.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "psif.auth.jwt-secret=segredo-de-teste-com-no-minimo-32-bytes",
            "psif.auth.bootstrap.enabled=false"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class StudentProfileControllerIT {

    private static final String OWN_PROFILE = "/me/student-profile";

    private static final String[] HEADER_FIELDS =
            {"id", "name", "photoFileId", "schoolClass", "difficulties", "status"};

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

    private StudentTestData data;
    private UUID psychopedagogue;
    private Account teacher;
    private Account otherTeacher;
    private Account student;
    private Account guardian;
    private UUID currentClass;

    @BeforeEach
    void setUp() {
        data = new StudentTestData(jdbcTemplate);
        data.clean();
        psychopedagogue = data.psychopedagogue();
        teacher = data.teacher("professor@ifpb.edu.br");
        otherTeacher = data.teacher("outro.professor@ifpb.edu.br");
        student = data.student("joao@academico.ifpb.edu.br", "João Pedro Silva", "ACTIVE", data.minorBirthDate());
        guardian = data.guardian("maria@email.com", "Maria Silva");
        UUID course = data.course("TIN");
        currentClass = data.schoolClass(course, 2, 2026);
        data.assign(teacher.profileId(), currentClass);
        data.assign(otherTeacher.profileId(), data.schoolClass(course, 3, 2026));
        data.enrollInThePast(student.profileId(), data.schoolClass(course, 1, 2025), 400, 30);
        data.enroll(student.profileId(), currentClass);
        data.link(student.profileId(), guardian.profileId());
        data.linkInThePast(student.profileId(), data.guardianWithoutAccount("José Silva"), 300, 200);
        data.difficulty(student.profileId(), "Dislexia", "ACTIVE");
    }

    @AfterEach
    void cleanDatabase() {
        data.clean();
    }

    @Test
    void shouldGivePsychopedagogueTheWholeProfile() throws Exception {
        UUID photo = data.photo(student.profileId(), psychopedagogue);

        JsonNode body = getProfile(student, psychopedagogue);

        assertThat(body.propertyNames()).containsExactlyInAnyOrder(
                "view", "header", "age", "personalData", "guardians", "classHistory", "guardianHistory");
        assertThat(body.get("view").asText()).isEqualTo("PSYCHOPEDAGOGUE");
        assertThat(body.get("header").propertyNames()).containsExactlyInAnyOrder(HEADER_FIELDS);
        assertThat(body.get("header").get("photoFileId").asText()).isEqualTo(photo.toString());
        assertThat(body.get("header").get("schoolClass").get("grade").asInt()).isEqualTo(2);
        assertThat(body.get("age").asInt()).isEqualTo(16);
        assertThat(body.get("personalData").propertyNames()).containsExactlyInAnyOrder(
                "birthDate", "phone", "address", "city", "personalEmail", "academicEmail");
        assertThat(body.get("personalData").get("birthDate").asText()).isEqualTo(data.minorBirthDate().toString());
        assertThat(body.get("guardians").get(0).propertyNames()).containsExactlyInAnyOrder(
                "id", "name", "relationship", "phone", "email");
        assertThat(body.get("classHistory")).hasSize(1);
        assertThat(body.get("guardianHistory").get(0).get("guardian").get("name").asText()).isEqualTo("José Silva");
    }

    @Test
    void shouldGiveTeacherOnlyTheBasics() throws Exception {
        JsonNode body = getProfile(student, teacher.userId());

        assertThat(body.propertyNames()).containsExactlyInAnyOrder("view", "header");
        assertThat(body.get("view").asText()).isEqualTo("TEACHER");
        assertThat(body.get("header").propertyNames()).containsExactlyInAnyOrder(HEADER_FIELDS);
        assertThat(body.get("header").get("difficulties").get(0).propertyNames())
                .containsExactlyInAnyOrder("id", "name", "description");
        assertThat(body.toString()).doesNotContain(
                "birthDate", "phone", "address", "Email", "guardian", "Maria Silva", "reservad", "Rua das Flores");
    }

    @Test
    void shouldGiveStudentOwnDataWithoutHistory() throws Exception {
        JsonNode own = getJson(OWN_PROFILE, student.userId());

        assertThat(own.propertyNames())
                .containsExactlyInAnyOrder("view", "header", "age", "personalData", "guardians");
        assertThat(own.get("view").asText()).isEqualTo("STUDENT");
        assertThat(own.get("personalData").get("academicEmail").asText()).isEqualTo("joao@academico.ifpb.edu.br");
        assertThat(own.get("guardians").get(0).propertyNames())
                .containsExactlyInAnyOrder("name", "relationship", "phone");
        assertThat(own.toString()).doesNotContain("José Silva", "maria@email.com");
        assertThat(getProfile(student, student.userId())).isEqualTo(own);
    }

    @Test
    void shouldGiveGuardianStudentDataAndOnlyNamesOfGuardians() throws Exception {
        JsonNode body = getProfile(student, guardian.userId());

        assertThat(body.propertyNames())
                .containsExactlyInAnyOrder("view", "header", "age", "personalData", "guardians");
        assertThat(body.get("view").asText()).isEqualTo("GUARDIAN");
        assertThat(body.get("personalData").propertyNames()).containsExactlyInAnyOrder(
                "birthDate", "phone", "address", "city", "personalEmail");
        assertThat(body.get("guardians").get(0).propertyNames()).containsExactlyInAnyOrder("name", "relationship");
        assertThat(body.toString()).doesNotContain("99111-0001", "maria@email.com", "academico", "José Silva");
    }

    @Test
    void shouldHideInvisibleStudentLikeAMissingOne() throws Exception {
        Account inactive = data.student("ina@academico.ifpb.edu.br", "Inativo", "INACTIVE", data.minorBirthDate());
        data.enroll(inactive.profileId(), currentClass);
        data.link(inactive.profileId(), guardian.profileId());
        Account adult = data.student("maior@academico.ifpb.edu.br", "Maior", "ACTIVE", data.adultBirthDate());
        data.link(adult.profileId(), guardian.profileId());
        Account unrelated = data.student("solto@academico.ifpb.edu.br", "Solto", "ACTIVE", data.minorBirthDate());

        String missing = notFoundProblem(UUID.randomUUID(), guardian.userId());

        assertThat(notFoundProblem(inactive.profileId(), teacher.userId())).isEqualTo(missing);
        assertThat(notFoundProblem(inactive.profileId(), guardian.userId())).isEqualTo(missing);
        assertThat(notFoundProblem(adult.profileId(), guardian.userId())).isEqualTo(missing);
        assertThat(notFoundProblem(unrelated.profileId(), guardian.userId())).isEqualTo(missing);
        assertThat(notFoundProblem(student.profileId(), otherTeacher.userId())).isEqualTo(missing);
        assertThat(notFoundProblem(unrelated.profileId(), student.userId())).isEqualTo(missing);
    }

    @Test
    void shouldOpenInactiveForPsychopedagogueAndAdultWithAuthorization() throws Exception {
        Account inactive = data.student("ina@academico.ifpb.edu.br", "Inativo", "INACTIVE", data.minorBirthDate());
        Account adult = data.student("maior@academico.ifpb.edu.br", "Maior", "ACTIVE", data.adultBirthDate());
        data.link(adult.profileId(), guardian.profileId());
        data.authorizeGuardians(adult.profileId(), psychopedagogue);

        JsonNode body = getProfile(inactive, psychopedagogue);

        assertThat(body.get("header").get("status").asText()).isEqualTo("INACTIVE");
        assertThat(body.get("header").get("schoolClass").isNull()).isTrue();
        assertThat(body.get("header").get("photoFileId").isNull()).isTrue();
        assertThat(body.get("guardians")).isEmpty();
        assertThat(getProfile(adult, guardian.userId()).get("age").asInt()).isEqualTo(20);
    }

    @Test
    void shouldRequireSessionAndStudentRoleForOwnProfile() throws Exception {
        assertThat(send("GET", profilePath(student.profileId()), null).statusCode()).isEqualTo(401);
        assertThat(send("GET", OWN_PROFILE, null).statusCode()).isEqualTo(401);

        for (UUID userId : List.of(psychopedagogue, teacher.userId(), guardian.userId())) {
            assertThat(send("GET", OWN_PROFILE, userId).statusCode()).isEqualTo(403);
        }
    }

    @Test
    void shouldRegisterRecordPrint() throws Exception {
        HttpResponse<String> response = send("POST", printPath(student.profileId()), psychopedagogue);

        assertThat(response.statusCode()).as(response.body()).isEqualTo(201);
        assertThat(objectMapper.readTree(response.body()).propertyNames()).containsExactly("printedAt");
        assertThat(jdbcTemplate.queryForMap(
                "SELECT document_type, student_id, printed_by, printed_at > now() - interval '1 minute' AS recent "
                        + "FROM document_prints"))
                .containsEntry("document_type", "STUDENT_RECORD")
                .containsEntry("student_id", student.profileId())
                .containsEntry("printed_by", psychopedagogue)
                .containsEntry("recent", true);
    }

    @Test
    void shouldNotRegisterPrintWithoutPermissionOrStudent() throws Exception {
        for (UUID userId : List.of(teacher.userId(), student.userId(), guardian.userId())) {
            assertThat(send("POST", printPath(student.profileId()), userId).statusCode()).isEqualTo(403);
        }

        assertThat(send("POST", printPath(UUID.randomUUID()), psychopedagogue).statusCode()).isEqualTo(404);
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM document_prints", Long.class)).isZero();
    }

    private String notFoundProblem(UUID studentId, UUID userId) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", profilePath(studentId), userId);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(404);
        JsonNode problem = objectMapper.readTree(response.body());

        return problem.get("type") + "|" + problem.get("title") + "|" + problem.get("detail");
    }

    private JsonNode getProfile(Account target, UUID userId) throws IOException, InterruptedException {
        return getJson(profilePath(target.profileId()), userId);
    }

    private JsonNode getJson(String path, UUID userId) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", path, userId);
        assertThat(response.statusCode()).as(response.body()).isEqualTo(200);

        return objectMapper.readTree(response.body());
    }

    private String profilePath(UUID studentId) {
        return "/students/" + studentId + "/profile";
    }

    private String printPath(UUID studentId) {
        return "/students/" + studentId + "/record-prints";
    }

    private HttpResponse<String> send(String method, String path, UUID userId)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, HttpRequest.BodyPublishers.noBody());
        if (userId != null) {
            String token = sessions.create(users.findById(userId).orElseThrow()).accessToken();
            request.header("Authorization", "Bearer " + token);
        }

        return client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}
