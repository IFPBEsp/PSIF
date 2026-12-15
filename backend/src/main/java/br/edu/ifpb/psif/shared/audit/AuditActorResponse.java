package br.edu.ifpb.psif.shared.audit;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Usuário que criou ou editou um registro.
 *
 * @param id identificador do usuário
 * @param name nome do usuário
 */
@Schema(description = "Usuário que criou ou editou o registro")
public record AuditActorResponse(
        @Schema(description = "Identificador do usuário", requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(description = "Nome do usuário", example = "Ana Paula Ferreira",
                requiredMode = Schema.RequiredMode.REQUIRED) String name) {
}
