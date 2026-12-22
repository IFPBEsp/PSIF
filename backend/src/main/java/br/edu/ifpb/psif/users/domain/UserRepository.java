package br.edu.ifpb.psif.users.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Acesso às contas de usuário.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Busca a conta pelo e-mail, ignorando maiúsculas e minúsculas.
     *
     * @param email e-mail informado
     * @return a conta encontrada, quando existir
     */
    Optional<User> findByEmailIgnoreCase(String email);

    /**
     * Indica se já existe conta com o perfil informado.
     *
     * @param role perfil consultado
     * @return verdadeiro quando existe ao menos uma conta com o perfil
     */
    boolean existsByRole(UserRole role);

    /**
     * Busca e trava a linha da conta até o fim da transação.
     *
     * @param id identificador da conta
     * @return a conta travada, quando existe
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") UUID id);

    /**
     * Trava, sempre na mesma ordem, todas as contas Psicopedagoga na situação Ativo.
     * <p>
     * A inativação da equipe e a redefinição de senha travam este conjunto antes de mudar uma conta,
     * então uma espera a outra terminar e confere a regra com o resultado dela (RN-06 da T23). Como o
     * PostgreSQL relê as linhas depois da espera, uma conta que deixou de ser Ativa sai do resultado.
     *
     * @return as contas Ativas com o perfil Psicopedagoga, ordenadas por id
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u "
            + "WHERE u.role = br.edu.ifpb.psif.users.domain.UserRole.PSYCHOPEDAGOGUE "
            + "AND u.status = br.edu.ifpb.psif.users.domain.UserStatus.ACTIVE "
            + "ORDER BY u.id")
    List<User> lockActivePsychopedagogues();
}
