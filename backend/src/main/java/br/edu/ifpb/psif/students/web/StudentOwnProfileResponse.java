package br.edu.ifpb.psif.students.web;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Perfil visto pelo próprio aluno.
 *
 * @param view formato da resposta
 * @param header cabeçalho do aluno
 * @param age idade em anos completos
 * @param personalData dados pessoais
 * @param guardians responsáveis, com telefone
 */
@Schema(description = "Perfil visto pelo próprio aluno")
public record StudentOwnProfileResponse(
        @Schema(allowableValues = VIEW, requiredMode = Schema.RequiredMode.REQUIRED) String view,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentHeaderResponse header,
        @Schema(description = "Idade em anos completos", example = "16", requiredMode = Schema.RequiredMode.REQUIRED)
        int age,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentPersonalDataResponse personalData,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<GuardianPhoneResponse> guardians)
        implements StudentProfileResponse {

    static final String VIEW = "STUDENT";
}
