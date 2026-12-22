package br.edu.ifpb.psif.difficulties.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.psif.shared.status.RecordStatus;

class DifficultyTest {

    private static final UUID CREATOR_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID EDITOR_ID = UUID.fromString("10000000-0000-0000-0000-000000000002");

    @Test
    void shouldCreateActiveDifficultyTrimmingFieldsAndNormalizingOptionalBlanks() {
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");

        Difficulty difficulty = Difficulty.create(
                "  Dislexia  ",
                DifficultyType.LEARNING_DIFFICULTY,
                "  Dificuldade persistente na leitura e escrita.  ",
                "   ",
                null,
                CREATOR_ID,
                createdAt);

        assertThat(difficulty.getName()).isEqualTo("Dislexia");
        assertThat(difficulty.getType()).isEqualTo(DifficultyType.LEARNING_DIFFICULTY);
        assertThat(difficulty.getDescription()).isEqualTo("Dificuldade persistente na leitura e escrita.");
        assertThat(difficulty.getCharacteristics()).isNull();
        assertThat(difficulty.getMoreInfo()).isNull();
        assertThat(difficulty.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(difficulty.getCreatedAt()).isEqualTo(createdAt);
        assertThat(difficulty.getCreatedById()).isEqualTo(CREATOR_ID);
        assertThat(difficulty.getUpdatedAt()).isNull();
        assertThat(difficulty.getUpdatedById()).isNull();
    }

    @Test
    void shouldUpdateDifficultyPreservingCreationAuditAndStatus() {
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");
        Instant updatedAt = Instant.parse("2026-12-05T14:30:00Z");
        Difficulty difficulty = Difficulty.create(
                "TDAH",
                DifficultyType.DISORDER,
                "Descrição inicial.",
                null,
                null,
                CREATOR_ID,
                createdAt);

        difficulty.update(
                "  TDAH combinado  ",
                DifficultyType.OTHER,
                "  Descrição atualizada.  ",
                "  Falta de atenção  ",
                "  Mais detalhes  ",
                EDITOR_ID,
                updatedAt);

        assertThat(difficulty.getName()).isEqualTo("TDAH combinado");
        assertThat(difficulty.getType()).isEqualTo(DifficultyType.OTHER);
        assertThat(difficulty.getDescription()).isEqualTo("Descrição atualizada.");
        assertThat(difficulty.getCharacteristics()).isEqualTo("Falta de atenção");
        assertThat(difficulty.getMoreInfo()).isEqualTo("Mais detalhes");
        assertThat(difficulty.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(difficulty.getCreatedAt()).isEqualTo(createdAt);
        assertThat(difficulty.getCreatedById()).isEqualTo(CREATOR_ID);
        assertThat(difficulty.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(difficulty.getUpdatedById()).isEqualTo(EDITOR_ID);
    }

    @Test
    void shouldToggleStatusIdempotently() {
        Instant createdAt = Instant.parse("2026-12-01T10:00:00Z");
        Instant changedAt = Instant.parse("2026-12-05T14:30:00Z");
        Difficulty difficulty = Difficulty.create(
                "Discalculia",
                DifficultyType.LEARNING_DIFFICULTY,
                "Dificuldade com números.",
                null,
                null,
                CREATOR_ID,
                createdAt);

        assertThat(difficulty.inactivate(EDITOR_ID, changedAt)).isTrue();
        assertThat(difficulty.getStatus()).isEqualTo(RecordStatus.INACTIVE);
        assertThat(difficulty.inactivate(EDITOR_ID, changedAt)).isFalse();

        assertThat(difficulty.reactivate(EDITOR_ID, changedAt)).isTrue();
        assertThat(difficulty.getStatus()).isEqualTo(RecordStatus.ACTIVE);
        assertThat(difficulty.reactivate(EDITOR_ID, changedAt)).isFalse();
    }

    @Test
    void shouldRejectDescriptionExceeding300Characters() {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");

        assertThatThrownBy(() -> Difficulty.create(
                "Dislexia",
                DifficultyType.LEARNING_DIFFICULTY,
                "A".repeat(301),
                null,
                null,
                CREATOR_ID,
                now)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectOptionalTextsExceeding2000Characters() {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        String overLimit = "A".repeat(2001);

        assertThatThrownBy(() -> Difficulty.create("Dislexia", DifficultyType.LEARNING_DIFFICULTY,
                "Descrição.", overLimit, null, CREATOR_ID, now)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Difficulty.create("Dislexia", DifficultyType.LEARNING_DIFFICULTY,
                "Descrição.", null, overLimit, CREATOR_ID, now)).isInstanceOf(IllegalArgumentException.class);
    }
}
