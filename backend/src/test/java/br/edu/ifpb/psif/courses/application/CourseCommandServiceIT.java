package br.edu.ifpb.psif.courses.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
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
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.status.RecordStatus;

/**
 * Testes de integração do cadastro e da edição de cursos com PostgreSQL real.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("production")
class CourseCommandServiceIT {

    @Autowired
    private CourseCommandService commandService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void cleanUpCommittedRows() {
        jdbcTemplate.update("DELETE FROM courses");
        jdbcTemplate.update("DELETE FROM users");
    }

    @Test
    @Transactional
    void shouldCreateCourseRecordingCreationAuditAndTrimmedFields() {
        UUID creatorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "criadora@ifpb.edu.br");

        Course created = commandService.create(
                new SaveCourseCommand("  TIN  ", "  Técnico em Informática  ", 4), creatorId);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getCode()).isEqualTo("TIN");
        assertThat(created.getName()).isEqualTo("Técnico em Informática");
        assertThat(created.getSeriesCount()).isEqualTo(4);
        assertThat(created.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(created.getCreatedAt()).isNotNull();
        assertThat(created.getCreatedBy().getId()).isEqualTo(creatorId);
        assertThat(created.getCreatedBy().getName()).isEqualTo("Psicopedagoga Teste");
        assertThat(created.getUpdatedAt()).isNull();
        assertThat(created.getUpdatedBy()).isNull();
    }

    @Test
    @Transactional
    void shouldUpdateCoursePreservingCreationAuditAndAllowingSameCodeAndName() {
        UUID creatorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "criadora@ifpb.edu.br");
        UUID editorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "editora@ifpb.edu.br");
        Course created = commandService.create(new SaveCourseCommand("TIN", "Técnico em Informática", 4), creatorId);
        entityManager.clear();

        Course updated = commandService.update(
                created.getId(), new SaveCourseCommand("TIN", "Técnico em Informática", 3), editorId);

        assertThat(updated.getId()).isEqualTo(created.getId());
        assertThat(updated.getSeriesCount()).isEqualTo(3);
        assertThat(updated.getCreatedAt()).isEqualTo(created.getCreatedAt());
        assertThat(updated.getCreatedBy().getId()).isEqualTo(creatorId);
        assertThat(updated.getUpdatedAt()).isNotNull();
        assertThat(updated.getUpdatedBy().getId()).isEqualTo(editorId);
    }

    @Test
    @Transactional
    void shouldRejectDuplicateCodeIgnoringCaseAndDuplicateNameIgnoringCaseAndAccent() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        commandService.create(new SaveCourseCommand("TIN", "Informática", 4), actorId);

        assertThatThrownBy(() -> commandService.create(new SaveCourseCommand("tin", "Outro Curso", 3), actorId))
                .isInstanceOf(ConflictException.class)
                .satisfies(ex -> assertThat(((ConflictException) ex).getFields())
                        .containsEntry("code", "Já existe um curso com esta sigla. Use outra sigla e salve de novo."));

        assertThatThrownBy(() -> commandService.create(new SaveCourseCommand("INF", "INFORMATICA", 3), actorId))
                .isInstanceOf(ConflictException.class)
                .satisfies(ex -> assertThat(((ConflictException) ex).getFields())
                        .containsEntry("name", "Já existe um curso com este nome. Use outro nome e salve de novo."));
    }

    @Test
    void shouldTranslateConcurrentUniqueIndexViolationToConflict409() throws Exception {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "concorrencia@ifpb.edu.br");
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                final int idx = i;
                tasks.add(() -> {
                    ready.countDown();
                    start.await();
                    try {
                        commandService.create(new SaveCourseCommand("TIN", "Curso Concorrente " + idx, 3), actorId);
                        return true;
                    } catch (ConflictException ex) {
                        assertThat(ex.getFields()).containsKey("code");
                        return false;
                    }
                });
            }

            List<Future<Boolean>> futures = tasks.stream().map(pool::submit).toList();
            ready.await();
            start.countDown();

            int successes = 0;
            int conflicts = 0;
            for (Future<Boolean> future : futures) {
                try {
                    if (future.get()) {
                        successes++;
                    } else {
                        conflicts++;
                    }
                } catch (ExecutionException ex) {
                    throw new AssertionError("Falha inesperada na concorrência", ex.getCause());
                }
            }

            assertThat(successes).isEqualTo(1);
            assertThat(conflicts).isEqualTo(1);
        }
    }
}
