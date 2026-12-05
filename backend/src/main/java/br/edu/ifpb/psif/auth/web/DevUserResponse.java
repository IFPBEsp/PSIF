package br.edu.ifpb.psif.auth.web;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Conta disponível para o login de desenvolvimento.
 *
 * @param id identificador da conta
 * @param name nome da conta
 * @param email e-mail da conta
 * @param role perfil de acesso
 * @param status situação da conta
 */
@Schema(description = "Conta disponível para o login de desenvolvimento")
public record DevUserResponse(UUID id, String name, String email, String role, String status) {
}
