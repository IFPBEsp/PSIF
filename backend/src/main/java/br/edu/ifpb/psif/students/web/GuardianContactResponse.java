package br.edu.ifpb.psif.students.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Responsável com os contatos, para a psicopedagoga.
 *
 * @param id identificador do responsável
 * @param name nome
 * @param relationship parentesco
 * @param phone telefone
 * @param email e-mail da conta, ou nulo sem acesso ao sistema
 */
@Schema(description = "Responsável com os contatos")
public record GuardianContactResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(example = "Maria Silva", requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(
                allowableValues = {"MOTHER", "FATHER", "GRANDPARENT", "UNCLE_AUNT", "OTHER"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        String relationship,
        @Schema(example = "(83) 99111-0001", requiredMode = Schema.RequiredMode.REQUIRED) String phone,
        @Schema(
                description = "E-mail da conta; nulo sem acesso ao sistema",
                nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        String email) {
}
