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
import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.status.RecordStatus;

/**
 * Testes de integração das regras de cursos que dependem de turmas (RN-03 e RN-04) e da situação.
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
        Course created = commandService.create(new SaveCourseCommand("TIN", "Técnico em Informática", 4), actorId);
        DatabaseTestSupport.insertClass(jdbcTemplate, created.getId(), 2, 2026);
        DatabaseTestSupport.insertClass(jdbcTemplate, created.getId(), 3, 2026);
        jdbcTemplate.update(
                "INSERT INTO school_classes (course_id, grade, school_year, status) VALUES (?, 4, 2025, 'INACTIVE')",
                created.getId());

        assertThatThrownBy(() -> commandService.update(
                created.getId(), new SaveCourseCommand("TIN", "Técnico em Informática", 2), actorId))
                .isInstanceOf(BusinessRuleException.class)
                .satisfies(ex -> {
                    BusinessRuleException bre = (BusinessRuleException) ex;
                    assertThat(bre.getDetail()).isEqualTo(
                            "Este curso tem turma ativa na 3ª série. Informe pelo menos 3 séries ou inative a turma antes.");
                    assertThat(bre.getFields()).containsEntry("seriesCount", bre.getDetail());
                });

        Course updated = commandService.update(
                created.getId(), new SaveCourseCommand("TIN", "Técnico em Informática", 3), actorId);

        assertThat(updated.getSeriesCount()).isEqualTo(3);
    }

    @Test
    void shouldRejectInactivatingCourseWithActiveClassesAndAllowWhenNoneActive() {
        UUID creatorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "criadora@ifpb.edu.br");
        UUID editorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "editora@ifpb.edu.br");
        Course created = commandService.create(new SaveCourseCommand("TIN", "Técnico em Informática", 4), creatorId);
        UUID courseId = created.getId();
        Instant createdAt = created.getCreatedAt();
        UUID classId = DatabaseTestSupport.insertClass(jdbcTemplate, courseId, 2, 2026);

        assertThatThrownBy(() -> commandService.inactivate(courseId, editorId))
                .isInstanceOf(BusinessRuleException.class)
                .satisfies(ex -> {
                    BusinessRuleException bre = (BusinessRuleException) ex;
                    assertThat(bre.getDetail()).isEqualTo(
                            "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso.");
                    assertThat(bre.getFields()).isEmpty();
                });

        jdbcTemplate.update("UPDATE school_classes SET status = 'INACTIVE' WHERE id = ?", classId);

        Course inactivated = commandService.inactivate(courseId, editorId);
        Instant firstInactivatedAt = inactivated.getUpdatedAt();

        assertThat(inactivated.getStatus()).isEqualTo(RecordStatus.INACTIVE);
        assertThat(inactivated.getCreatedAt()).isEqualTo(createdAt);
        assertThat(inactivated.getCreatedBy().getId()).isEqualTo(creatorId);
        assertThat(inactivated.getUpdatedAt()).isNotNull();
        assertThat(inactivated.getUpdatedBy().getId()).isEqualTo(editorId);

        // Repetir inativação não altera updatedAt/updatedBy
        entityManager.clear();
        Course repeatedInactivate = commandService.inactivate(courseId, creatorId);
        assertThat(repeatedInactivate.getUpdatedAt()).isEqualTo(firstInactivatedAt);
        assertThat(repeatedInactivate.getUpdatedBy().getId()).isEqualTo(editorId);

        // Some de ATIVOS e aparece em INATIVOS e TODOS com o mesmo id e criação
        assertThat(queryService.list(null, "ATIVOS", 0, 20, null).getContent()).isEmpty();
        assertThat(queryService.list(null, "INATIVOS", 0, 20, null).getContent())
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(courseId);
                    assertThat(item.getCreatedAt()).isEqualTo(createdAt);
                });
        assertThat(queryService.list(null, "TODOS", 0, 20, null).getContent())
                .extracting(Course::getId)
                .containsExactly(courseId);

        // Reativar volta para ACTIVE e repetições não alteram auditoria
        Course reactivated = commandService.reactivate(courseId, creatorId);
        Instant reactivatedAt = reactivated.getUpdatedAt();
        assertThat(reactivated.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(reactivated.getUpdatedBy().getId()).isEqualTo(creatorId);

        entityManager.clear();
        Course repeatedReactivate = commandService.reactivate(courseId, editorId);
        assertThat(repeatedReactivate.getUpdatedAt()).isEqualTo(reactivatedAt);
        assertThat(repeatedReactivate.getUpdatedBy().getId()).isEqualTo(creatorId);
    }
}
