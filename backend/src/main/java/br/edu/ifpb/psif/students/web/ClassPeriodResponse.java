package br.edu.ifpb.psif.students.web;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Turma anterior do aluno.
 *
 * @param schoolClass turma
 * @param startedAt início na turma, em UTC
 * @param endedAt saída da turma, em UTC
 */
@Schema(description = "Turma anterior do aluno")
public record ClassPeriodResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentClassResponse schoolClass,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant startedAt,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) Instant endedAt) {
}
