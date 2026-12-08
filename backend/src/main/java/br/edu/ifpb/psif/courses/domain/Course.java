package br.edu.ifpb.psif.courses.domain;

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

import br.edu.ifpb.psif.shared.audit.AuditedEntity;
import br.edu.ifpb.psif.shared.status.RecordStatus;

/**
 * Entidade de domínio do cadastro de cursos (T20).
 */
@Entity
@Table(name = "courses")
public class Course extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "series_count", nullable = false)
    private short seriesCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RecordStatus status;

    protected Course() {
    }

    private Course(String code, String name, int seriesCount, UUID actorId, Instant at) {
        this.code = normalizeText(code, "code");
        this.name = normalizeText(name, "name");
        this.seriesCount = validateSeriesCount(seriesCount);
        this.status = RecordStatus.ACTIVE;
        recordCreation(actorId, at);
    }

    /**
     * Cria um novo curso ativo registrando o autor e o instante de criação.
     *
     * @param code sigla do curso
     * @param name nome do curso
     * @param seriesCount número de séries (1 a 4)
     * @param actorId identificador do usuário criador
     * @param at instante da criação
     * @return curso criado
     */
    public static Course create(String code, String name, int seriesCount, UUID actorId, Instant at) {
        return new Course(code, name, seriesCount, actorId, at);
    }

    /**
     * Atualiza os dados cadastrais do curso mantendo a situação atual.
     *
     * @param code nova sigla do curso
     * @param name novo nome do curso
     * @param seriesCount novo número de séries (1 a 4)
     * @param actorId identificador do usuário editor
     * @param at instante da edição
     */
    public void update(String code, String name, int seriesCount, UUID actorId, Instant at) {
        this.code = normalizeText(code, "code");
        this.name = normalizeText(name, "name");
        this.seriesCount = validateSeriesCount(seriesCount);
        recordUpdate(actorId, at);
    }

    /**
     * Inativa o curso quando está ativo; repetir a operação não gera alterações.
     *
     * @param actorId identificador do usuário que inativou
     * @param at instante da inativação
     * @return {@code true} se houve mudança de situação
     */
    public boolean inactivate(UUID actorId, Instant at) {
        if (this.status == RecordStatus.INACTIVE) {
            return false;
        }
        this.status = RecordStatus.INACTIVE;
        recordUpdate(actorId, at);
        return true;
    }

    /**
     * Reativa o curso quando está inativo; repetir a operação não gera alterações.
     *
     * @param actorId identificador do usuário que reativou
     * @param at instante da reativação
     * @return {@code true} se houve mudança de situação
     */
    public boolean reactivate(UUID actorId, Instant at) {
        if (this.status == RecordStatus.ACTIVE) {
            return false;
        }
        this.status = RecordStatus.ACTIVE;
        recordUpdate(actorId, at);
        return true;
    }

    private static String normalizeText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " é obrigatório");
        return value.trim();
    }

    private static short validateSeriesCount(int seriesCount) {
        if (seriesCount < 1 || seriesCount > 4) {
            throw new IllegalArgumentException("O número de séries deve ser entre 1 e 4.");
        }
        return (short) seriesCount;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getSeriesCount() {
        return seriesCount;
    }

    public RecordStatus getStatus() {
        return status;
    }
}
