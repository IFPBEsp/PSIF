package br.edu.ifpb.psif.students.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Responsável com o telefone, para o próprio aluno.
 *
 * @param name nome
 * @param relationship parentesco
 * @param phone telefone
 */
@Schema(description = "Responsável com o telefone")
public record GuardianPhoneResponse(
        @Schema(example = "Maria Silva", requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(
                allowableValues = {"MOTHER", "FATHER", "GRANDPARENT", "UNCLE_AUNT", "OTHER"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        String relationship,
        @Schema(example = "(83) 99111-0001", requiredMode = Schema.RequiredMode.REQUIRED) String phone) {
}
