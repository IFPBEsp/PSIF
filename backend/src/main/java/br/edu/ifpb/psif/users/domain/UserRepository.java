package br.edu.ifpb.psif.users.domain;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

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
}
