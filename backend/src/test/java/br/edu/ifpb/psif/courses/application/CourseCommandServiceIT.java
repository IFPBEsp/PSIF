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
import br.edu.ifpb.psif.courses.web.CourseRequest;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.error.ConflictException;

/**
 * Testes de integração do cadastro e edição de cursos contra PostgreSQL real.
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

        CourseResponse created = commandService.create(
                new CourseRequest("  TIN  ", "  Técnico em Informática  ", 4), creatorId);

        assertThat(created.id()).isNotNull();
        assertThat(created.code()).isEqualTo("TIN");
        assertThat(created.name()).isEqualTo("Técnico em Informática");
        assertThat(created.seriesCount()).isEqualTo(4);
        assertThat(created.status()).isEqualTo("ACTIVE");
        assertThat(created.createdAt()).isNotNull();
        assertThat(created.createdBy().id()).isEqualTo(creatorId);
        assertThat(created.createdBy().name()).isEqualTo("Psicopedagoga Teste");
        assertThat(created.updatedAt()).isNull();
        assertThat(created.updatedBy()).isNull();
    }

    @Test
    @Transactional
    void shouldUpdateCoursePreservingCreationAuditAndAllowingSameCodeAndName() {
        UUID creatorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "criadora@ifpb.edu.br");
        UUID editorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "editora@ifpb.edu.br");

        CourseResponse created = commandService.create(
                new CourseRequest("TIN", "Técnico em Informática", 4), creatorId);
        entityManager.clear();

        CourseResponse updated = commandService.update(
                created.id(), new CourseRequest("TIN", "Técnico em Informática", 3), editorId);

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.seriesCount()).isEqualTo(3);
        assertThat(updated.createdAt()).isEqualTo(created.createdAt());
        assertThat(updated.createdBy().id()).isEqualTo(creatorId);
        assertThat(updated.updatedAt()).isNotNull();
        assertThat(updated.updatedBy().id()).isEqualTo(editorId);
    }

    @Test
    @Transactional
    void shouldRejectDuplicateCodeIgnoringCaseAndDuplicateNameIgnoringCaseAndAccent() {
        UUID actorId = DatabaseTestSupport.insertPsychopedagogue(jdbcTemplate, "psico@ifpb.edu.br");
        commandService.create(new CourseRequest("TIN", "Informática", 4), actorId);

        assertThatThrownBy(() -> commandService.create(new CourseRequest("tin", "Outro Curso", 3), actorId))
                .isInstanceOf(ConflictException.class)
                .satisfies(ex -> assertThat(((ConflictException) ex).getFields())
                        .containsEntry("code", "Já existe um curso com esta sigla. Use outra sigla e salve de novo."));

        assertThatThrownBy(() -> commandService.create(new CourseRequest("INF", "INFORMATICA", 3), actorId))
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
                        commandService.create(new CourseRequest("TIN", "Curso Concorrente " + idx, 3), actorId);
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
