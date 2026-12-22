package br.edu.ifpb.psif.staff.web;

import java.time.Instant;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

import br.edu.ifpb.psif.shared.audit.AuditActorResponse;

/**
 * Pessoa da equipe com os dados de auditoria. Nunca inclui a senha nem o hash dela.
 */
@Schema(description = "Pessoa da equipe com os dados de auditoria")
public record StaffMemberResponse(
        @Schema(description = "Identificador da conta", requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(description = "Nome da pessoa", example = "Carla Mendes",
                requiredMode = Schema.RequiredMode.REQUIRED) String name,
        @Schema(description = "Cargo da pessoa", example = "Assistente estudantil",
                requiredMode = Schema.RequiredMode.REQUIRED) String jobTitle,
        @Schema(description = "E-mail institucional", example = "carla.mendes@ifpb.edu.br",
                requiredMode = Schema.RequiredMode.REQUIRED) String email,
        @Schema(description = "Situação da conta",
                allowableValues = {"AWAITING_FIRST_ACCESS", "ACTIVE", "INACTIVE"}, example = "ACTIVE",
                requiredMode = Schema.RequiredMode.REQUIRED) String status,
        @Schema(description = "Instante da criação, em UTC", requiredMode = Schema.RequiredMode.REQUIRED)
        Instant createdAt,
        @Schema(description = "Quem criou a conta; nulo na primeira conta, criada na implantação", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED)
        AuditActorResponse createdBy,
        @Schema(description = "Instante da última edição, em UTC; nulo se nunca foi editada", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) Instant updatedAt,
        @Schema(description = "Quem editou por último; nulo se nunca foi editada", nullable = true,
                requiredMode = Schema.RequiredMode.REQUIRED) AuditActorResponse updatedBy) {
}
