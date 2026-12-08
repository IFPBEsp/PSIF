package br.edu.ifpb.psif.shared.error;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Exceção base para erros que já nascem com status HTTP, título e detalhe definidos.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;
    private final Map<String, String> fields;

    /**
     * Cria a exceção com status, título e detalhe.
     *
     * @param status status HTTP da resposta
     * @param title título do problema
     * @param detail detalhe seguro para o usuário
     */
    protected ApiException(HttpStatus status, String title, String detail) {
        this(status, title, detail, Map.of());
    }

    /**
     * Cria a exceção com status, título, detalhe e erros associados a campos.
     *
     * @param status status HTTP da resposta
     * @param title título do problema
     * @param detail detalhe seguro para o usuário
     * @param fields mapa opcional de campo para mensagem
     */
    protected ApiException(HttpStatus status, String title, String detail, Map<String, String> fields) {
        super(detail);
        this.status = status;
        this.title = title;
        this.fields = copyFields(fields);
    }

    /**
     * Cria a exceção com status, título, detalhe e causa.
     *
     * @param status status HTTP da resposta
     * @param title título do problema
     * @param detail detalhe seguro para o usuário
     * @param cause causa original do erro
     */
    protected ApiException(HttpStatus status, String title, String detail, Throwable cause) {
        super(detail, cause);
        this.status = status;
        this.title = title;
        this.fields = Map.of();
    }

    /**
     * Retorna o status HTTP da resposta.
     *
     * @return status HTTP
     */
    public HttpStatus getStatus() {
        return status;
    }

    /**
     * Retorna o título do problema.
     *
     * @return título do problema
     */
    public String getTitle() {
        return title;
    }

    /**
     * Retorna o detalhe seguro para o usuário.
     *
     * @return detalhe do problema
     */
    public String getDetail() {
        return getMessage();
    }

    /**
     * Retorna os erros associados a campos específicos, quando existirem.
     *
     * @return mapa imutável de campo para mensagem
     */
    public Map<String, String> getFields() {
        return fields;
    }

    private static Map<String, String> copyFields(Map<String, String> source) {
        if (source == null || source.isEmpty()) {
            return Map.of();
        }
        return Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }
}
