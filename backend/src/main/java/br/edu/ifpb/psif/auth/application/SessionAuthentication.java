package br.edu.ifpb.psif.auth.application;

import br.edu.ifpb.psif.auth.domain.UserSession;
import br.edu.ifpb.psif.users.domain.User;

/**
 * Resultado da validação de uma sessão em uma requisição autenticada.
 *
 * @param user conta autenticada
 * @param session sessão válida
 */
public record SessionAuthentication(User user, UserSession session) {
}
