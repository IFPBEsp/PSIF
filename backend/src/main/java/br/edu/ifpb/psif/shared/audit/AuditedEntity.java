package br.edu.ifpb.psif.shared.audit;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;

/**
 * Campos e operações comuns de auditoria de criação e edição (RG-15).
 */
@MappedSuperclass
public abstract class AuditedEntity {

    @Column(name = "created_at", nullable = false, updatable = false)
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

    protected AuditedEntity() {
    }

    /**
     * Registra o autor e o instante de criação do registro (em microssegundos, alinhado ao PostgreSQL).
     *
     * @param actorId identificador do usuário que criou o registro
     * @param at instante da criação
     */
    protected void recordCreation(UUID actorId, Instant at) {
        this.createdById = Objects.requireNonNull(actorId, "actorId é obrigatório");
        this.createdAt = Objects.requireNonNull(at, "at é obrigatório").truncatedTo(ChronoUnit.MICROS);
    }

    /**
     * Registra o autor e o instante da última edição do registro (em microssegundos, alinhado ao PostgreSQL).
     *
     * @param actorId identificador do usuário que editou o registro
     * @param at instante da edição
     */
    protected void recordUpdate(UUID actorId, Instant at) {
        this.updatedById = Objects.requireNonNull(actorId, "actorId é obrigatório");
        this.updatedAt = Objects.requireNonNull(at, "at é obrigatório").truncatedTo(ChronoUnit.MICROS);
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
