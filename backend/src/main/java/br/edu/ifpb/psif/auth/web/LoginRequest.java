package br.edu.ifpb.psif.auth.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Credenciais de autenticação.
 *
 * @param email e-mail da conta
 * @param password senha da conta
 */
@Schema(description = "Credenciais de autenticação")
public record LoginRequest(
        @Schema(description = "E-mail da conta", example = "psicopedagoga@ifpb.edu.br")
                @NotBlank(message = "Informe o e-mail.")
                @Email(message = "Informe um e-mail válido.")
                String email,
        @Schema(description = "Senha da conta", example = "Senha@123")
                @NotBlank(message = "Informe a senha.")
                String password) {
}
