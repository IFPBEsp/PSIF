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
import br.edu.ifpb.psif.shared.error.ResourceNotFoundException;
import br.edu.ifpb.psif.shared.pagination.PageRequestParams;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Casos de uso de leitura de cursos: listar e consultar.
 * <p>
 * Devolve o curso do domínio com quem criou e quem editou já carregados; a conversão para a resposta da API
 * fica na camada de entrada.
 */
@Service
@Transactional(readOnly = true)
public class CourseQueryService {

    private static final String COURSE_NOT_FOUND = "Curso não encontrado.";
    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of("code", "code");
    private static final Set<Sort.Direction> ALLOWED_SORT_DIRECTIONS = EnumSet.of(Sort.Direction.ASC);
    private static final Sort.Order DEFAULT_ORDER = Sort.Order.asc("code");

    private final CourseRepository courseRepository;

    /**
     * Cria o serviço de leitura de cursos.
     *
     * @param courseRepository acesso aos cursos
     */
    public CourseQueryService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    /**
     * Lista cursos com paginação, busca e filtro de situação; a ordenação é pela sigla de A a Z (RN-09).
     *
     * @param q busca por sigla ou nome, a partir de 2 caracteres
     * @param status filtro de situação; nulo usa {@code ATIVOS}
     * @param page número da página, a partir de 0
     * @param size itens por página
     * @param sort ordenação; só {@code code,asc} é aceito
     * @return página de cursos
     */
    public Page<Course> list(String q, String status, Integer page, Integer size, String sort) {
        StatusFilter statusFilter = StatusFilter.from(status);
        Pageable pageable = PageRequestParams.of(
                page, size, sort, ALLOWED_SORT_FIELDS, ALLOWED_SORT_DIRECTIONS, DEFAULT_ORDER);

        Specification<Course> statusSpec = CourseSpecifications.hasStatus(statusFilter);
        Specification<Course> spec = SearchTerm.from(q)
                .map(term -> {
                    Specification<Course> termSpec = CourseSpecifications.matchesTerm(term);
                    return statusSpec == null ? termSpec : statusSpec.and(termSpec);
                })
                .orElse(statusSpec);

        return courseRepository.findAll(spec, pageable);
    }

    /**
     * Consulta um curso pelo identificador.
     *
     * @param id identificador do curso
     * @return o curso
     * @throws ResourceNotFoundException quando o curso não existe
     */
    public Course getById(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(COURSE_NOT_FOUND));
    }
}
