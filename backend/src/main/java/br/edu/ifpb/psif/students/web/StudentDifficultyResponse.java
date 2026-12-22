package br.edu.ifpb.psif.students.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dificuldade do aluno.
 *
 * @param id identificador da dificuldade
 * @param name nome da dificuldade
 * @param description descrição do catálogo
 */
@Schema(description = "Dificuldade do aluno")
public record StudentDifficultyResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(example = "Dislexia", requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String description) {
}
