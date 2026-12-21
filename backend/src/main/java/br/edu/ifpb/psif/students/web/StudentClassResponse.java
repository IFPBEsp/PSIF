package br.edu.ifpb.psif.students.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Turma do aluno.
 *
 * @param courseCode sigla do curso
 * @param courseName nome do curso
 * @param grade série
 * @param schoolYear ano letivo
 */
@Schema(description = "Turma do aluno")
public record StudentClassResponse(
        @Schema(example = "TIN", requiredMode = Schema.RequiredMode.REQUIRED) String courseCode,
        @Schema(example = "Técnico em Informática", requiredMode = Schema.RequiredMode.REQUIRED) String courseName,
        @Schema(example = "2", requiredMode = Schema.RequiredMode.REQUIRED) int grade,
        @Schema(example = "2026", requiredMode = Schema.RequiredMode.REQUIRED) int schoolYear) {
}
