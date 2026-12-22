package br.edu.ifpb.psif.staff.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resposta do cadastro: a pessoa criada e a senha provisória, exibida uma única vez (RN-04).
 */
@Schema(description = "Pessoa cadastrada e a senha provisória, devolvida só nesta resposta")
public record CreatedStaffMemberResponse(
        @Schema(description = "Pessoa cadastrada", requiredMode = Schema.RequiredMode.REQUIRED)
        StaffMemberResponse member,
        @Schema(description = "Senha provisória; não volta em nenhuma consulta posterior", example = "provisoria1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String provisionalPassword) {
}
