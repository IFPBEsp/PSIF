package br.edu.ifpb.psif.staff.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifpb.psif.users.domain.User;

/**
 * Acesso às contas da equipe: as contas com o perfil Psicopedagoga (T23).
 */
public interface StaffRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {

    /**
     * Lista as contas com os autores da criação e da edição já carregados.
     *
     * @param spec filtros da listagem, que já restringem ao perfil Psicopedagoga
     * @param pageable página e ordenação
     * @return página de contas
     */
    @Override
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    Page<User> findAll(@Nullable Specification<User> spec, Pageable pageable);

    /**
     * Busca uma pessoa da equipe, com os autores carregados.
     *
     * @param id identificador da conta
     * @return a conta, quando existe e tem o perfil Psicopedagoga
     */
    @EntityGraph(attributePaths = {"createdBy", "updatedBy"})
    @Query("SELECT u FROM User u WHERE u.id = :id "
            + "AND u.role = br.edu.ifpb.psif.users.domain.UserRole.PSYCHOPEDAGOGUE")
    Optional<User> findStaffMember(@Param("id") UUID id);

    /**
     * Busca e trava a linha de uma pessoa da equipe até o fim da transação.
     *
     * @param id identificador da conta
     * @return a conta travada, quando existe e tem o perfil Psicopedagoga
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id "
            + "AND u.role = br.edu.ifpb.psif.users.domain.UserRole.PSYCHOPEDAGOGUE")
    Optional<User> findStaffMemberForUpdate(@Param("id") UUID id);

    /**
     * Trava, sempre na mesma ordem, todas as pessoas da equipe na situação Ativo.
     * <p>
     * Serializa as inativações simultâneas para que a RN-06 seja conferida com o resultado da outra.
     *
     * @return as contas Ativas com o perfil Psicopedagoga, ordenadas por id
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u "
            + "WHERE u.role = br.edu.ifpb.psif.users.domain.UserRole.PSYCHOPEDAGOGUE "
            + "AND u.status = br.edu.ifpb.psif.users.domain.UserStatus.ACTIVE "
            + "ORDER BY u.id")
    List<User> lockActiveStaffMembers();

    /**
     * Lista os cargos já usados pela equipe, sem repetição e em ordem alfabética.
     *
     * @return os cargos distintos
     */
    @Query("SELECT DISTINCT u.jobTitle FROM User u "
            + "WHERE u.role = br.edu.ifpb.psif.users.domain.UserRole.PSYCHOPEDAGOGUE "
            + "AND u.jobTitle IS NOT NULL "
            + "ORDER BY u.jobTitle")
    List<String> findDistinctJobTitles();

    /**
     * Indica se alguma conta do sistema, de qualquer perfil, já usa o e-mail.
     *
     * @param email e-mail consultado
     * @return verdadeiro quando o e-mail já existe, sem diferenciar maiúsculas
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Indica se outra conta do sistema, de qualquer perfil, já usa o e-mail.
     *
     * @param email e-mail consultado
     * @param id conta que é ignorada na comparação
     * @return verdadeiro quando outra conta já usa o e-mail, sem diferenciar maiúsculas
     */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);
}
