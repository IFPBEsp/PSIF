package br.edu.ifpb.psif.shared.error;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Erro para violação de regra de negócio.
 */
public class BusinessRuleException extends ApiException {

    /**
     * Cria o erro com status 422 sem campo específico.
     *
     * @param detail detalhe seguro para o usuário
     */
    public BusinessRuleException(String detail) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", detail);
    }

    /**
     * Cria o erro com status 422 associando a mensagem a um campo específico.
     *
     * @param field nome do campo afetado
     * @param detail detalhe seguro para o usuário
     */
    public BusinessRuleException(String field, String detail) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", detail, Map.of(field, detail));
    }
}
