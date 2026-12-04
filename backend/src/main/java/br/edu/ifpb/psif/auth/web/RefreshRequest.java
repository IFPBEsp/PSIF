package br.edu.ifpb.psif.auth.web;

import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Refresh token usado para renovar o acesso.
 *
 * @param refreshToken refresh token vigente
 */
@Schema(description = "Refresh token da sessão")
public record RefreshRequest(
        @Schema(description = "Refresh token vigente") @NotBlank(message = "Informe o refresh token.")
                String refreshToken) {
}
