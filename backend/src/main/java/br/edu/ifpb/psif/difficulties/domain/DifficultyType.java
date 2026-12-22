package br.edu.ifpb.psif.difficulties.domain;

import java.util.Locale;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Tipos permitidos no catálogo de dificuldades (T22).
 */
public enum DifficultyType {
    DISABILITY,
    DISORDER,
    LEARNING_DIFFICULTY,
    OTHER;

    private static final String FIELD_NAME = "type";
    private static final String INVALID_MESSAGE =
            "Informe um tipo válido: DISABILITY, DISORDER, LEARNING_DIFFICULTY ou OTHER.";

    /**
     * Converte o valor textual recebido na API para o tipo de dificuldade.
     *
     * @param raw valor textual do tipo
     * @return tipo correspondente
     * @throws FieldValidationException quando o valor é nulo, vazio ou desconhecido
     */
    public static DifficultyType from(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new FieldValidationException(FIELD_NAME, "Preencha o campo Tipo para salvar a dificuldade.");
        }

        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (DifficultyType candidate : values()) {
            if (candidate.name().equals(normalized)) {
                return candidate;
            }
        }

        throw new FieldValidationException(FIELD_NAME, INVALID_MESSAGE);
    }

    /**
     * Converte um filtro opcional de tipo, devolvendo {@code null} quando ausente ou vazio.
     *
     * @param raw valor textual opcional
     * @return tipo filtrado ou {@code null}
     * @throws FieldValidationException quando preenchido com valor desconhecido
     */
    public static DifficultyType fromOptional(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        return from(raw);
    }
}
