package br.edu.ifpb.psif.shared.error;

import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Erro de validação de parâmetro ou entrada associado a um campo específico (HTTP 400).
 */
public class FieldValidationException extends ApiException {

    /**
     * Cria o erro de validação com status 400 para um campo.
     *
     * @param field nome do campo ou parâmetro inválido
     * @param message mensagem de validação do campo
     */
    public FieldValidationException(String field, String message) {
        super(
                HttpStatus.BAD_REQUEST,
                ProblemDetailFactory.VALIDATION_TITLE,
                ProblemDetailFactory.VALIDATION_DETAIL,
                Map.of(field, message));
    }
}
