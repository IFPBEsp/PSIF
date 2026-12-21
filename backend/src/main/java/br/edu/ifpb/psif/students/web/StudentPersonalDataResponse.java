package br.edu.ifpb.psif.students.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dados pessoais do aluno, para a psicopedagoga e para o próprio aluno.
 *
 * @param birthDate data de nascimento
 * @param phone telefone, quando informado
 * @param address endereço, quando informado
 * @param city cidade
 * @param personalEmail e-mail pessoal, quando informado
 * @param academicEmail e-mail acadêmico
 */
@Schema(description = "Dados pessoais do aluno")
public record StudentPersonalDataResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate birthDate,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String phone,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String address,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String city,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String personalEmail,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String academicEmail) {
}
