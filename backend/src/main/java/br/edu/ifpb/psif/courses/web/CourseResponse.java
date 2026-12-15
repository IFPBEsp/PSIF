package br.edu.ifpb.psif.courses.web;

import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import br.edu.ifpb.psif.shared.audit.AuditActorResponse;

/**
 * Curso devolvido pela API, com os dados de auditoria.
 *
 * @param id identificador do curso
 * @param code sigla do curso
 * @param name nome do curso
 * @param seriesCount número de séries do curso
 * @param status situação do curso
 * @param createdAt instante da criação, em UTC
 * @param createdBy quem criou o curso
 * @param updatedAt instante da última edição, em UTC, ou nulo se nunca foi editado
 * @param updatedBy quem editou por último, ou nulo se nunca foi editado
 */
@Schema(description = "Curso com os dados de auditoria")
public record CourseResponse(
        @Schema(description = "Identificador do curso", requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(description = "Sigla do curso", example = "TIN", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(description = "Nome do curso", example = "Técnico em Informática",
                requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(description = "Número de séries do curso", example = "4",
                requiredMode = Schema.RequiredMode.REQUIRED) int seriesCount,
        @Schema(description = "Situação do curso", allowableValues = {"ACTIVE", "INACTIVE"}, example = "ACTIVE",
                requiredMode = Schema.RequiredMode.REQUIRED) String status,
        @Schema(description = "Instante da criação, em UTC", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,
        @Schema(description = "Quem criou o curso; nulo em registros sem autor registrado", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        AuditActorResponse createdBy,
        @Schema(description = "Instante da última edição, em UTC; nulo se nunca foi editado", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) Instant updatedAt,
        @Schema(description = "Quem editou por último; nulo se nunca foi editado", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) AuditActorResponse updatedBy) {
}
