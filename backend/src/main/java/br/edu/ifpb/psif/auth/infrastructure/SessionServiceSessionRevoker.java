package br.edu.ifpb.psif.auth.infrastructure;

import java.util.UUID;

import org.springframework.stereotype.Component;

import br.edu.ifpb.psif.auth.application.SessionService;
import br.edu.ifpb.psif.auth.domain.RevocationReason;
import br.edu.ifpb.psif.users.application.SessionRevoker;

/**
 * Implementa a porta de revogação de sessões usando o ciclo de vida de sessões do módulo de
 * autenticação.
 */
@Component
public class SessionServiceSessionRevoker implements SessionRevoker {

    private final SessionService sessions;

    /**
     * Cria o revogador de sessões.
     *
     * @param sessions serviço de sessões
     */
    public SessionServiceSessionRevoker(SessionService sessions) {
        this.sessions = sessions;
    }

    /**
     * Encerra todas as sessões ativas da conta com o motivo de troca de senha.
     *
     * @param userId conta cujas sessões serão encerradas
     */
    @Override
    public void revokeAll(UUID userId) {
        sessions.revokeAllSessions(userId, RevocationReason.PASSWORD_CHANGED);
    }

    /**
     * Encerra todas as sessões ativas da conta com o motivo de acesso desativado.
     *
     * @param userId conta inativada
     */
    @Override
    public void revokeAllForDisabledAccount(UUID userId) {
        sessions.revokeAllSessions(userId, RevocationReason.ACCOUNT_DISABLED);
    }
}
