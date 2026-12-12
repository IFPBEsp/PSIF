package br.edu.ifpb.psif.shared.status;

import java.util.Locale;
import java.util.Optional;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Filtro de situação usado nas listagens de cadastros.
 */
public enum StatusFilter {
    ATIVOS(RecordStatus.ACTIVE),
    INATIVOS(RecordStatus.INACTIVE),
    TODOS(null);

    private static final String FIELD_NAME = "status";
    private static final String INVALID_MESSAGE = "Informe uma situação válida: ATIVOS, INATIVOS ou TODOS.";

    private final RecordStatus targetStatus;

    StatusFilter(RecordStatus targetStatus) {
        this.targetStatus = targetStatus;
    }

    /**
     * Converte o parâmetro textual recebido na consulta, assumindo {@link #ATIVOS} quando ausente ou vazio.
     *
     * @param raw valor recebido na requisição
     * @return filtro correspondente
     * @throws FieldValidationException quando o valor está fora dos permitidos
     */
    public static StatusFilter from(String raw) {
        if (raw == null || raw.isBlank()) {
            return ATIVOS;
        }

        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (StatusFilter candidate : values()) {
            if (candidate.name().equals(normalized)) {
                return candidate;
            }
        }

        throw new FieldValidationException(FIELD_NAME, INVALID_MESSAGE);
    }

    /**
     * Retorna a situação persistida correspondente ao filtro, ou vazio quando {@link #TODOS}.
     *
     * @return situação filtrada
     */
    public Optional<RecordStatus> toRecordStatus() {
        return Optional.ofNullable(targetStatus);
    }
}
