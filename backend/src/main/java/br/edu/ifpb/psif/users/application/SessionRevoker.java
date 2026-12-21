package br.edu.ifpb.psif.users.application;

import java.util.UUID;

/**
 * Porta usada pelo módulo de usuários para encerrar as sessões de uma conta quando a credencial
 * muda.
 */
public interface SessionRevoker {

    /**
     * Encerra todas as sessões ativas da conta.
     *
     * @param userId conta cujas sessões serão encerradas
     */
    void revokeAll(UUID userId);

    /**
     * Encerra todas as sessões ativas da conta porque o acesso foi desativado, para que a próxima ação
     * receba "Acesso desativado" (RG-05).
     *
     * @param userId conta inativada
     */
    void revokeAllForDisabledAccount(UUID userId);
}
