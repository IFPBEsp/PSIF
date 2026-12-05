package br.edu.ifpb.psif.users.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Conta de usuário do sistema, com perfil, situação e credencial.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(name = "job_title", length = 100)
    private String jobTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status;

    @Column(name = "first_access_completed_at")
    private Instant firstAccessCompletedAt;

    /**
     * Construtor exigido pelo JPA.
     */
    protected User() {
    }

    /**
     * Cria uma conta na situação {@code AWAITING_FIRST_ACCESS}.
     *
     * @param name nome do usuário
     * @param email e-mail institucional ou pessoal
     * @param passwordHash hash da senha provisória
     * @param role perfil do usuário
     * @param jobTitle cargo, obrigatório apenas para Psicopedagoga
     * @return a conta criada
     */
    public static User createAwaitingFirstAccess(
            String name, String email, String passwordHash, UserRole role, String jobTitle) {
        User user = new User();
        user.name = name;
        user.email = email;
        user.passwordHash = passwordHash;
        user.role = role;
        user.jobTitle = jobTitle;
        user.status = UserStatus.AWAITING_FIRST_ACCESS;
        return user;
    }

    /**
     * Indica se a conta está ativa.
     *
     * @return verdadeiro quando a situação é {@code ACTIVE}
     */
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    /**
     * Indica se a conta ainda precisa concluir o primeiro acesso.
     *
     * @return verdadeiro quando a situação é {@code AWAITING_FIRST_ACCESS}
     */
    public boolean isAwaitingFirstAccess() {
        return status == UserStatus.AWAITING_FIRST_ACCESS;
    }

    /**
     * Substitui a senha e volta a conta para o primeiro acesso pendente.
     * <p>
     * A conclusão do primeiro acesso é limpa para que o dono da conta precise definir uma nova
     * senha na próxima entrada.
     *
     * @param passwordHash hash forte da senha provisória
     */
    public void resetPassword(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash, "O hash da senha é obrigatório.");
        this.status = UserStatus.AWAITING_FIRST_ACCESS;
        this.firstAccessCompletedAt = null;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Instant getFirstAccessCompletedAt() {
        return firstAccessCompletedAt;
    }
}
