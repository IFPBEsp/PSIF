package br.edu.ifpb.psif.auth.web;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Tokens emitidos em um login ou renovação de sessão.
 *
 * @param accessToken token de acesso de curta duração
 * @param refreshToken refresh token da sessão; ausente quando a renovação concorrente deve
 *     manter o token que o cliente já tem
 * @param tokenType tipo do token de acesso
 * @param expiresInSeconds validade do token de acesso em segundos
 * @param refreshExpiresInSeconds validade do refresh token em segundos, igual à janela de
 *     inatividade da sessão
 */
@Schema(description = "Tokens da sessão")
public record SessionResponse(
        @Schema(description = "Token de acesso de curta duração") String accessToken,
        @Schema(description = "Refresh token da sessão, ausente quando o cliente deve manter o atual")
                String refreshToken,
        @Schema(description = "Tipo do token de acesso", example = "Bearer") String tokenType,
        @Schema(description = "Validade do token de acesso em segundos", example = "600")
                long expiresInSeconds,
        @Schema(description = "Validade do refresh token em segundos", example = "7200")
                long refreshExpiresInSeconds) {
}
