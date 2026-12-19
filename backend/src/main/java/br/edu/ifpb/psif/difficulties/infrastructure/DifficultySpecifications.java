package br.edu.ifpb.psif.difficulties.infrastructure;

import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.difficulties.domain.DifficultyType;
import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.search.UnaccentSearch;
import br.edu.ifpb.psif.shared.status.StatusFilter;

/**
 * Filtros combináveis da listagem de dificuldades e das verificações de unicidade.
 * <p>
 * A normalização sem caixa e sem acento vem de {@link UnaccentSearch}, para a busca e a unicidade usarem
 * sempre a mesma expressão do índice do banco.
 */
public final class DifficultySpecifications {

    private DifficultySpecifications() {
    }

    /**
     * Filtra pela situação pedida.
     *
     * @param filter filtro de situação
     * @return filtro, ou nulo quando o filtro é {@code TODOS}
     */
    public static Specification<Difficulty> hasStatus(StatusFilter filter) {
        return filter.toRecordStatus()
                .<Specification<Difficulty>>map(status -> (root, query, cb) -> cb.equal(root.get("status"), status))
                .orElse(null);
    }

    /**
     * Filtra pelo tipo de dificuldade pedido.
     *
     * @param type tipo de dificuldade, ou nulo para não filtrar
     * @return filtro, ou nulo quando {@code type} é nulo
     */
    public static Specification<Difficulty> hasType(DifficultyType type) {
        if (type == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    /**
     * Filtra as dificuldades cujo nome contém o termo, sem diferenciar caixa e acento.
     *
     * @param term termo de busca já validado
     * @return filtro de busca
     */
    public static Specification<Difficulty> matchesTerm(SearchTerm term) {
        return (root, query, cb) ->
                UnaccentSearch.containsIgnoringCaseAndAccent(cb, root.get("name"), term);
    }

    /**
     * Seleciona as dificuldades com o mesmo nome, sem diferenciar maiúsculas, minúsculas e acentos.
     *
     * @param name nome procurado
     * @param excludeId dificuldade a ignorar, ou nulo para considerar todas
     * @return filtro de unicidade do nome
     */
    public static Specification<Difficulty> nameEqualsIgnoringCaseAndAccent(String name, UUID excludeId) {
        return (root, query, cb) -> excluding(cb, root,
                cb.equal(
                        UnaccentSearch.normalize(cb, root.<String>get("name")),
                        UnaccentSearch.normalize(cb, cb.literal(name))),
                excludeId);
    }

    private static Predicate excluding(CriteriaBuilder cb, Root<Difficulty> root, Predicate match, UUID excludeId) {
        if (excludeId == null) {
            return match;
        }
        return cb.and(match, cb.notEqual(root.get("id"), excludeId));
    }
}
