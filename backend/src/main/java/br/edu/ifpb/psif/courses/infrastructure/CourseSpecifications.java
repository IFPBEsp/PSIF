package br.edu.ifpb.psif.courses.infrastructure;

import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import br.edu.ifpb.psif.courses.domain.Course;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.search.UnaccentSearch;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Filtros combináveis da listagem de cursos e das verificações de unicidade.
 * <p>
 * A normalização sem caixa e sem acento vem de {@link UnaccentSearch}, para a busca e a unicidade usarem
 * sempre a mesma expressão do índice do banco.
 */
public final class CourseSpecifications {

    private CourseSpecifications() {
    }

    /**
     * Filtra pela situação pedida.
     *
     * @param filter filtro de situação
     * @return filtro, ou nulo quando o filtro é {@code TODOS}
     */
    public static Specification<Course> hasStatus(StatusFilter filter) {
        return filter.toRecordStatus()
                .<Specification<Course>>map(status -> (root, query, cb) -> cb.equal(root.get("status"), status))
                .orElse(null);
    }

    /**
     * Filtra os cursos cuja sigla ou nome contém o termo, sem diferenciar caixa e acento.
     *
     * @param term termo de busca já validado
     * @return filtro de busca
     */
    public static Specification<Course> matchesTerm(SearchTerm term) {
        return (root, query, cb) ->
                UnaccentSearch.containsInAny(cb, term, root.get("code"), root.get("name"));
    }

    /**
     * Seleciona os cursos com a mesma sigla, sem diferenciar maiúsculas e minúsculas.
     *
     * @param code sigla procurada
     * @param excludeId curso a ignorar, ou nulo para considerar todos
     * @return filtro de unicidade da sigla
     */
    public static Specification<Course> codeEqualsIgnoringCase(String code, UUID excludeId) {
        return (root, query, cb) -> excluding(cb, root,
                cb.equal(cb.lower(root.<String>get("code")), cb.lower(cb.literal(code))),
                excludeId);
    }

    /**
     * Seleciona os cursos com o mesmo nome, sem diferenciar maiúsculas, minúsculas e acentos.
     *
     * @param name nome procurado
     * @param excludeId curso a ignorar, ou nulo para considerar todos
     * @return filtro de unicidade do nome
     */
    public static Specification<Course> nameEqualsIgnoringCaseAndAccent(String name, UUID excludeId) {
        return (root, query, cb) -> excluding(cb, root,
                cb.equal(
                        UnaccentSearch.normalize(cb, root.<String>get("name")),
                        UnaccentSearch.normalize(cb, cb.literal(name))),
                excludeId);
    }

    private static Predicate excluding(CriteriaBuilder cb, Root<Course> root, Predicate match, UUID excludeId) {
        if (excludeId == null) {
            return match;
        }
        return cb.and(match, cb.notEqual(root.get("id"), excludeId));
    }
}
