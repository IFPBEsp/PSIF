package br.edu.ifpb.psif.difficulties.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Opção de dificuldade ativa para escolha em novos vínculos (RN-03).
 *
 * @param id identificador da dificuldade
 * @param name nome da dificuldade
 * @param type tipo da dificuldade
 * @param description descrição curta ("O que é")
 */
@Schema(description = "Dificuldade ativa disponível para novos vínculos")
public record DifficultyOptionResponse(
        @Schema(description = "Identificador da dificuldade", requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(description = "Nome da dificuldade", example = "Dislexia",
                requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(description = "Tipo da dificuldade",
                allowableValues = {"DISABILITY", "DISORDER", "LEARNING_DIFFICULTY", "OTHER"},
                example = "LEARNING_DIFFICULTY", requiredMode = Schema.RequiredMode.REQUIRED) String type,
        @Schema(description = "Descrição curta (\"O que é\")", requiredMode = Schema.RequiredMode.REQUIRED)
        String description) {
}
