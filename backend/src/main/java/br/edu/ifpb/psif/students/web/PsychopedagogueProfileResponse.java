package br.edu.ifpb.psif.students.web;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Perfil do aluno visto pela psicopedagoga, com os históricos.
 *
 * @param view formato da resposta
 * @param header cabeçalho do aluno
 * @param age idade em anos completos
 * @param personalData dados pessoais
 * @param guardians responsáveis vinculados
 * @param classHistory turmas anteriores
 * @param guardianHistory responsáveis desvinculados
 */
@Schema(description = "Perfil do aluno visto pela psicopedagoga")
public record PsychopedagogueProfileResponse(
        @Schema(allowableValues = VIEW, requiredMode = Schema.RequiredMode.REQUIRED) String view,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentHeaderResponse header,
        @Schema(description = "Idade em anos completos", example = "16", requiredMode = Schema.RequiredMode.REQUIRED)
        int age,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentPersonalDataResponse personalData,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<GuardianContactResponse> guardians,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<ClassPeriodResponse> classHistory,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<GuardianPeriodResponse> guardianHistory)
        implements StudentProfileResponse {

    static final String VIEW = "PSYCHOPEDAGOGUE";
}
