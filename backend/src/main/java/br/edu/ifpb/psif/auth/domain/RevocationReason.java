package br.edu.ifpb.psif.auth.domain;

/**
 * Motivos de encerramento de uma sessão.
 */
public enum RevocationReason {
    LOGOUT,
    INACTIVITY,
    ACCOUNT_DISABLED,
    OTHER_SESSIONS,
    ALL_SESSIONS,
    PASSWORD_CHANGED
}
