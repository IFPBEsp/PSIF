package br.edu.ifpb.psif.students.web;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Responsável desvinculado do aluno.
 *
 * @param guardian responsável
 * @param linkedAt início do vínculo, em UTC
 * @param unlinkedAt fim do vínculo, em UTC
 */
@Schema(description = "Responsável desvinculado do aluno")
public record GuardianPeriodResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) GuardianContactResponse guardian,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant linkedAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant unlinkedAt) {
}
