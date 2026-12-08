package br.edu.ifpb.psif.auth.application;

import java.util.UUID;

/**
 * Par de tokens emitido em um login ou renovação.
 *
 * @param accessToken token de acesso de curta duração
 * @param refreshToken refresh token rotacionado, nulo quando a renovação concorrente deve manter
 *     o token atual do cliente
 * @param sessionId sessão persistida no servidor
 */
public record SessionTokens(String accessToken, String refreshToken, UUID sessionId) {
}
