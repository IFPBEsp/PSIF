package br.edu.ifpb.psif.students.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Responsável sem contatos, para os outros responsáveis.
 *
 * @param name nome
 * @param relationship parentesco
 */
@Schema(description = "Responsável só com nome e parentesco")
public record GuardianNameResponse(
        @Schema(example = "Maria Silva", requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(
                allowableValues = {"MOTHER", "FATHER", "GRANDPARENT", "UNCLE_AUNT", "OTHER"},
                requiredMode = Schema.RequiredMode.REQUIRED)
        String relationship) {
}
