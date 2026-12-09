package br.edu.ifpb.psif.auth.application;

import org.springframework.http.HttpStatus;

/**
 * Estados de autenticação que a casca precisa distinguir.
 */
public enum AuthFailure {

    SESSION_ENDED(
            "urn:psif:auth:session-ended",
            HttpStatus.UNAUTHORIZED,
            "Sessão encerrada",
            "Sua sessão foi encerrada. Entre novamente."),

    ACCOUNT_DISABLED(
            "urn:psif:auth:account-disabled",
            HttpStatus.UNAUTHORIZED,
            "Acesso desativado",
            "Seu acesso ao sistema foi desativado."),

    FIRST_ACCESS_REQUIRED(
            "urn:psif:auth:first-access-required",
            HttpStatus.FORBIDDEN,
            "Primeiro acesso pendente",
            "Conclua o primeiro acesso para continuar.");

    private final String type;
    private final HttpStatus status;
    private final String title;
    private final String detail;

    AuthFailure(String type, HttpStatus status, String title, String detail) {
        this.type = type;
        this.status = status;
        this.title = title;
        this.detail = detail;
    }

    public String getType() {
        return type;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }
}
