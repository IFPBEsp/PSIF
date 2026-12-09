package br.edu.ifpb.psif.shared.error;

import java.net.URI;

/**
 * Conteúdo padronizado da resposta de permissão ausente.
 * <p>
 * O {@code type} próprio permite ao frontend distinguir a falta de permissão da falta de
 * autenticação, e o detalhe usa o texto do estado "Acesso negado" do {@code T26}.
 */
public final class AccessDeniedProblem {

    /**
     * Tipo semântico da falta de permissão.
     */
    public static final URI TYPE = URI.create("urn:psif:auth:access-denied");

    /**
     * Título da resposta de permissão ausente.
     */
    public static final String TITLE = "Acesso negado";

    /**
     * Detalhe seguro da resposta de permissão ausente.
     */
    public static final String DETAIL = "Você não tem acesso a esta tela.";

    private AccessDeniedProblem() {
    }
}
