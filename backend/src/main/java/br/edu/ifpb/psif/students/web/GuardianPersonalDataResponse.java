package br.edu.ifpb.psif.students.web;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dados pessoais do aluno para o responsável, sem o e-mail acadêmico.
 *
 * @param birthDate data de nascimento
 * @param phone telefone, quando informado
 * @param address endereço, quando informado
 * @param city cidade
 * @param personalEmail e-mail pessoal, quando informado
 */
@Schema(description = "Dados pessoais do aluno vistos pelo responsável")
public record GuardianPersonalDataResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate birthDate,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String phone,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String address,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String city,
        @Schema(nullable = true, requiredMode = Schema.RequiredMode.REQUIRED) String personalEmail) {
}
