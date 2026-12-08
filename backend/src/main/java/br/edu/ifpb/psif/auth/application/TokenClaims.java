package br.edu.ifpb.psif.auth.application;

import java.util.UUID;

/**
 * Identificadores carregados no token de acesso.
 *
 * @param userId conta autenticada
 * @param sessionId sessão persistida no servidor
 */
public record TokenClaims(UUID userId, UUID sessionId) {
}
