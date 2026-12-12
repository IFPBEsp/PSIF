package br.edu.ifpb.psif.shared.status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import br.edu.ifpb.psif.shared.error.FieldValidationException;

/**
 * Testes unitários de {@link StatusFilter}.
 */
class StatusFilterTest {

    @Test
    void shouldDefaultToAtivosWhenNullOrBlank() {
        assertEquals(StatusFilter.ATIVOS, StatusFilter.from(null));
        assertEquals(StatusFilter.ATIVOS, StatusFilter.from("   "));
        assertEquals(RecordStatus.ACTIVE, StatusFilter.ATIVOS.toRecordStatus().orElseThrow());
    }

    @Test
    void shouldParseValidValuesIgnoringCaseAndWhitespace() {
        assertEquals(StatusFilter.INATIVOS, StatusFilter.from(" inativos "));
        assertEquals(RecordStatus.INACTIVE, StatusFilter.INATIVOS.toRecordStatus().orElseThrow());
        assertEquals(StatusFilter.TODOS, StatusFilter.from("Todos"));
        assertTrue(StatusFilter.TODOS.toRecordStatus().isEmpty());
    }

    @Test
    void shouldRejectInvalidStatusWithFieldError() {
        FieldValidationException exception = assertThrows(
                FieldValidationException.class, () -> StatusFilter.from("EXCLUIDOS"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
        assertTrue(exception.getFields().containsKey("status"));
    }
}
