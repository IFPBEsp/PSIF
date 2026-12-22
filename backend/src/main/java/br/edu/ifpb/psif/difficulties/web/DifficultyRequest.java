package br.edu.ifpb.psif.difficulties.web;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import br.edu.ifpb.psif.difficulties.application.SaveDifficultyCommand;
import br.edu.ifpb.psif.difficulties.domain.Difficulty;
import br.edu.ifpb.psif.difficulties.domain.DifficultyType;

/**
 * Dados enviados para cadastrar ou editar uma dificuldade.
 *
 * @param name nome da dificuldade
 * @param type tipo da dificuldade
 * @param description descrição curta ("O que é")
 * @param characteristics características opcionais
 * @param moreInfo informações complementares opcionais
 */
@Schema(description = "Dados para cadastrar ou editar uma dificuldade")
public record DifficultyRequest(
        @Schema(description = "Nome da dificuldade, único sem diferenciar maiúsculas, minúsculas e acentos",
                example = "Dislexia", maxLength = Difficulty.MAX_NAME_LENGTH,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Preencha o campo Nome para salvar a dificuldade.")
        @Size(max = Difficulty.MAX_NAME_LENGTH,
                message = "O nome pode ter até 150 caracteres. Reduza o nome e salve de novo.")
        String name,

        @Schema(description = "Tipo da dificuldade",
                allowableValues = {"DISABILITY", "DISORDER", "LEARNING_DIFFICULTY", "OTHER"},
                example = "LEARNING_DIFFICULTY", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Preencha o campo Tipo para salvar a dificuldade.")
        String type,

        @Schema(description = "Descrição curta (\"O que é\"), até 300 caracteres",
                example = "Dificuldade persistente na leitura e na escrita.",
                maxLength = Difficulty.MAX_DESCRIPTION_LENGTH, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Preencha o campo O que é para salvar a dificuldade.")
        @Size(max = Difficulty.MAX_DESCRIPTION_LENGTH,
                message = "O campo O que é pode ter até 300 caracteres. Reduza o texto e salve de novo.")
        String description,

        @Schema(description = "Características de como a dificuldade costuma se manifestar, até 2000 caracteres",
                maxLength = Difficulty.MAX_OPTIONAL_TEXT_LENGTH, nullable = true)
        @Size(max = Difficulty.MAX_OPTIONAL_TEXT_LENGTH,
                message = "O campo Características pode ter até 2000 caracteres. Reduza o texto e salve de novo.")
        String characteristics,

        @Schema(description = "Informações complementares, até 2000 caracteres",
                maxLength = Difficulty.MAX_OPTIONAL_TEXT_LENGTH, nullable = true)
        @Size(max = Difficulty.MAX_OPTIONAL_TEXT_LENGTH,
                message = "O campo Mais informações pode ter até 2000 caracteres. Reduza o texto e salve de novo.")
        String moreInfo) {

    /**
     * Converte os dados recebidos no comando da camada de aplicação.
     *
     * @return comando com textos aparados e tipo validado
     */
    public SaveDifficultyCommand toCommand() {
        return new SaveDifficultyCommand(
                trimToNull(name),
                DifficultyType.from(type),
                trimToNull(description),
                trimToNull(characteristics),
                trimToNull(moreInfo));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
