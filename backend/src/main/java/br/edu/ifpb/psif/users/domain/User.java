package br.edu.ifpb.psif.users.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import br.edu.ifpb.psif.shared.audit.ActorReference;

/**
 * Conta de usuário do sistema, com perfil, situação e credencial.
 * <p>
 * A auditoria é mapeada aqui, e não por {@code AuditedEntity}, porque a primeira conta (RG-27) nasce
 * sem autor. O instante de criação vem do padrão {@code now()} do banco.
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

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "created_by", updatable = false)
    private UUID createdById;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", insertable = false, updatable = false)
    private ActorReference createdBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "updated_by")
    private UUID updatedById;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", insertable = false, updatable = false)
    private ActorReference updatedBy;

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
     * Cria uma conta de pessoa da equipe (perfil Psicopedagoga) aguardando o primeiro acesso, com o autor
     * do cadastro.
     *
     * @param name nome da pessoa
     * @param email e-mail institucional já normalizado
     * @param passwordHash hash da senha provisória
     * @param jobTitle cargo, que não muda as permissões
     * @param actorId quem cadastra
     * @return a conta criada
     */
    public static User createStaffMember(
            String name, String email, String passwordHash, String jobTitle, UUID actorId) {
        User user = createAwaitingFirstAccess(
                name, email, passwordHash, UserRole.PSYCHOPEDAGOGUE,
                Objects.requireNonNull(jobTitle, "O cargo é obrigatório."));
        user.createdById = Objects.requireNonNull(actorId, "O autor do cadastro é obrigatório.");
        return user;
    }

    /**
     * Atualiza nome, e-mail e cargo de uma pessoa da equipe, sem mudar situação, senha nem perfil.
     *
     * @param name novo nome
     * @param email novo e-mail já normalizado
     * @param jobTitle novo cargo
     * @param actorId quem edita
     * @param at instante da edição
     */
    public void updateStaffProfile(String name, String email, String jobTitle, UUID actorId, Instant at) {
        this.name = Objects.requireNonNull(name, "O nome é obrigatório.");
        this.email = Objects.requireNonNull(email, "O e-mail é obrigatório.");
        this.jobTitle = Objects.requireNonNull(jobTitle, "O cargo é obrigatório.");
        recordUpdate(actorId, at);
    }

    /**
     * Inativa a conta, mantendo a data de conclusão do primeiro acesso para uma reativação futura.
     *
     * @param actorId quem inativa
     * @param at instante da inativação
     * @return verdadeiro quando a situação mudou; falso quando já estava Inativa
     */
    public boolean inactivate(UUID actorId, Instant at) {
        if (status == UserStatus.INACTIVE) {
            return false;
        }

        status = UserStatus.INACTIVE;
        recordUpdate(actorId, at);
        return true;
    }

    /**
     * Reativa a conta: volta para Ativo se o primeiro acesso já foi concluído, senão para Aguardando
     * primeiro acesso.
     *
     * @param actorId quem reativa
     * @param at instante da reativação
     * @return verdadeiro quando a situação mudou; falso quando a conta não estava Inativa
     */
    public boolean reactivate(UUID actorId, Instant at) {
        if (status != UserStatus.INACTIVE) {
            return false;
        }

        status = firstAccessCompletedAt == null ? UserStatus.AWAITING_FIRST_ACCESS : UserStatus.ACTIVE;
        recordUpdate(actorId, at);
        return true;
    }

    private void recordUpdate(UUID actorId, Instant at) {
        this.updatedById = Objects.requireNonNull(actorId, "O autor da alteração é obrigatório.");
        this.updatedAt = Objects.requireNonNull(at, "O instante da alteração é obrigatório.")
                .truncatedTo(ChronoUnit.MICROS);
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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public ActorReference getCreatedBy() {
        return createdBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public UUID getUpdatedById() {
        return updatedById;
    }

    public ActorReference getUpdatedBy() {
        return updatedBy;
    }
}
