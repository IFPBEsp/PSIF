package br.edu.ifpb.psif.shared.search;

import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

/**
 * Predicados JPA Criteria para busca textual sem caixa e sem acento no PostgreSQL (RG-20).
 */
public final class UnaccentSearch {

    private static final String IMMUTABLE_UNACCENT_FUNCTION = "immutable_unaccent";

    private UnaccentSearch() {
    }

    /**
     * Normaliza uma expressão textual com {@code lower(immutable_unaccent(expr))}.
     *
     * @param cb construtor de critérios
     * @param expression expressão textual da entidade
     * @return expressão normalizada
     */
    public static Expression<String> normalize(CriteriaBuilder cb, Expression<String> expression) {
        return cb.lower(cb.function(IMMUTABLE_UNACCENT_FUNCTION, String.class, expression));
    }

    /**
     * Monta o predicado {@code lower(immutable_unaccent(path)) LIKE lower(immutable_unaccent(:pattern)) ESCAPE '\'}.
     *
     * @param cb construtor de critérios
     * @param path atributo textual da entidade
     * @param term termo validado
     * @return predicado de correspondência parcial
     */
    public static Predicate containsIgnoringCaseAndAccent(
            CriteriaBuilder cb, Path<String> path, SearchTerm term) {

        Expression<String> normalizedColumn = normalize(cb, path);
        Expression<String> normalizedPattern = normalize(cb, cb.literal(term.toContainsPattern()));
        return cb.like(normalizedColumn, normalizedPattern, SearchTerm.ESCAPE_CHAR);
    }

    /**
     * Combina múltiplos caminhos textuais com {@code OR} usando busca sem caixa e sem acento.
     *
     * @param cb construtor de critérios
     * @param term termo validado
     * @param paths atributos textuais pesquisados
     * @return predicado combinado
     */
    @SafeVarargs
    public static Predicate containsInAny(
            CriteriaBuilder cb, SearchTerm term, Path<String>... paths) {

        List<Predicate> predicates = java.util.Arrays.stream(paths)
                .map(path -> containsIgnoringCaseAndAccent(cb, path, term))
                .toList();

        return cb.or(predicates.toArray(Predicate[]::new));
    }
}
