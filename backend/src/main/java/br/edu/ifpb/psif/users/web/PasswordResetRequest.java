package br.edu.ifpb.psif.users.web;

/**
 * Corpo opcional da redefinição de senha por terceiro.
 *
 * @param password senha provisória digitada, nula ou vazia para o sistema gerar
 */
public record PasswordResetRequest(String password) {
}
