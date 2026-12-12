package br.edu.ifpb.psif.shared.error;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Traduz a violação de um índice único do banco em {@link ConflictException} com o campo afetado.
 * <p>
 * Cada cadastro informa o mapa do nome do índice para o campo e a mensagem. O nome da constraint é lido da
 * causa do Hibernate; se ele não vier, o texto das causas é usado como reserva. Violações de outros índices
 * continuam como a exceção original.
 */
public final class UniqueViolationTranslator {

    /**
     * Campo e mensagem devolvidos quando um índice único é violado.
     *
     * @param field campo afetado
     * @param message mensagem segura para o usuário
     */
    public record FieldConflict(String field, String message) {
    }

    private final Map<String, FieldConflict> conflictsByConstraint;

    private UniqueViolationTranslator(Map<String, FieldConflict> conflictsByConstraint) {
        Map<String, FieldConflict> normalized = new HashMap<>();
        conflictsByConstraint.forEach((name, conflict) -> normalized.put(name.toLowerCase(Locale.ROOT), conflict));
        this.conflictsByConstraint = Map.copyOf(normalized);
    }

    /**
     * Cria o tradutor de um cadastro.
     *
     * @param conflictsByConstraint campo e mensagem de cada índice único, pelo nome do índice
     * @return tradutor pronto para uso
     */
    public static UniqueViolationTranslator of(Map<String, FieldConflict> conflictsByConstraint) {
        return new UniqueViolationTranslator(conflictsByConstraint);
    }

    /**
     * Traduz a violação para um conflito com o campo, quando o índice é conhecido.
     *
     * @param exception violação de integridade lançada pela persistência
     * @return {@link ConflictException} com o campo, ou a própria exceção quando o índice não é conhecido
     */
    public RuntimeException translate(DataIntegrityViolationException exception) {
        return find(exception)
                .<RuntimeException>map(conflict -> new ConflictException(conflict.field(), conflict.message()))
                .orElse(exception);
    }

    private Optional<FieldConflict> find(Throwable throwable) {
        String constraint = constraintNameOf(throwable);
        if (constraint != null) {
            FieldConflict byName = conflictsByConstraint.get(constraint.toLowerCase(Locale.ROOT));
            if (byName != null) {
                return Optional.of(byName);
            }
        }

        String messages = collectMessages(throwable);
        return conflictsByConstraint.entrySet().stream()
                .filter(entry -> messages.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    private static String constraintNameOf(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current instanceof ConstraintViolationException violation
                    && violation.getConstraintName() != null) {
                return violation.getConstraintName();
            }
        }
        return null;
    }

    private static String collectMessages(Throwable throwable) {
        StringBuilder messages = new StringBuilder();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current.getMessage() != null) {
                messages.append(current.getMessage().toLowerCase(Locale.ROOT)).append('\n');
            }
        }
        return messages.toString();
    }
}
