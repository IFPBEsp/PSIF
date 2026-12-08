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
}
