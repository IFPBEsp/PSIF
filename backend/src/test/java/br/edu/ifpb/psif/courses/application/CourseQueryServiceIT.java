package br.edu.ifpb.psif.courses.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.error.FieldValidationException;
import br.edu.ifpb.psif.shared.pagination.PageResponse;

/**
 * Testes de integração da listagem e consulta de cursos contra PostgreSQL real.
 */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class CourseQueryServiceIT {

    @Autowired
    private CourseQueryService queryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void shouldPaginate25CoursesInto20And5OrderedByCodeWithoutNPlusOne() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        for (int i = 25; i >= 1; i--) {
            String code = String.format("C%02d", i);
            insertCourseWithAudit(code, "Curso " + code, 3, "ACTIVE", actorId, actorId);
        }

        entityManager.flush();
        entityManager.clear();

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        PageResponse<CourseResponse> firstPage = queryService.list(null, null, 0, 20, "code,asc");
        long statementsAfterFirstPage = stats.getPrepareStatementCount();

        PageResponse<CourseResponse> secondPage = queryService.list(null, null, 1, 20, "code,asc");

        assertThat(firstPage.content()).hasSize(20);
        assertThat(firstPage.page()).isZero();
        assertThat(firstPage.size()).isEqualTo(20);
        assertThat(firstPage.totalElements()).isEqualTo(25);
        assertThat(firstPage.totalPages()).isEqualTo(2);
        assertThat(firstPage.content().getFirst().code()).isEqualTo("C01");
        assertThat(firstPage.content().getLast().code()).isEqualTo("C20");
        assertThat(firstPage.content().getFirst().createdBy().name()).isEqualTo("Psicopedagoga Teste");
        assertThat(firstPage.content().getFirst().updatedBy().name()).isEqualTo("Psicopedagoga Teste");

        // Evita N+1: apenas o SELECT da página e o SELECT de contagem
        assertThat(statementsAfterFirstPage).isLessThanOrEqualTo(2L);

        assertThat(secondPage.content()).hasSize(5);
        assertThat(secondPage.page()).isEqualTo(1);
        assertThat(secondPage.totalElements()).isEqualTo(25);
        assertThat(secondPage.content().getFirst().code()).isEqualTo("C21");
        assertThat(secondPage.content().getLast().code()).isEqualTo("C25");
    }

    @Test
    void shouldSearchIgnoringCaseAndAccentsAndTreatPercentAsLiteral() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        insertCourseWithAudit("TIN", "Técnico em Informática", 4, "ACTIVE", actorId, null);
        insertCourseWithAudit("TPG", "Técnico 100% Presencial", 3, "ACTIVE", actorId, null);
        insertCourseWithAudit("TAD", "Técnico em Administração", 3, "ACTIVE", actorId, null);

        PageResponse<CourseResponse> byAccentlessName = queryService.list("tecnico em info", "ATIVOS", 0, 20, null);
        assertThat(byAccentlessName.content()).extracting(CourseResponse::code).containsExactly("TIN");

        PageResponse<CourseResponse> byPercentLiteral = queryService.list("100%", "ATIVOS", 0, 20, null);
        assertThat(byPercentLiteral.content()).extracting(CourseResponse::code).containsExactly("TPG");
    }

    @Test
    void shouldFilterByStatusDefaultActiveInactiveAndAll() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        insertCourseWithAudit("ACT", "Curso Ativo", 3, "ACTIVE", actorId, null);
        insertCourseWithAudit("INA", "Curso Inativo", 3, "INACTIVE", actorId, null);

        List<String> defaultCodes = queryService.list(null, null, null, null, null)
                .content().stream().map(CourseResponse::code).toList();
        List<String> inactiveCodes = queryService.list(null, "INATIVOS", null, null, null)
                .content().stream().map(CourseResponse::code).toList();
        List<String> allCodes = queryService.list(null, "TODOS", null, null, null)
                .content().stream().map(CourseResponse::code).toList();

        assertThat(defaultCodes).containsExactly("ACT");
        assertThat(inactiveCodes).containsExactly("INA");
        assertThat(allCodes).containsExactly("ACT", "INA");
    }

    @Test
    void shouldRejectDisallowedSortField() {
        assertThatThrownBy(() -> queryService.list(null, "ATIVOS", 0, 20, "name,asc"))
                .isInstanceOf(FieldValidationException.class)
                .satisfies(ex -> assertThat(((FieldValidationException) ex).getFields()).containsKey("sort"));
    }

    private void insertCourseWithAudit(
            String code, String name, int seriesCount, String status, UUID createdBy, UUID updatedBy) {
        Timestamp updatedAt = updatedBy == null ? null : Timestamp.from(Instant.now());
        jdbcTemplate.update(
                "INSERT INTO courses (code, name, series_count, status, created_by, updated_at, updated_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                code, name, seriesCount, status, createdBy, updatedAt, updatedBy);
    }
}
