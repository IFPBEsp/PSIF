package br.edu.ifpb.psif.courses.application;

import java.time.Clock;
import java.time.Instant;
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
import br.edu.ifpb.psif.courses.web.CourseRequest;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.error.BusinessRuleException;
import br.edu.ifpb.psif.shared.error.ConflictException;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;

/**
 * Caso de uso de cadastro, edição, inativação e reativação de cursos (T20).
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
    private static final String CODE_INDEX_NAME = "uk_courses_code";
    private static final String NAME_INDEX_NAME = "uk_courses_name";

    private final CourseRepository courseRepository;
    private final ActiveClassGradeQuery activeClassGradeQuery;
    private final EntityManager entityManager;
    private final Clock clock;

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
     * Cadastra um curso ativo e registra a auditoria de criação.
     *
     * @param request dados validados da requisição
     * @param actorId identificador do usuário autenticado
     * @return curso cadastrado com autores carregados
     */
    public CourseResponse create(CourseRequest request, UUID actorId) {
        String code = request.trimmedCode();
        String name = request.trimmedName();
        ensureUnique(code, name, null);

        Course course = Course.create(code, name, request.seriesCount(), actorId, Instant.now(clock));
        Course saved = saveAndFlushTranslatingConflict(course);
        entityManager.detach(saved);
        return reloadWithActors(saved.getId());
    }

    /**
     * Edita sigla, nome e número de séries de um curso existente, mantendo a situação atual
     * e respeitando a maior série das turmas ativas (RN-04).
     *
     * @param id identificador do curso
     * @param request dados validados da requisição
     * @param actorId identificador do usuário autenticado
     * @return curso atualizado com autores carregados
     */
    public CourseResponse update(UUID id, CourseRequest request, UUID actorId) {
        Course course = courseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));

        String code = request.trimmedCode();
        String name = request.trimmedName();
        ensureUnique(code, name, id);
        ensureSeriesCountCompatibleWithActiveClasses(id, request.seriesCount());

        course.update(code, name, request.seriesCount(), actorId, Instant.now(clock));
        saveAndFlushTranslatingConflict(course);
        entityManager.detach(course);
        return reloadWithActors(id);
    }

    /**
     * Inativa um curso que não possui turmas ativas (RN-03). Repetir a operação não altera o registro.
     *
     * @param id identificador do curso
     * @param actorId identificador do usuário autenticado
     * @return curso inativo com autores carregados
     */
    public CourseResponse inactivate(UUID id, UUID actorId) {
        Course course = courseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));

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
     * Reativa um curso inativo. Repetir a operação não altera o registro.
     *
     * @param id identificador do curso
     * @param actorId identificador do usuário autenticado
     * @return curso ativo com autores carregados
     */
    public CourseResponse reactivate(UUID id, UUID actorId) {
        Course course = courseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));

        if (course.reactivate(actorId, Instant.now(clock))) {
            courseRepository.saveAndFlush(course);
        }
        entityManager.detach(course);
        return reloadWithActors(id);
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
            throw translateConstraintViolation(ex);
        }
    }

    private RuntimeException translateConstraintViolation(DataIntegrityViolationException ex) {
        String details = collectMessages(ex);
        if (details.contains(CODE_INDEX_NAME)) {
            return new ConflictException("code", DUPLICATE_CODE_MESSAGE);
        }
        if (details.contains(NAME_INDEX_NAME)) {
            return new ConflictException("name", DUPLICATE_NAME_MESSAGE);
        }
        return ex;
    }

    private static String collectMessages(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            if (current.getMessage() != null) {
                sb.append(current.getMessage().toLowerCase()).append('\n');
            }
            current = current.getCause();
        }
        return sb.toString();
    }

    private CourseResponse reloadWithActors(UUID id) {
        return courseRepository.findById(id)
                .map(CourseResponseMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }
}
