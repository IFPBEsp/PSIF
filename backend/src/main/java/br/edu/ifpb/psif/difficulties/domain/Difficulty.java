package br.edu.ifpb.psif.difficulties.domain;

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
 * Entidade de domínio do catálogo de dificuldades (T22).
 */
@Entity
@Table(name = "difficulties")
public class Difficulty extends AuditedEntity {

    public static final int MAX_NAME_LENGTH = 150;
    public static final int MAX_DESCRIPTION_LENGTH = 300;
    public static final int MAX_OPTIONAL_TEXT_LENGTH = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private DifficultyType type;

    @Column(name = "description", nullable = false, length = MAX_DESCRIPTION_LENGTH)
    private String description;

    @Column(name = "characteristics", columnDefinition = "text")
    private String characteristics;

    @Column(name = "more_info", columnDefinition = "text")
    private String moreInfo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RecordStatus status;

    protected Difficulty() {
    }

    private Difficulty(
            String name,
            DifficultyType type,
            String description,
            String characteristics,
            String moreInfo,
            UUID actorId,
            Instant at) {
        this.name = normalizeRequired(name, "name", MAX_NAME_LENGTH);
        this.type = Objects.requireNonNull(type, "type é obrigatório");
        this.description = normalizeRequired(description, "description", MAX_DESCRIPTION_LENGTH);
        this.characteristics = normalizeOptional(characteristics, "characteristics");
        this.moreInfo = normalizeOptional(moreInfo, "moreInfo");
        this.status = RecordStatus.ACTIVE;
        recordCreation(actorId, at);
    }

    /**
     * Cria uma nova dificuldade ativa registrando o autor e o instante de criação.
     *
     * @param name nome da dificuldade
     * @param type tipo da dificuldade
     * @param description descrição curta ("O que é"), até 300 caracteres
     * @param characteristics características opcionais
     * @param moreInfo informações complementares opcionais
     * @param actorId identificador do usuário criador
     * @param at instante da criação
     * @return dificuldade criada
     */
    public static Difficulty create(
            String name,
            DifficultyType type,
            String description,
            String characteristics,
            String moreInfo,
            UUID actorId,
            Instant at) {
        return new Difficulty(name, type, description, characteristics, moreInfo, actorId, at);
    }

    /**
     * Atualiza os dados cadastrais da dificuldade mantendo a situação atual.
     *
     * @param name novo nome da dificuldade
     * @param type novo tipo da dificuldade
     * @param description nova descrição curta ("O que é"), até 300 caracteres
     * @param characteristics características opcionais
     * @param moreInfo informações complementares opcionais
     * @param actorId identificador do usuário editor
     * @param at instante da edição
     */
    public void update(
            String name,
            DifficultyType type,
            String description,
            String characteristics,
            String moreInfo,
            UUID actorId,
            Instant at) {
        this.name = normalizeRequired(name, "name", MAX_NAME_LENGTH);
        this.type = Objects.requireNonNull(type, "type é obrigatório");
        this.description = normalizeRequired(description, "description", MAX_DESCRIPTION_LENGTH);
        this.characteristics = normalizeOptional(characteristics, "characteristics");
        this.moreInfo = normalizeOptional(moreInfo, "moreInfo");
        recordUpdate(actorId, at);
    }

    /**
     * Inativa a dificuldade quando está ativa; repetir a operação não gera alterações.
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
     * Reativa a dificuldade quando está inativa; repetir a operação não gera alterações.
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

    private static String normalizeRequired(String value, String fieldName, int maxLength) {
        Objects.requireNonNull(value, fieldName + " é obrigatório");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " não pode ficar vazio.");
        }
        requireMaxLength(trimmed, fieldName, maxLength);
        return trimmed;
    }

    private static void requireMaxLength(String value, String fieldName, int maxLength) {
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " pode ter até " + maxLength + " caracteres.");
        }
    }

    private static String normalizeOptional(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        requireMaxLength(trimmed, fieldName, MAX_OPTIONAL_TEXT_LENGTH);
        return trimmed.isEmpty() ? null : trimmed;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DifficultyType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public String getCharacteristics() {
        return characteristics;
    }

    public String getMoreInfo() {
        return moreInfo;
    }

    public RecordStatus getStatus() {
        return status;
    }
}
