package br.edu.ifpb.psif.staff.infrastructure;

import org.springframework.data.jpa.domain.Specification;

import br.edu.ifpb.psif.shared.search.SearchTerm;
import br.edu.ifpb.psif.shared.search.UnaccentSearch;
import br.edu.ifpb.psif.shared.status.StatusFilter;
import br.edu.ifpb.psif.users.domain.User;
import br.edu.ifpb.psif.users.domain.UserRole;
import br.edu.ifpb.psif.users.domain.UserStatus;

/**
 * Filtros da listagem da equipe (T23).
 */
public final class StaffSpecifications {

    private StaffSpecifications() {
    }

    /**
     * Restringe às contas com o perfil Psicopedagoga.
     *
     * @return o filtro de perfil
     */
    public static Specification<User> isStaffMember() {
        return (root, query, cb) -> cb.equal(root.get("role"), UserRole.PSYCHOPEDAGOGUE);
    }

    /**
     * Filtra pela situação. {@code ATIVOS} inclui quem aguarda o primeiro acesso, para que a pessoa
     * recém-cadastrada apareça na lista padrão.
     *
     * @param filter filtro de situação
     * @return o filtro, ou nulo em {@code TODOS}
     */
    public static Specification<User> hasStatus(StatusFilter filter) {
        return switch (filter) {
            case ATIVOS -> (root, query, cb) -> root.get("status")
                    .in(UserStatus.ACTIVE, UserStatus.AWAITING_FIRST_ACCESS);
            case INATIVOS -> (root, query, cb) -> cb.equal(root.get("status"), UserStatus.INACTIVE);
            case TODOS -> null;
        };
    }

    /**
     * Busca por nome ou e-mail, sem diferenciar maiúsculas, minúsculas e acentos (RG-20).
     *
     * @param term termo já normalizado
     * @return o filtro de busca
     */
    public static Specification<User> matchesTerm(SearchTerm term) {
        return (root, query, cb) ->
                UnaccentSearch.containsInAny(cb, term, root.get("name"), root.get("email"));
    }
}
