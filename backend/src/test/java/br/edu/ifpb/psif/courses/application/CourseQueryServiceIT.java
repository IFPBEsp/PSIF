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
import org.springframework.data.domain.Page;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Testes de integração da listagem de cursos com PostgreSQL real.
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

        Page<Course> firstPage = queryService.list(null, null, 0, 20, "code,asc");
        long statementsAfterFirstPage = stats.getPrepareStatementCount();
        Page<Course> secondPage = queryService.list(null, null, 1, 20, "code,asc");

        assertThat(firstPage.getContent()).hasSize(20);
        assertThat(firstPage.getNumber()).isZero();
        assertThat(firstPage.getSize()).isEqualTo(20);
        assertThat(firstPage.getTotalElements()).isEqualTo(25);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent().getFirst().getCode()).isEqualTo("C01");
        assertThat(firstPage.getContent().getLast().getCode()).isEqualTo("C20");
        assertThat(firstPage.getContent().getFirst().getCreatedBy().getName()).isEqualTo("Psicopedagoga Teste");
        assertThat(firstPage.getContent().getFirst().getUpdatedBy().getName()).isEqualTo("Psicopedagoga Teste");
        // Evita N+1: apenas o SELECT da página e o SELECT de contagem
        assertThat(statementsAfterFirstPage).isLessThanOrEqualTo(2L);

        assertThat(secondPage.getContent()).hasSize(5);
        assertThat(secondPage.getNumber()).isEqualTo(1);
        assertThat(secondPage.getTotalElements()).isEqualTo(25);
        assertThat(secondPage.getContent().getFirst().getCode()).isEqualTo("C21");
        assertThat(secondPage.getContent().getLast().getCode()).isEqualTo("C25");
    }

    @Test
    void shouldSearchIgnoringCaseAndAccentsAndTreatPercentAsLiteral() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        insertCourseWithAudit("TIN", "Técnico em Informática", 4, "ACTIVE", actorId, null);
        insertCourseWithAudit("TPG", "Técnico 100% Presencial", 3, "ACTIVE", actorId, null);
        insertCourseWithAudit("TAD", "Técnico em Administração", 3, "ACTIVE", actorId, null);

        Page<Course> byAccentlessName = queryService.list("tecnico em info", "ATIVOS", 0, 20, null);
        assertThat(byAccentlessName.getContent()).extracting(Course::getCode).containsExactly("TIN");

        Page<Course> byPercentLiteral = queryService.list("100%", "ATIVOS", 0, 20, null);
        assertThat(byPercentLiteral.getContent()).extracting(Course::getCode).containsExactly("TPG");
    }

    @Test
    void shouldFilterByStatusDefaultActiveInactiveAndAll() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        insertCourseWithAudit("ACT", "Curso Ativo", 3, "ACTIVE", actorId, null);
        insertCourseWithAudit("INA", "Curso Inativo", 3, "INACTIVE", actorId, null);

        List<String> defaultCodes = queryService.list(null, null, null, null, null)
                .getContent().stream().map(Course::getCode).toList();
        List<String> inactiveCodes = queryService.list(null, "INATIVOS", null, null, null)
                .getContent().stream().map(Course::getCode).toList();
        List<String> allCodes = queryService.list(null, "TODOS", null, null, null)
                .getContent().stream().map(Course::getCode).toList();

        assertThat(defaultCodes).containsExactly("ACT");
        assertThat(inactiveCodes).containsExactly("INA");
        assertThat(allCodes).containsExactly("ACT", "INA");
    }

    @Test
    void shouldRejectDisallowedSortFieldAndDescendingDirection() {
        assertThatThrownBy(() -> queryService.list(null, "ATIVOS", 0, 20, "name,asc"))
                .isInstanceOf(FieldValidationException.class)
                .satisfies(ex -> assertThat(((FieldValidationException) ex).getFields()).containsKey("sort"));

        assertThatThrownBy(() -> queryService.list(null, "ATIVOS", 0, 20, "code,desc"))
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
