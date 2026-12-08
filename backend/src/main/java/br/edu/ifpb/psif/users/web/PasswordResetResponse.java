package br.edu.ifpb.psif.users.web;

/**
 * Resposta da redefinição de senha por terceiro.
 *
 * @param provisionalPassword senha provisória exibida uma única vez
 */
public record PasswordResetResponse(String provisionalPassword) {
}
