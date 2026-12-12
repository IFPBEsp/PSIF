package br.edu.ifpb.psif.shared.error;

import java.net.URI;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

/**
 * Exceção de domínio com status HTTP, tipo semântico e detalhes opcionais por campo para respostas RFC 7807.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String title;
    private final URI type;
    private final Map<String, String> fields;

    /**
     * Cria a exceção sem detalhes por campo.
     *
     * @param status código HTTP
     * @param title título do problema
     * @param detail mensagem segura para o usuário
     */
    protected ApiException(HttpStatus status, String title, String detail) {
        this(status, title, detail, ProblemDetailFactory.TYPE, Collections.emptyMap());
    }

    /**
     * Cria a exceção com detalhes opcionais por campo.
     *
     * @param status código HTTP
     * @param title título do problema
     * @param detail mensagem segura para o usuário
     * @param fields erros por campo, quando aplicável
     */
    protected ApiException(HttpStatus status, String title, String detail, Map<String, String> fields) {
        this(status, title, detail, ProblemDetailFactory.TYPE, fields);
    }

    /**
     * Cria a exceção com tipo semântico específico.
     *
     * @param status código HTTP
     * @param title título do problema
     * @param detail mensagem segura para o usuário
     * @param type identificador semântico do problema
     */
    protected ApiException(HttpStatus status, String title, String detail, URI type) {
        this(status, title, detail, type, Collections.emptyMap());
    }

    /**
     * Cria a exceção com tipo semântico e detalhes opcionais por campo.
     *
     * @param status código HTTP
     * @param title título do problema
     * @param detail mensagem segura para o usuário
     * @param type identificador semântico do problema
     * @param fields erros por campo, quando aplicável
     */
    protected ApiException(
            HttpStatus status, String title, String detail, URI type, Map<String, String> fields) {
        super(detail);
        this.status = status;
        this.title = title;
        this.type = type == null ? ProblemDetailFactory.TYPE : type;
        this.fields = copyFields(fields);
    }

    /**
     * Cria a exceção preservando a causa original.
     *
     * @param status código HTTP
     * @param title título do problema
     * @param detail mensagem segura para o usuário
     * @param cause exceção original
     */
    protected ApiException(HttpStatus status, String title, String detail, Throwable cause) {
        super(detail, cause);
        this.status = status;
        this.title = title;
        this.type = ProblemDetailFactory.TYPE;
        this.fields = Collections.emptyMap();
    }

    /**
     * Código HTTP da resposta.
     *
     * @return status HTTP
     */
    public HttpStatus getStatus() {
        return status;
    }

    /**
     * Título do problema.
     *
     * @return título
     */
    public String getTitle() {
        return title;
    }

    /**
     * Mensagem segura de detalhamento do problema.
     *
     * @return detalhe do erro
     */
    public String getDetail() {
        return getMessage();
    }

    /**
     * Tipo semântico do problema.
     *
     * @return identificador URI do problema
     */
    public URI getType() {
        return type;
    }

    /**
     * Erros por campo, vazio quando o erro é global.
     *
     * @return mapa imutável de erros por campo
     */
    public Map<String, String> getFields() {
        return fields;
    }

    private static Map<String, String> copyFields(Map<String, String> fields) {
        if (fields == null || fields.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> copy = new LinkedHashMap<>();
        fields.forEach((field, message) -> {
            if (field != null && !field.isBlank() && message != null && !message.isBlank()) {
                copy.put(field, message);
            }
        });
        return copy.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap(copy);
    }
}
