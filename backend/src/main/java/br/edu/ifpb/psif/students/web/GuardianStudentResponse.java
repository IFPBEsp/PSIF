package br.edu.ifpb.psif.students.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Aluno do responsável exibido na escolha do aluno.
 *
 * @param id identificador do aluno
 * @param name nome do aluno
 * @param className turma atual, quando existir
 */
@Schema(description = "Aluno vinculado ao responsável autenticado")
public record GuardianStudentResponse(
        @Schema(description = "Identificador do aluno") UUID id,
        @Schema(description = "Nome do aluno", example = "João Pedro Silva") String name,
        @Schema(description = "Turma atual: série, sigla do curso e ano letivo; nulo sem matrícula aberta",
                example = "2º TIN 2026", nullable = true) String className) {
}
