package br.edu.ifpb.psif.students.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Perfil do aluno visto pelo professor: só o básico ({@code RG-11}).
 *
 * @param view formato da resposta
 * @param header cabeçalho do aluno, sem a idade
 */
@Schema(description = "Perfil do aluno visto pelo professor")
public record TeacherProfileResponse(
        @Schema(allowableValues = VIEW, requiredMode = Schema.RequiredMode.REQUIRED) String view,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) StudentHeaderResponse header)
        implements StudentProfileResponse {

    static final String VIEW = "TEACHER";
}
