package br.edu.ifpb.psif.courses.application;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.courses.domain.ActiveClassGradeQuery;
import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.courses.infrastructure.CourseRepository;
import br.edu.ifpb.psif.courses.infrastructure.CourseSpecifications;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.error.UniqueViolationTranslator;

/**
 * Casos de uso de escrita de cursos: cadastrar, editar, inativar e reativar.
 * <p>
 * Devolve o curso do domínio com quem criou e quem editou já carregados; a conversão para a resposta da API
 * fica na camada de entrada.
 */
@Service
@Transactional
public class CourseCommandService {

    private static final String COURSE_NOT_FOUND = "Curso não encontrado.";
    private static final String DUPLICATE_CODE_MESSAGE =
            "Já existe um curso com esta sigla. Use outra sigla e salve de novo.";
    private static final String DUPLICATE_NAME_MESSAGE =
            "Já existe um curso com este nome. Use outro nome e salve de novo.";
    private static final String INACTIVATE_WITH_ACTIVE_CLASSES_MESSAGE =
            "Este curso tem turmas ativas. Inative as turmas antes de inativar o curso.";

    private static final UniqueViolationTranslator UNIQUE_VIOLATIONS = UniqueViolationTranslator.of(Map.of(
            "uk_courses_code", new UniqueViolationTranslator.FieldConflict("code", DUPLICATE_CODE_MESSAGE),
            "uk_courses_name", new UniqueViolationTranslator.FieldConflict("name", DUPLICATE_NAME_MESSAGE)));

    private final CourseRepository courseRepository;
    private final ActiveClassGradeQuery activeClassGradeQuery;
    private final EntityManager entityManager;
    private final Clock clock;

    /**
     * Cria o serviço de escrita de cursos.
     *
     * @param courseRepository acesso aos cursos
     * @param activeClassGradeQuery consulta da maior série com turma ativa
     * @param entityManager gerenciador de persistência
     * @param clock relógio usado na auditoria
     */
    public CourseCommandService(
            CourseRepository courseRepository,
            ActiveClassGradeQuery activeClassGradeQuery,
            EntityManager entityManager,
            Clock clock) {
        this.courseRepository = courseRepository;
        this.activeClassGradeQuery = activeClassGradeQuery;
        this.entityManager = entityManager;
        this.clock = clock;
    }

    /**
     * Cadastra um curso como Ativo.
     *
     * @param command dados do curso
     * @param actorId usuário que cadastra
     * @return o curso criado
     * @throws ConflictException quando a sigla ou o nome já existem
     */
    public Course create(SaveCourseCommand command, UUID actorId) {
        ensureUnique(command.code(), command.name(), null);

        Course course = Course.create(
                command.code(), command.name(), command.seriesCount(), actorId, Instant.now(clock));
        Course saved = saveAndFlushTranslatingConflict(course);
        entityManager.detach(saved);

        return reloadWithActors(saved.getId());
    }

    /**
     * Edita sigla, nome e número de séries de um curso, sem mudar a situação.
     *
     * @param id curso editado
     * @param command novos dados do curso
     * @param actorId usuário que edita
     * @return o curso atualizado
     * @throws ResourceNotFoundException quando o curso não existe
     * @throws ConflictException quando a sigla ou o nome já são de outro curso
     * @throws BusinessRuleException quando o número de séries fica menor que a maior série de turma ativa
     */
    public Course update(UUID id, SaveCourseCommand command, UUID actorId) {
        Course course = lockCourse(id);

        ensureUnique(command.code(), command.name(), id);
        ensureSeriesCountCompatibleWithActiveClasses(id, command.seriesCount());

        course.update(command.code(), command.name(), command.seriesCount(), actorId, Instant.now(clock));
        saveAndFlushTranslatingConflict(course);
        entityManager.detach(course);

        return reloadWithActors(id);
    }

    /**
     * Inativa um curso que não tem turmas ativas. Repetir a operação não muda nada.
     *
     * @param id curso inativado
     * @param actorId usuário que inativa
     * @return o curso Inativo
     * @throws ResourceNotFoundException quando o curso não existe
     * @throws BusinessRuleException quando o curso tem turmas ativas
     */
    public Course inactivate(UUID id, UUID actorId) {
        Course course = lockCourse(id);

        if (activeClassGradeQuery.findMaxActiveGradeByCourseId(id).isPresent()) {
            throw new BusinessRuleException(INACTIVATE_WITH_ACTIVE_CLASSES_MESSAGE);
        }

        if (course.inactivate(actorId, Instant.now(clock))) {
            courseRepository.saveAndFlush(course);
        }
        entityManager.detach(course);

        return reloadWithActors(id);
    }

    /**
     * Reativa um curso. Repetir a operação não muda nada.
     *
     * @param id curso reativado
     * @param actorId usuário que reativa
     * @return o curso Ativo
     * @throws ResourceNotFoundException quando o curso não existe
     */
    public Course reactivate(UUID id, UUID actorId) {
        Course course = lockCourse(id);

        if (course.reactivate(actorId, Instant.now(clock))) {
            courseRepository.saveAndFlush(course);
        }
        entityManager.detach(course);

        return reloadWithActors(id);
    }

    private Course lockCourse(UUID id) {
        return courseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }

    private void ensureSeriesCountCompatibleWithActiveClasses(UUID courseId, int requestedSeriesCount) {
        Optional<Integer> maxActiveGrade = activeClassGradeQuery.findMaxActiveGradeByCourseId(courseId);
        if (maxActiveGrade.isPresent() && requestedSeriesCount < maxActiveGrade.get()) {
            int grade = maxActiveGrade.get();
            String message = "Este curso tem turma ativa na " + grade + "ª série. Informe pelo menos "
                    + grade + " séries ou inative a turma antes.";
            throw new BusinessRuleException("seriesCount", message);
        }
    }

    private void ensureUnique(String code, String name, UUID excludeId) {
        if (courseRepository.exists(CourseSpecifications.codeEqualsIgnoringCase(code, excludeId))) {
            throw new ConflictException("code", DUPLICATE_CODE_MESSAGE);
        }
        if (courseRepository.exists(CourseSpecifications.nameEqualsIgnoringCaseAndAccent(name, excludeId))) {
            throw new ConflictException("name", DUPLICATE_NAME_MESSAGE);
        }
    }

    private Course saveAndFlushTranslatingConflict(Course course) {
        try {
            return courseRepository.saveAndFlush(course);
        } catch (DataIntegrityViolationException ex) {
            throw UNIQUE_VIOLATIONS.translate(ex);
        }
    }

    private Course reloadWithActors(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }
}
