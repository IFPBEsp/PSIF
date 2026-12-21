package br.edu.ifpb.psif.staff.web;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import br.edu.ifpb.psif.staff.application.SaveStaffMemberCommand;

/**
 * Dados para cadastrar uma pessoa da equipe (T23).
 */
@Schema(description = "Dados para cadastrar uma pessoa da equipe")
public record CreateStaffMemberRequest(
        @Schema(description = "Nome da pessoa", example = "Carla Mendes", maxLength = StaffFieldRules.NAME_MAX,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = StaffFieldRules.NAME_REQUIRED)
        @Size(max = StaffFieldRules.NAME_MAX, message = StaffFieldRules.NAME_TOO_LONG)
        String name,

        @Schema(description = "Cargo da pessoa; não muda as permissões", example = "Assistente estudantil",
                maxLength = StaffFieldRules.JOB_TITLE_MAX, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = StaffFieldRules.JOB_TITLE_REQUIRED)
        @Size(max = StaffFieldRules.JOB_TITLE_MAX, message = StaffFieldRules.JOB_TITLE_TOO_LONG)
        String jobTitle,

        @Schema(description = "E-mail institucional, único no sistema e com o domínio @ifpb.edu.br",
                example = "carla.mendes@ifpb.edu.br", maxLength = StaffFieldRules.EMAIL_MAX,
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = StaffFieldRules.EMAIL_REQUIRED)
        @Size(max = StaffFieldRules.EMAIL_MAX, message = StaffFieldRules.EMAIL_TOO_LONG)
        String email,

        @Schema(description = "Senha provisória, com no mínimo 8 caracteres, letras e números (RG-03)",
                example = "provisoria1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = StaffFieldRules.PASSWORD_REQUIRED)
        String password) {

    /**
     * Converte nome, cargo e e-mail para o comando. A senha vai à parte.
     *
     * @return o comando, sem espaços nas pontas
     */
    public SaveStaffMemberCommand toCommand() {
        return new SaveStaffMemberCommand(name, jobTitle, email);
    }
}
