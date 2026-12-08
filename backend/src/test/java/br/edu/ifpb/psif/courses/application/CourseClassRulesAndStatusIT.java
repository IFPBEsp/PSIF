package br.edu.ifpb.psif.courses.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.DatabaseTestSupport;
import br.edu.ifpb.psif.TestcontainersConfiguration;
import br.edu.ifpb.psif.courses.web.CourseRequest;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;

/**
 * Testes de integração de RN-03, RN-04, inativação, reativação e visibilidade na listagem.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
@ActiveProfiles("production")
class CourseClassRulesAndStatusIT {

    @Autowired
    private CourseCommandService commandService;

    @Autowired
    private CourseQueryService queryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldRejectReducingSeriesCountBelowHighestActiveClassGradeAndAllowCompatibleReduction() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        CourseResponse created = commandService.create(
                new CourseRequest("TIN", "Técnico em Informática", 4), actorId);

        DatabaseTestSupport.insertClass(jdbcTemplate, created.id(), 2, 2026);
        DatabaseTestSupport.insertClass(jdbcTemplate, created.id(), 3, 2026);
        jdbcTemplate.update(
                "INSERT INTO school_classes (course_id, grade, school_year, status) VALUES (?, 4, 2025, 'INACTIVE')",
                created.id());

        assertThatThrownBy(() -> commandService.update(
                created.id(), new CourseRequest("TIN", "Técnico em Informática", 2), actorId))
                .isInstanceOf(BusinessRuleException.class)
                .satisfies(ex -> {
                    BusinessRuleException bre = (BusinessRuleException) ex;
                    assertThat(bre.getDetail()).isEqualTo(
                            "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes.");
                    assertThat(bre.getFields()).containsEntry("seriesCount", bre.getDetail());
                });

        CourseResponse updated = commandService.update(
                created.id(), new CourseRequest("TIN", "Técnico em Informática", 3), actorId);
        assertThat(updated.seriesCount()).isEqualTo(3);
    }

    @Test
    void shouldRejectInactivatingCourseWithActiveClassesAndAllowWhenNoneActive() {
        UUID creatorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "criadora@ifpb.edu.br");
        UUID editorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "editora@ifpb.edu.br");
        CourseResponse created = commandService.create(
                new CourseRequest("TIN", "Técnico em Informática", 4), creatorId);

        UUID classId = DatabaseTestSupport.insertClass(jdbcTemplate, created.id(), 2, 2026);

        assertThatThrownBy(() -> commandService.inactivate(created.id(), editorId))
                .isInstanceOf(BusinessRuleException.class)
                .satisfies(ex -> {
                    BusinessRuleException bre = (BusinessRuleException) ex;
                    assertThat(bre.getDetail()).isEqualTo(
                            "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso.");
                    assertThat(bre.getFields()).isEmpty();
                });

        jdbcTemplate.update("UPDATE school_classes SET status = 'INACTIVE' WHERE id = ?", classId);

        CourseResponse inactivated = commandService.inactivate(created.id(), editorId);
        Instant firstInactivatedAt = inactivated.updatedAt();
        assertThat(inactivated.status()).isEqualTo("INACTIVE");
        assertThat(inactivated.createdAt()).isEqualTo(created.createdAt());
        assertThat(inactivated.createdBy().id()).isEqualTo(creatorId);
        assertThat(inactivated.updatedAt()).isNotNull();
        assertThat(inactivated.updatedBy().id()).isEqualTo(editorId);

        // Repetir inativação não altera updatedAt/updatedBy
        entityManager.clear();
        CourseResponse repeatedInactivate = commandService.inactivate(created.id(), creatorId);
        assertThat(repeatedInactivate.updatedAt()).isEqualTo(firstInactivatedAt);
        assertThat(repeatedInactivate.updatedBy().id()).isEqualTo(editorId);

        // Some de ATIVOS e aparece em INATIVOS e TODOS com o mesmo id e criação
        assertThat(queryService.list(null, "ATIVOS", 0, 20, null).content()).isEmpty();
        assertThat(queryService.list(null, "INATIVOS", 0, 20, null).content())
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(created.id());
                    assertThat(item.createdAt()).isEqualTo(created.createdAt());
                });
        assertThat(queryService.list(null, "TODOS", 0, 20, null).content())
                .extracting(CourseResponse::id)
                .containsExactly(created.id());

        // Reativar volta para ACTIVE e repetições não alteram auditoria
        CourseResponse reactivated = commandService.reactivate(created.id(), creatorId);
        Instant reactivatedAt = reactivated.updatedAt();
        assertThat(reactivated.status()).isEqualTo("ACTIVE");
        assertThat(reactivated.updatedBy().id()).isEqualTo(creatorId);

        entityManager.clear();
        CourseResponse repeatedReactivate = commandService.reactivate(created.id(), editorId);
        assertThat(repeatedReactivate.updatedAt()).isEqualTo(reactivatedAt);
        assertThat(repeatedReactivate.updatedBy().id()).isEqualTo(creatorId);
    }
}
