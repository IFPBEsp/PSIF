package br.edu.ifpb.psif.auth.application;

import java.net.URI;

import br.edu.ifpb.psif.shared.error.ApiException;

/**
 * Interrompe o fluxo de autenticação com o estado que a resposta deve informar.
 */
public class AuthFailureException extends ApiException {

    private final AuthFailure failure;

    /**
     * Cria a falha de autenticação.
     *
     * @param failure estado a informar na resposta
     */
    public AuthFailureException(AuthFailure failure) {
        super(
                failure.getStatus(),
                failure.getTitle(),
                failure.getDetail(),
                URI.create(failure.getType()));
        this.failure = failure;
    }

    public AuthFailure getFailure() {
        return failure;
    }
}
