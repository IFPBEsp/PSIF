package br.edu.ifpb.psif.courses.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dados enviados para cadastrar ou editar um curso.
 *
 * @param code sigla do curso
 * @param name nome do curso
 * @param seriesCount número de séries do curso
 */
@Schema(description = "Dados para cadastrar ou editar um curso")
public record CourseRequest(
        @Schema(description = "Sigla do curso, única sem diferenciar maiúsculas e minúsculas",
                example = "TIN", maxLength = 10, requiredMode = Schema.RequiredMode.REQUIRED) String code,
        @Schema(description = "Nome do curso, único sem diferenciar maiúsculas, minúsculas e acentos",
                example = "Técnico em Informática", maxLength = 150,
                requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(description = "Número de séries do curso, de 1 a 4", example = "4", minimum = "1", maximum = "4",
                requiredMode = Schema.RequiredMode.REQUIRED) Integer seriesCount) {
}
