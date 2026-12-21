package br.edu.ifpb.psif.students.web;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Perfil do aluno visto pelo responsável.
 *
 * @param view formato da resposta
 * @param header cabeçalho do aluno
 * @param age idade em anos completos
 * @param personalData dados pessoais, sem o e-mail acadêmico
 * @param guardians responsáveis, só com nome e parentesco
 */
@Schema(description = "Perfil do aluno visto pelo responsável")
public record GuardianProfileResponse(
        @Schema(allowableValues = VIEW, requiredMode = Schema.RequiredMode.REQUIRED) String view,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentHeaderResponse header,
        @Schema(description = "Idade em anos completos", example = "16", requiredMode = Schema.RequiredMode.REQUIRED)
        int age,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) GuardianPersonalDataResponse personalData,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<GuardianNameResponse> guardians)
        implements StudentProfileResponse {

    static final String VIEW = "GUARDIAN";
}
