package br.edu.ifpb.psif.shared.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

/**
 * Testes do tradutor de violação de índice único em conflito com o campo afetado.
 */
class UniqueViolationTranslatorTest {

    private static final UniqueViolationTranslator TRANSLATOR = UniqueViolationTranslator.of(Map.of(
            "uk_items_code", new UniqueViolationTranslator.FieldConflict("code", "Código repetido."),
            "uk_items_name", new UniqueViolationTranslator.FieldConflict("name", "Nome repetido.")));

    @Test
    void shouldTranslateKnownIndexFoundInNestedCauseIgnoringCase() {
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "could not execute statement",
                new RuntimeException("ERROR: duplicate key value violates unique constraint \"UK_ITEMS_NAME\""));

        RuntimeException result = TRANSLATOR.translate(exception);

        ConflictException conflict = assertInstanceOf(ConflictException.class, result);
        assertEquals(HttpStatus.CONFLICT, conflict.getStatus());
        assertEquals(Map.of("name", "Nome repetido."), conflict.getFields());
    }

    @Test
    void shouldTranslateOtherKnownIndexToItsOwnField() {
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_items_code\"");

        ConflictException conflict = assertInstanceOf(ConflictException.class, TRANSLATOR.translate(exception));

        assertEquals(Map.of("code", "Código repetido."), conflict.getFields());
    }

    @Test
    void shouldKeepOriginalExceptionWhenIndexIsUnknown() {
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "duplicate key value violates unique constraint \"uk_other_index\"");

        assertSame(exception, TRANSLATOR.translate(exception));
    }
}
