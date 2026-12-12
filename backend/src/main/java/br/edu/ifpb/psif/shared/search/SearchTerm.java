package br.edu.ifpb.psif.shared.search;

import java.util.Locale;
import java.util.Optional;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Termo de busca textual validado e preparado para consultas sem caixa e sem acento (RG-20).
 */
public final class SearchTerm {

    /**
     * Quantidade mínima de caracteres exigida após remover espaços nas extremidades.
     */
    public static final int MIN_LENGTH = 2;

    /**
     * Caractere de escape usado em expressões {@code LIKE}.
     */
    public static final char ESCAPE_CHAR = '\\';

    private static final String FIELD_NAME = "q";
    private static final String TOO_SHORT_MESSAGE = "Digite pelo menos 2 caracteres para pesquisar.";

    private final String normalized;

    private SearchTerm(String normalized) {
        this.normalized = normalized;
    }

    /**
     * Valida e normaliza o parâmetro {@code q}.
     *
     * @param raw texto recebido na requisição
     * @return termo pronto para consulta, ou vazio quando ausente/em branco
     * @throws FieldValidationException quando o termo tem menos de 2 caracteres após {@code trim}
     */
    public static Optional<SearchTerm> from(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        String trimmed = raw.trim();
        if (trimmed.length() < MIN_LENGTH) {
            throw new FieldValidationException(FIELD_NAME, TOO_SHORT_MESSAGE);
        }

        return Optional.of(new SearchTerm(trimmed.toLowerCase(Locale.ROOT)));
    }

    /**
     * Retorna o termo sem espaços nas pontas e em minúsculas.
     *
     * @return termo normalizado
     */
    public String normalized() {
        return normalized;
    }

    /**
     * Retorna o padrão {@code %termo%} com curingas SQL ({@code %}, {@code _}, {@code \}) escapados.
     *
     * @return padrão seguro para {@code LIKE}
     */
    public String toContainsPattern() {
        return "%" + escapeLike(normalized) + "%";
    }

    /**
     * Escapa os caracteres especiais de {@code LIKE} ({@code \}, {@code %} e {@code _}).
     *
     * @param value texto a escapar
     * @return texto escapado
     */
    public static String escapeLike(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == ESCAPE_CHAR || current == '%' || current == '_') {
                escaped.append(ESCAPE_CHAR);
            }
            escaped.append(current);
        }
        return escaped.toString();
    }
}
