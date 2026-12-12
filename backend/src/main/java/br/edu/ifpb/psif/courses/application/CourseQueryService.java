package br.edu.ifpb.psif.courses.application;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.courses.infrastructure.CourseRepository;
import br.edu.ifpb.psif.courses.infrastructure.CourseSpecifications;
import br.edu.ifpb.psif.courses.web.CourseResponse;
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.pagination.PageRequestParams;
import br.edu.ifpb.psif.shared.pagination.PageResponse;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Caso de uso de consulta e listagem paginada de cursos (T20).
 */
@Service
@Transactional(readOnly = true)
public class CourseQueryService {

    private static final String COURSE_NOT_FOUND = "Curso não encontrado.";
    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of("code", "code");
    private static final Sort.Order DEFAULT_ORDER = Sort.Order.asc("code");
    private static final Set<Sort.Direction> ALLOWED_SORT_DIRECTIONS = EnumSet.of(Sort.Direction.ASC);

    private final CourseRepository courseRepository;

    public CourseQueryService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    /**
     * Lista cursos com paginação, ordenação por sigla, filtro de situação e busca sem acento.
     *
     * @param q termo opcional de busca
     * @param status filtro de situação (padrão ATIVOS)
     * @param page índice da página (a partir de 0)
     * @param size tamanho da página (1 a 100)
     * @param sort ordenação solicitada (apenas {@code code,asc} permitido)
     * @return página de cursos formatada
     */
    public PageResponse<CourseResponse> list(
            String q, String status, Integer page, Integer size, String sort) {

        StatusFilter statusFilter = StatusFilter.from(status);
        Pageable pageable = PageRequestParams.of(page, size, sort, ALLOWED_SORT_FIELDS, ALLOWED_SORT_DIRECTIONS, DEFAULT_ORDER);

        Specification<Course> statusSpec = CourseSpecifications.hasStatus(statusFilter);
        Specification<Course> spec = SearchTerm.from(q)
                .map(term -> {
                    Specification<Course> termSpec = CourseSpecifications.matchesTerm(term);
                    return statusSpec == null ? termSpec : statusSpec.and(termSpec);
                })
                .orElse(statusSpec);

        Page<CourseResponse> resultPage = courseRepository.findAll(spec, pageable)
                .map(CourseResponseMapper::toResponse);

        return PageResponse.from(resultPage);
    }

    /**
     * Busca um curso pelo identificador.
     *
     * @param id identificador do curso
     * @return dados do curso
     * @throws ResourceNotFoundException quando o curso não existe
     */
    public CourseResponse getById(UUID id) {
        return courseRepository.findById(id)
                .map(CourseResponseMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }
}
