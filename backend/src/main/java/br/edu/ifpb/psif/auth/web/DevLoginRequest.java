package br.edu.ifpb.psif.auth.web;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Conta escolhida no login de desenvolvimento.
 *
 * @param userId identificador da conta
 */
@Schema(description = "Conta escolhida no login de desenvolvimento")
public record DevLoginRequest(
        @Schema(description = "Identificador da conta") @NotNull(message = "Informe a conta.") UUID userId) {
}
