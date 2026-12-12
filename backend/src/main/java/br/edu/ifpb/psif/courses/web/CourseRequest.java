package br.edu.ifpb.psif.courses.web;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import br.edu.ifpb.psif.courses.application.SaveCourseCommand;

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
                example = "TIN", maxLength = 10, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Preencha o campo Sigla para salvar o curso.")
        @Size(max = 10, message = "A sigla pode ter até 10 caracteres. Reduza a sigla e salve de novo.")
        String code,

        @Schema(description = "Nome do curso, único sem diferenciar maiúsculas, minúsculas e acentos",
                example = "Técnico em Informática", maxLength = 150,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Preencha o campo Nome para salvar o curso.")
        @Size(max = 150, message = "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.")
        String name,

        @Schema(description = "Número de séries do curso, de 1 a 4", example = "4", minimum = "1", maximum = "4",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Preencha o campo Número de séries para salvar o curso.")
        @Min(value = 1, message = "O número de séries deve ser de 1 a 4. Corrija e salve de novo.")
        @Max(value = 4, message = "O número de séries deve ser de 1 a 4. Corrija e salve de novo.")
        Integer seriesCount) {

    /**
     * Devolve a sigla sem espaços nas pontas quando presente.
     */
    public String trimmedCode() {
        return code == null ? null : code.trim();
    }

    /**
     * Devolve o nome sem espaços nas pontas quando presente.
     */
    public String trimmedName() {
        return name == null ? null : name.trim();
    }

    /**
     * Converte os dados recebidos no comando da camada de aplicação.
     *
     * @return comando com sigla e nome sem espaços nas pontas
     */
    public SaveCourseCommand toCommand() {
        return new SaveCourseCommand(trimmedCode(), trimmedName(), seriesCount);
    }
}
