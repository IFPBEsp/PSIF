package br.edu.ifpb.psif.difficulties.web;

import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

import br.edu.ifpb.psif.shared.audit.AuditActorResponse;

/**
 * Dificuldade devolvida pela API, com contagem de alunos ativos vinculados e auditoria.
 *
 * @param id identificador da dificuldade
 * @param name nome da dificuldade
 * @param type tipo da dificuldade
 * @param description descrição curta ("O que é")
 * @param characteristics características opcionais
 * @param moreInfo informações complementares opcionais
 * @param activeStudentCount quantidade de alunos ativos vinculados
 * @param status situação da dificuldade
 * @param createdAt instante da criação, em UTC
 * @param createdBy quem criou a dificuldade
 * @param updatedAt instante da última edição, em UTC, ou nulo se nunca foi editada
 * @param updatedBy quem editou por último, ou nulo se nunca foi editada
 */
@Schema(description = "Dificuldade do catálogo com contagem de alunos ativos e auditoria")
public record DifficultyResponse(
        @Schema(description = "Identificador da dificuldade", requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(description = "Nome da dificuldade", example = "Dislexia",
                requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(description = "Tipo da dificuldade",
                allowableValues = {"DISABILITY", "DISORDER", "LEARNING_DIFFICULTY", "OTHER"},
                example = "LEARNING_DIFFICULTY", requiredMode = Schema.RequiredMode.REQUIRED) String type,
        @Schema(description = "Descrição curta (\"O que é\")", requiredMode = Schema.RequiredMode.REQUIRED)
        String description,
        @Schema(description = "Características de como a dificuldade costuma se manifestar", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) String characteristics,
        @Schema(description = "Informações complementares", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) String moreInfo,
        @Schema(description = "Quantidade de alunos ativos vinculados", example = "2",
                requiredMode = Schema.RequiredMode.REQUIRED) long activeStudentCount,
        @Schema(description = "Situação da dificuldade", allowableValues = {"ACTIVE", "INACTIVE"}, example = "ACTIVE",
                requiredMode = Schema.RequiredMode.REQUIRED) String status,
        @Schema(description = "Instante da criação, em UTC", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,
        @Schema(description = "Quem criou a dificuldade; nulo em registros sem autor registrado", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) AuditActorResponse createdBy,
        @Schema(description = "Instante da última edição, em UTC; nulo se nunca foi editada", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) Instant updatedAt,
        @Schema(description = "Quem editou por último; nulo se nunca foi editada", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) AuditActorResponse updatedBy) {
}
