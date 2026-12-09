package br.edu.ifpb.psif.auth.web;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Identidade da sessão atual.
 *
 * @param id identificador da conta
 * @param name nome da conta
 * @param email e-mail da conta
 * @param role perfil de acesso
 * @param jobTitle cargo, quando aplicável
 * @param status situação da conta
 * @param permissions identificadores de permissão da sessão
 */
@Schema(description = "Identidade do usuário autenticado")
public record UserIdentityResponse(
        @Schema(description = "Identificador da conta") UUID id,
        @Schema(description = "Nome da conta") String name,
        @Schema(description = "E-mail da conta") String email,
        @Schema(description = "Perfil de acesso", example = "PSYCHOPEDAGOGUE") String role,
        @Schema(description = "Cargo, quando aplicável", example = "Psicopedagoga") String jobTitle,
        @Schema(description = "Situação da conta", example = "ACTIVE") String status,
        @Schema(description = "Identificadores de permissão da sessão") List<String> permissions) {
}
