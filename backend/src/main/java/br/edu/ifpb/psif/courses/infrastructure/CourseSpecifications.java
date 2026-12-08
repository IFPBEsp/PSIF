package br.edu.ifpb.psif.courses.infrastructure;

import org.springframework.data.jpa.domain.Specification;

import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.search.UnaccentSearch;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Especificações JPA combináveis para consulta de cursos.
 */
public final class CourseSpecifications {

    private CourseSpecifications() {
    }

    /**
     * Filtra cursos pela situação solicitada.
     *
     * @param filter filtro de situação
     * @return especificação correspondente, ou {@code null} quando {@link StatusFilter#TODOS}
     */
    public static Specification<Course> hasStatus(StatusFilter filter) {
        return filter.toRecordStatus()
                .<Specification<Course>>map(status -> (root, query, cb) -> cb.equal(root.get("status"), status))
                .orElse(null);
    }

    /**
     * Filtra cursos por sigla ou nome sem diferenciar caixa nem acentos.
     *
     * @param term termo de busca validado
     * @return especificação correspondente
     */
    public static Specification<Course> matchesTerm(SearchTerm term) {
        return (root, query, cb) ->
                UnaccentSearch.containsInAny(cb, term, root.get("code"), root.get("name"));
    }
}
