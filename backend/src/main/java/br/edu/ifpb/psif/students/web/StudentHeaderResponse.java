package br.edu.ifpb.psif.students.web;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Cabeçalho do aluno, igual para todos os perfis.
 *
 * @param id identificador do aluno
 * @param name nome do aluno
 * @param photoFileId arquivo da foto, ou nulo sem foto
 * @param schoolClass turma atual, ou nulo sem matrícula aberta
 * @param difficulties dificuldades em ordem de nome
 * @param status situação do aluno
 */
@Schema(description = "Cabeçalho do aluno")
public record StudentHeaderResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(example = "João Pedro Silva", requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(
                description = "Arquivo da foto; nulo sem foto",
                nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        UUID photoFileId,
        @Schema(
                description = "Turma atual; nulo sem matrícula aberta",
                nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        StudentClassResponse schoolClass,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<StudentDifficultyResponse> difficulties,
        @Schema(allowableValues = {"ACTIVE", "INACTIVE"}, requiredMode = Schema.RequiredMode.REQUIRED) String status) {
}
